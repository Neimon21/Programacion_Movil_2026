package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.lifecycle.LiveData;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.DetalleReservaVuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.VueloTurista;
import java.util.List;

@Dao
public interface VueloTuristaDAO {

    @Query("SELECT * FROM VuelosTurista WHERE ViajesContratados_CodigoViaje = :codigoViaje")
    List<VueloTurista> getByViaje(int codigoViaje);

    @Query("SELECT * FROM VuelosTurista WHERE estado_sync = 0")
    List<VueloTurista> getPendientesSync();

    @Query("SELECT COUNT(*) FROM VuelosTurista WHERE Vuelos_NumeroVuelo = :numeroVuelo")
    int contarReservasPorVuelo(int numeroVuelo);

    @Query("SELECT COUNT(*) FROM VuelosTurista WHERE Vuelos_NumeroVuelo = :numeroVuelo AND LOWER(Clase) = LOWER(:clase)")
    int contarReservasPorVueloYClase(int numeroVuelo, String clase);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(VueloTurista vueloTurista);

    @Query("UPDATE VuelosTurista SET estado_sync = 1, ultima_actualizacion = :fecha WHERE CodigoVuelo = :codigoVuelo")
    void marcarSincronizado(int codigoVuelo, String fecha);

    // Consultar las reservas con información del vuelo
    @Query("SELECT vt.CodigoVuelo AS codigoVuelo, " +
            "v.NumeroVuelo AS numeroVuelo, " +
            "vt.ViajesContratados_CodigoViaje AS codigoViaje, " +
            "v.OrigenVuelo AS origenVuelo, " +
            "v.DestinoVuelo AS destinoVuelo, " +
            "v.FechaVuelo AS fechaVuelo, " +
            "v.HoraVuelo AS horaVuelo, " +
            "vt.Clase AS clase, " +
            "vt.estado_sync AS estadoSync " +
            "FROM VuelosTurista vt " +
            "JOIN Vuelos v ON v.NumeroVuelo = vt.Vuelos_NumeroVuelo " +
            "WHERE vt.ViajesContratados_CodigoViaje = :codigoViaje " +
            "ORDER BY v.FechaVuelo, v.HoraVuelo")
    List<DetalleReservaVuelo> getReservasConDetalle(int codigoViaje);

    // Observar las reservas de un viaje
    @Query("SELECT vt.CodigoVuelo AS codigoVuelo, " +
            "v.NumeroVuelo AS numeroVuelo, " +
            "vt.ViajesContratados_CodigoViaje AS codigoViaje, " +
            "v.OrigenVuelo AS origenVuelo, " +
            "v.DestinoVuelo AS destinoVuelo, " +
            "v.FechaVuelo AS fechaVuelo, " +
            "v.HoraVuelo AS horaVuelo, " +
            "vt.Clase AS clase, " +
            "vt.estado_sync AS estadoSync " +
            "FROM VuelosTurista vt " +
            "JOIN Vuelos v ON v.NumeroVuelo = vt.Vuelos_NumeroVuelo " +
            "WHERE vt.ViajesContratados_CodigoViaje = :codigoViaje " +
            "ORDER BY v.FechaVuelo, v.HoraVuelo")
    LiveData<List<DetalleReservaVuelo>> observarReservasConDetalle(int codigoViaje);

}
