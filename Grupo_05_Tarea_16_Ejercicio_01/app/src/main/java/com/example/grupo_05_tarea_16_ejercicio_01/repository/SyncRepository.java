package com.example.grupo_05_tarea_16_ejercicio_01.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Estancia;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeContratado;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.VueloTurista;
import com.example.grupo_05_tarea_16_ejercicio_01.network.ApiService;
import com.example.grupo_05_tarea_16_ejercicio_01.network.RetrofitClient;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncCatalogoResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncViajesRequest;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncViajesResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Repositorio de Sincronización Bidireccional (Push/Pull) entre Room local y WebService REST.
 * Todas las operaciones de red y BD se ejecutan fuera del hilo principal (AppDataBase.dbExecutor).
 */
public class SyncRepository {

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
        AppDataBase.dbExecutor.execute(() -> {
            try {
                if (sessionManager.esModoOffline() || sessionManager.getToken().startsWith("offline-")) {
                    throw new AuthRequiredException(
                            "Iniciaste sesión en modo Offline. Inicia sesión conectado al servidor para obtener un token JWT válido.");
                }

                ApiService api = RetrofitClient.getApiService(appContext);

                // 1. PUSH: enviar registros pendientes (estado_sync == 0) al servidor remoto
                int subidos = ejecutarPush(api);

                // 2. PULL: descargar catálogos actualizados (Hoteles, Sucursales y Vuelos)
                int[] catalogos = ejecutarPull(api);

                SyncResultado resultado = new SyncResultado(subidos, catalogos[0], catalogos[1], catalogos[2]);
                mainHandler.post(() -> callback.onSuccess(resultado));

            } catch (AuthRequiredException e) {
                mainHandler.post(() -> callback.onAuthRequired(e.getMessage()));
            } catch (IOException e) {
                mainHandler.post(() -> callback.onError(
                        "No se pudo conectar con el servidor (" + sessionManager.getBaseUrl() + "). Verifica que el WebService esté activo."));
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Error inesperado durante la sincronización.";
                mainHandler.post(() -> callback.onError(msg));
            }
        });
    }

    private int ejecutarPush(ApiService api) throws Exception {
        List<Turista> turistasPendientes = database.turistaDAO().getPendientesSync();
        List<Estancia> estanciasPendientes = database.estanciaDAO().getPendientesSync();
        List<ViajeContratado> viajesPendientes = database.viajeContratadoDAO().getPendientesSync();
        List<VueloTurista> vuelosPendientes = database.vueloTuristaDAO().getPendientesSync();

        int totalPendientes = turistasPendientes.size() + estanciasPendientes.size()
                + viajesPendientes.size() + vuelosPendientes.size();
        if (totalPendientes == 0) {
            return 0;
        }

        SyncViajesRequest request = new SyncViajesRequest();
        request.turistas = turistasPendientes;
        request.estancias = estanciasPendientes;
        request.viajesContratados = viajesPendientes;
        request.vuelosTurista = vuelosPendientes;

        Response<SyncViajesResponse> response = api.sincronizarViajes(request).execute();
        if (response.code() == 401 || response.code() == 403) {
            throw new AuthRequiredException("Tu sesión expiró o el token no es válido. Vuelve a iniciar sesión.");
        }
        if (!response.isSuccessful() || response.body() == null || !response.body().success) {
            String detalle = extraerMensajeError(response);
            throw new IllegalStateException(detalle);
        }

        // Marcar todos los registros enviados como sincronizados (estado_sync = 1) en una transacción local
        String fechaSync = ValidationUtil.ahoraIso();
        database.runInTransaction(() -> {
            for (Turista t : turistasPendientes) {
                database.turistaDAO().marcarSincronizado(t.codigoTuristas, fechaSync);
            }
            for (Estancia e : estanciasPendientes) {
                database.estanciaDAO().marcarSincronizado(e.codigoEstancia, fechaSync);
            }
            for (ViajeContratado v : viajesPendientes) {
                database.viajeContratadoDAO().marcarSincronizado(v.codigoViaje, fechaSync);
            }
            for (VueloTurista vt : vuelosPendientes) {
                database.vueloTuristaDAO().marcarSincronizado(vt.codigoVuelo, fechaSync);
            }
        });

        return response.body().sincronizados > 0 ? response.body().sincronizados : totalPendientes;
    }

    private int[] ejecutarPull(ApiService api) throws Exception {
        Response<SyncCatalogoResponse> response = api.obtenerCatalogos().execute();
        if (response.code() == 401 || response.code() == 403) {
            throw new AuthRequiredException("Tu sesión expiró o el token no es válido. Vuelve a iniciar sesión.");
        }
        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("No se pudieron descargar los catálogos (HTTP " + response.code() + ").");
        }

        SyncCatalogoResponse body = response.body();
        int hotelesCount = body.hoteles != null ? body.hoteles.size() : 0;
        int sucursalesCount = body.sucursales != null ? body.sucursales.size() : 0;
        int vuelosCount = body.vuelos != null ? body.vuelos.size() : 0;

        database.runInTransaction(() -> {
            if (body.sucursales != null && !body.sucursales.isEmpty()) {
                database.sucursalDAO().upsertAll(body.sucursales);
            }
            if (body.hoteles != null && !body.hoteles.isEmpty()) {
                database.hotelDAO().upsertAll(body.hoteles);
            }
            if (body.vuelos != null && !body.vuelos.isEmpty()) {
                database.vueloDAO().upsertAll(body.vuelos);
            }
        });

        return new int[]{hotelesCount, sucursalesCount, vuelosCount};
    }

    private String extraerMensajeError(Response<SyncViajesResponse> response) {
        if (response.body() != null && response.body().message != null && !response.body().message.isEmpty()) {
            return response.body().message;
        }
        try (ResponseBody err = response.errorBody()) {
            if (err != null) {
                String json = err.string();
                SyncViajesResponse parsed = gson.fromJson(json, SyncViajesResponse.class);
                if (parsed != null && parsed.message != null && !parsed.message.isEmpty()) {
                    return parsed.message;
                }
            }
        } catch (Exception ignored) {
        }
        return "El servidor rechazó la sincronización (HTTP " + response.code() + ").";
    }
}
