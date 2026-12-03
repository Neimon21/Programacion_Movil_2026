package com.example.grupo_05_tarea_16_ejercicio_01.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.*;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import androidx.lifecycle.LiveData;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.DetalleReservaVuelo;

public class ViajeRepository {

    private final AppDataBase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface ResultadoCallback<T> {
        void onSuccess(T resultado);
        void onError(Exception error);
    }

    public ViajeRepository(Context context) {
        this.database = AppDataBase.getDataBase(context.getApplicationContext());
    }

    // Contratación offline-first
    public void contratarViaje(SolicitudViaje solicitud, ResultadoCallback<Integer> callback) {
        ejecutarAsync(() -> database.runInTransaction(() -> {
            validarSolicitud(solicitud);
            String fechaActual = ValidationUtil.ahoraIso();

            int codigoEstancia = Math.toIntExact(database.estanciaDAO().insert(crearEstancia(solicitud, fechaActual)));
            int codigoViaje = Math.toIntExact(database.viajeContratadoDAO().insert(crearViaje(solicitud, codigoEstancia, fechaActual)));

            for (ReservaVuelo reserva : solicitud.reservas) {
                database.vueloTuristaDAO().insert(crearReserva(reserva, codigoViaje, fechaActual));
            }
            return codigoViaje;
        }), callback);
    }

    public void obtenerViajes(ResultadoCallback<List<ViajeDetalle>> callback) {
        ejecutarAsync(() -> database.viajeContratadoDAO().getAllConDetalle(), callback);
    }

    public void obtenerCantidadPendientes(ResultadoCallback<Integer> callback) {
        ejecutarAsync(() -> database.viajeContratadoDAO().contarPendientesSync(), callback);
    }

    private void validarSolicitud(SolicitudViaje s) {
        if (s == null) throw new IllegalArgumentException("La solicitud del viaje no es válida.");
        if (s.codigoTurista <= 0 || database.turistaDAO().getById(s.codigoTurista) == null)
            throw new IllegalArgumentException("Seleccione un turista válido.");
        if (s.codigoSucursal <= 0 || database.sucursalDAO().getById(s.codigoSucursal) == null)
            throw new IllegalArgumentException("Seleccione una sucursal válida.");
        if (s.codigoHotel <= 0 || database.hotelDAO().getById(s.codigoHotel) == null)
            throw new IllegalArgumentException("Seleccione un hotel válido.");

        String errorEstancia = ValidationUtil.validarEstancia(s.codigoHotel, s.pension, s.fechaEntrada, s.fechaSalida);
        if (errorEstancia != null) throw new IllegalArgumentException(errorEstancia);

        validarReservas(s.reservas);
    }

    private void validarReservas(List<ReservaVuelo> reservas) {
        Set<Integer> vuelosSeleccionados = new HashSet<>();
        for (ReservaVuelo r : reservas) {
            if (r == null) throw new IllegalArgumentException("Existe una reserva no válida.");
            if (!vuelosSeleccionados.add(r.numeroVuelo))
                throw new IllegalArgumentException("El vuelo #" + r.numeroVuelo + " está duplicado.");

            Vuelo vuelo = database.vueloDAO().getByNumero(r.numeroVuelo);
            if (vuelo == null) throw new IllegalArgumentException("No se encontró el vuelo #" + r.numeroVuelo);

            int totales = database.vueloTuristaDAO().contarReservasPorVuelo(vuelo.numeroVuelo);
            int turista = database.vueloTuristaDAO().contarReservasPorVueloYClase(vuelo.numeroVuelo, "Turista");

            if (!ValidationUtil.hayPlazasDisponibles(vuelo.plazasTotales, vuelo.plazasTurista, totales, turista, r.clase)) {
                throw new IllegalArgumentException("El vuelo #" + vuelo.numeroVuelo + " no tiene plazas disponibles en clase " + r.clase);
            }
        }
    }

    private Estancia crearEstancia(SolicitudViaje s, String fechaActual) {
        Estancia e = new Estancia();
        e.hotelesCodigoHotel = s.codigoHotel;
        e.pension = s.pension.trim();
        e.fechaEntrada = s.fechaEntrada.trim();
        e.fechaSalida = s.fechaSalida.trim();
        e.estadoSync = 0;
        e.ultimaActualizacion = fechaActual;
        return e;
    }

    private ViajeContratado crearViaje(SolicitudViaje s, int codigoEstancia, String fechaActual) {
        ViajeContratado v = new ViajeContratado();
        v.turistasCodigoTuristas = s.codigoTurista;
        v.sucursalesCodigoSucursal = s.codigoSucursal;
        v.estanciasCodigoEstancia = codigoEstancia;
        v.estadoSync = 0;
        v.ultimaActualizacion = fechaActual;
        return v;
    }

    private VueloTurista crearReserva(ReservaVuelo r, int codigoViaje, String fechaActual) {
        VueloTurista vt = new VueloTurista();
        vt.vuelosNumeroVuelo = r.numeroVuelo;
        vt.viajesContratadosCodigoViaje = codigoViaje;
        vt.clase = "Turista".equalsIgnoreCase(r.clase.trim()) ? "Turista" : "Ejecutiva";
        vt.estadoSync = 0;
        vt.ultimaActualizacion = fechaActual;
        return vt;
    }

    //Ejecución asíncrona y notificación en hilo principal

    private <T> void ejecutarAsync(Callable<T> tarea, ResultadoCallback<T> callback) {
        AppDataBase.dbExecutor.execute(() -> {
            try {
                T resultado = tarea.call();
                if (callback != null) mainHandler.post(() -> callback.onSuccess(resultado));
            } catch (Exception e) {
                if (callback != null) mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public LiveData<List<ViajeDetalle>> observarViajes() {
        return database.viajeContratadoDAO().observarViajesConDetalle();
    }

    public LiveData<Integer> observarCantidadPendientes() {
        return database.viajeContratadoDAO().observarCantidadPendientes();
    }

    public LiveData<ViajeDetalle> observarDetalleViaje(int codigoViaje) {
        return database.viajeContratadoDAO().observarDetallePorId(codigoViaje);
    }

    public LiveData<List<DetalleReservaVuelo>> observarReservasViaje(int codigoViaje) {
        return database.vueloTuristaDAO().observarReservasConDetalle(codigoViaje);
    }

}