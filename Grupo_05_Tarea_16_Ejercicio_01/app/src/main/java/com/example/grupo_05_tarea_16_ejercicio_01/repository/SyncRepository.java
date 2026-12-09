package com.example.grupo_05_tarea_16_ejercicio_01.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.*;
import com.example.grupo_05_tarea_16_ejercicio_01.network.ApiService;
import com.example.grupo_05_tarea_16_ejercicio_01.network.RetrofitClient;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.*;
import com.example.grupo_05_tarea_16_ejercicio_01.util.*;
import com.google.gson.Gson;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Repositorio de Sincronización Bidireccional (Push/Pull) entre Room local y WebService REST.
 * Todas las operaciones de red y BD se ejecutan fuera del hilo principal (AppDataBase.dbExecutor).
 */
public class SyncRepository {

    private static final AtomicBoolean EN_PROCESO = new AtomicBoolean(false);
    private static final String TURISTA = "TURISTA";
    private static final String ESTANCIA = "ESTANCIA";
    private static final String VIAJE = "VIAJE";
    private static final String RESERVA = "RESERVA";

    public static boolean estaSincronizando() {
        return EN_PROCESO.get();
    }

    public static class AuthRequiredException extends Exception {
        public AuthRequiredException(String message) {
            super(message);
        }
    }

    public static class SyncResultado {
        public final int registrosSubidos;
        public final int hotelesActualizados;
        public final int sucursalesActualizadas;
        public final int vuelosActualizados;

        public SyncResultado(int registrosSubidos, int hotelesActualizados,
                             int sucursalesActualizadas, int vuelosActualizados) {
            this.registrosSubidos = registrosSubidos;
            this.hotelesActualizados = hotelesActualizados;
            this.sucursalesActualizadas = sucursalesActualizadas;
            this.vuelosActualizados = vuelosActualizados;
        }
    }

    public interface SyncCallback {
        void onSuccess(SyncResultado resultado);
        void onAuthRequired(String mensaje);
        void onError(String mensaje);
    }

    private final Context appContext;
    private final AppDataBase database;
    private final SessionManager sessionManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    public SyncRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.database = AppDataBase.getDataBase(this.appContext);
        this.sessionManager = new SessionManager(this.appContext);
    }

    public void sincronizarTodo(SyncCallback callback) {
        if (!EN_PROCESO.compareAndSet(false, true)) {
            mainHandler.post(() -> callback.onError("Ya existe una sincronización en curso."));
            return;
        }

        AppDataBase.dbExecutor.execute(() -> {
            boolean pushFinalizado = false;
            try {
                String token = sessionManager.getToken();
                String usuario = sessionManager.getUsername();
                String servidor = sessionManager.getBaseUrl();

                if (!sessionManager.estaLogueado() || token == null || token.trim().isEmpty()
                        || sessionManager.esModoOffline() || token.startsWith("offline-")) {
                    throw new AuthRequiredException("Inicia sesión con el servidor activo para obtener un token JWT válido.");
                }

                String rol = sessionManager.getRol();
                if (!"ADMIN".equalsIgnoreCase(rol) && !"AGENTE".equalsIgnoreCase(rol)) {
                    throw new IllegalStateException("Tu usuario no tiene permisos para sincronizar contrataciones.");
                }

                // Vincular la instalación con su cuenta y servidor
                DispositivoUtil.validarVinculacion(appContext, usuario, servidor);
                String dispositivoId = DispositivoUtil.obtenerId(appContext);

                // Utilizar una sesión fija durante todo el proceso
                ApiService api = RetrofitClient.crearApiSincronizacion(servidor, token);
                verificarSesion(usuario, servidor, token);

                // PUSH: enviar registros pendientes
                int subidos = ejecutarPush(api, dispositivoId, usuario, servidor, token);
                pushFinalizado = true;
                verificarSesion(usuario, servidor, token);

                // PULL: descargar catálogos
                int[] catalogos = ejecutarPull(api, usuario, servidor, token);
                SyncResultado resultado = new SyncResultado(subidos, catalogos[0], catalogos[1], catalogos[2]);
                finalizarSync(() -> callback.onSuccess(resultado));

            } catch (AuthRequiredException e) {
                finalizarSync(() -> callback.onAuthRequired(e.getMessage()));
            } catch (IOException e) {
                String mensaje = pushFinalizado
                        ? "El PUSH terminó, pero no se pudieron descargar los catálogos. Puedes volver a sincronizar."
                        : "No se pudo confirmar la comunicación con el servidor. Los registros no confirmados permanecerán pendientes.";
                finalizarSync(() -> callback.onError(mensaje));
            } catch (Exception e) {
                String mensaje = e.getMessage() != null ? e.getMessage() : "Error inesperado durante la sincronización.";
                finalizarSync(() -> callback.onError(mensaje));
            }
        });
    }

    private void finalizarSync(Runnable callback) {
        mainHandler.post(() -> {
            EN_PROCESO.set(false);
            callback.run();
        });
    }

    private void verificarSesion(String usuario, String servidor, String token) {
        if (!sessionManager.estaLogueado() || !Objects.equals(usuario, sessionManager.getUsername())
                || !Objects.equals(servidor, sessionManager.getBaseUrl())
                || !Objects.equals(token, sessionManager.getToken())) {
            throw new IllegalStateException("La sesión cambió durante la sincronización. Vuelve a realizar la operación con la cuenta correspondiente.");
        }
    }

    private int ejecutarPush(ApiService api, String dispositivoId, String usuario,
                             String servidor, String token) throws Exception {
        // Obtener una captura consistente de los datos locales
        SyncViajesRequest request = database.runInTransaction(() -> {
            SyncViajesRequest lote = new SyncViajesRequest();
            lote.dispositivoId = dispositivoId;
            lote.turistas = database.turistaDAO().getPendientesSync();
            lote.estancias = database.estanciaDAO().getPendientesSync();
            lote.viajesContratados = database.viajeContratadoDAO().getPendientesSync();
            lote.vuelosTurista = database.vueloTuristaDAO().getPendientesSync();
            return lote;
        });

        int totalPendientes = request.turistas.size() + request.estancias.size()
                + request.viajesContratados.size() + request.vuelosTurista.size();
        if (totalPendientes == 0) return 0;

        // Conservar copia del contenido seleccionado y preparar versión sin rutas multimedia privadas
        Map<String, String> registrosEnviados = obtenerRegistrosEnviados(request);
        SyncViajesRequest requestRemoto = gson.fromJson(gson.toJson(request), SyncViajesRequest.class);
        for (ViajeContratado viaje : requestRemoto.viajesContratados) {
            viaje.rutaFoto = null;
            viaje.rutaAudio = null;
            viaje.rutaVideo = null;
        }

        verificarSesion(usuario, servidor, token);

        // Ejecutar la petición HTTP fuera de la transacción de Room
        Response<SyncViajesResponse> response = api.sincronizarViajes(requestRemoto).execute();
        if (response.code() == 401) throw new AuthRequiredException("Tu sesión expiró. Vuelve a iniciar sesión.");
        if (response.code() == 403 || !response.isSuccessful() || response.body() == null || !response.body().success) {
            throw new IllegalStateException(extraerMensajeError(response));
        }

        SyncViajesResponse body = response.body();
        validarConfirmaciones(body, registrosEnviados);
        verificarSesion(usuario, servidor, token);

        // Confirmar únicamente registros que no hayan cambiado
        return aplicarConfirmaciones(body.confirmaciones, registrosEnviados, usuario, servidor, token);
    }

    private Map<String, String> obtenerRegistrosEnviados(SyncViajesRequest request) {
        Map<String, String> registros = new HashMap<>();
        for (Turista t : request.turistas) registros.put(claveRegistro(TURISTA, t.codigoTuristas), gson.toJson(t));
        for (Estancia e : request.estancias) registros.put(claveRegistro(ESTANCIA, e.codigoEstancia), gson.toJson(e));
        for (ViajeContratado v : request.viajesContratados) registros.put(claveRegistro(VIAJE, v.codigoViaje), gson.toJson(v));
        for (VueloTurista r : request.vuelosTurista) registros.put(claveRegistro(RESERVA, r.codigoVuelo), gson.toJson(r));
        return registros;
    }

    private String claveRegistro(String tipo, int codigo) {
        return tipo + ":" + codigo;
    }

    private void validarConfirmaciones(SyncViajesResponse respuesta, Map<String, String> registrosEnviados) {
        if (respuesta.confirmaciones == null) {
            throw new IllegalStateException("El servidor no devolvió las confirmaciones de sincronización.");
        }

        Set<String> recibidos = new HashSet<>();
        for (SyncConfirmacion c : respuesta.confirmaciones) {
            if (c == null || c.tipoEntidad == null || c.idLocal <= 0 || c.idRemoto <= 0) {
                throw new IllegalStateException("El servidor devolvió una confirmación inválida.");
            }
            String clave = claveRegistro(c.tipoEntidad, c.idLocal);
            if (!registrosEnviados.containsKey(clave)) {
                throw new IllegalStateException("Se recibió una confirmación de un registro no enviado: " + clave);
            }
            if (!recibidos.add(clave)) {
                throw new IllegalStateException("El servidor devolvió una confirmación duplicada.");
            }
        }

        if (recibidos.size() != registrosEnviados.size() || respuesta.sincronizados != recibidos.size()) {
            throw new IllegalStateException("La confirmación del servidor está incompleta. Los registros permanecerán pendientes.");
        }
    }

    private int aplicarConfirmaciones(List<SyncConfirmacion> confirmaciones, Map<String, String> registrosEnviados,
                                      String usuario, String servidor, String token) {
        return database.runInTransaction(() -> {
            verificarSesion(usuario, servidor, token);
            int cantidadConfirmada = 0;
            String fechaSync = ValidationUtil.ahoraIso();

            for (SyncConfirmacion c : confirmaciones) {
                String jsonEnviado = registrosEnviados.get(claveRegistro(c.tipoEntidad, c.idLocal));
                if (confirmarRegistroLocal(c, jsonEnviado, fechaSync)) {
                    cantidadConfirmada++;
                }
            }
            return cantidadConfirmada;
        });
    }

    private boolean confirmarRegistroLocal(SyncConfirmacion confirmacion, String jsonEnviado, String fechaSync) {
        int id = confirmacion.idLocal;
        switch (confirmacion.tipoEntidad) {
            case TURISTA: {
                Turista actual = database.turistaDAO().getById(id);
                if (actual != null && actual.estadoSync == 0 && coincideContenido(actual, jsonEnviado)) {
                    database.turistaDAO().marcarSincronizado(id, fechaSync);
                    return true;
                }
                break;
            }
            case ESTANCIA: {
                Estancia actual = database.estanciaDAO().getById(id);
                if (actual != null && actual.estadoSync == 0 && coincideContenido(actual, jsonEnviado)) {
                    database.estanciaDAO().marcarSincronizado(id, fechaSync);
                    return true;
                }
                break;
            }
            case VIAJE: {
                ViajeContratado actual = database.viajeContratadoDAO().getById(id);
                if (actual != null && actual.estadoSync == 0 && coincideContenido(actual, jsonEnviado)) {
                    database.viajeContratadoDAO().marcarSincronizado(id, fechaSync);
                    return true;
                }
                break;
            }
            case RESERVA: {
                VueloTurista actual = database.vueloTuristaDAO().getById(id);
                if (actual != null && actual.estadoSync == 0 && coincideContenido(actual, jsonEnviado)) {
                    database.vueloTuristaDAO().marcarSincronizado(id, fechaSync);
                    return true;
                }
                break;
            }
            default:
                throw new IllegalArgumentException("Tipo de confirmación desconocido.");
        }
        // El registro cambió o dejó de existir mientras se realizaba la petición HTTP
        return false;
    }

    private boolean coincideContenido(Object registroActual, String jsonEnviado) {
        return registroActual != null && jsonEnviado != null && jsonEnviado.equals(gson.toJson(registroActual));
    }

    private int[] ejecutarPull(ApiService api, String usuario, String servidor, String token) throws Exception {
        verificarSesion(usuario, servidor, token);
        Response<SyncCatalogoResponse> response = api.obtenerCatalogos().execute();

        if (response.code() == 401) throw new AuthRequiredException("Tu sesión expiró. Vuelve a iniciar sesión.");
        if (response.code() == 403) throw new IllegalStateException("No tienes permisos para descargar los catálogos.");
        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("No se pudieron descargar los catálogos (HTTP " + response.code() + ").");
        }

        SyncCatalogoResponse body = response.body();
        if (body.hoteles == null || body.sucursales == null || body.vuelos == null) {
            throw new IllegalStateException("El servidor devolvió catálogos incompletos.");
        }

        verificarSesion(usuario, servidor, token);
        database.runInTransaction(() -> {
            verificarSesion(usuario, servidor, token);
            if (!body.sucursales.isEmpty()) database.sucursalDAO().upsertAll(body.sucursales);
            if (!body.hoteles.isEmpty()) database.hotelDAO().upsertAll(body.hoteles);
            if (!body.vuelos.isEmpty()) database.vueloDAO().upsertAll(body.vuelos);
        });

        return new int[]{body.hoteles.size(), body.sucursales.size(), body.vuelos.size()};
    }

    private String extraerMensajeError(Response<SyncViajesResponse> response) {
        if (response.body() != null && response.body().message != null && !response.body().message.isEmpty()) {
            return response.body().message;
        }
        try (ResponseBody err = response.errorBody()) {
            if (err != null) {
                SyncViajesResponse parsed = gson.fromJson(err.string(), SyncViajesResponse.class);
                if (parsed != null && parsed.message != null && !parsed.message.isEmpty()) {
                    return parsed.message;
                }
            }
        } catch (Exception ignored) {
        }
        return "El servidor rechazó la sincronización (HTTP " + response.code() + ").";
    }
}