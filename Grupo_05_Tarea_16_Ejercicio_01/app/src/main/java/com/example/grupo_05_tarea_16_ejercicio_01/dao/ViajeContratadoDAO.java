package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeContratado;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeDetalle;

import java.util.List;

@Dao
public interface ViajeContratadoDAO {

    @Query("SELECT * FROM ViajesContratados ORDER BY CodigoViaje DESC")
    List<ViajeContratado> getAll();

    @Query("SELECT * FROM ViajesContratados WHERE CodigoViaje = :codigo LIMIT 1")
    ViajeContratado getById(int codigo);

    @Query("SELECT vc.CodigoViaje AS codigoViaje, " +
            "t.CodigoTuristas AS codigoTurista, t.NombreTurista AS nombreTurista, t.ApellidosTurista AS apellidosTurista, " +
            "s.DireccionSucursal AS direccionSucursal, " +
            "e.CodigoEstancia AS codigoEstancia, e.Pension AS pension, e.FechaEntrada AS fechaEntrada, e.FechaSalida AS fechaSalida, " +
            "h.NombreHotel AS nombreHotel, h.CiudadHotel AS ciudadHotel, " +
            "vc.ruta_foto AS rutaFoto, vc.ruta_audio AS rutaAudio, vc.ruta_video AS rutaVideo, " +
            "vc.estado_sync AS estadoSync, vc.ultima_actualizacion AS ultimaActualizacion " +
            "FROM ViajesContratados vc " +
            "JOIN Turistas t ON t.CodigoTuristas = vc.Turistas_CodigoTuristas " +
            "JOIN Sucursales s ON s.CodigoSucursal = vc.Sucursales_CodigoSucursal " +
            "JOIN Estancias e ON e.CodigoEstancia = vc.Estancias_CodigoEstancia " +
            "JOIN Hoteles h ON h.CodigoHotel = e.Hoteles_CodigoHotel " +
            "ORDER BY vc.CodigoViaje DESC")
    List<ViajeDetalle> getAllConDetalle();

    @Query("SELECT * FROM ViajesContratados WHERE estado_sync = 0")
    List<ViajeContratado> getPendientesSync();

    @Query("SELECT COUNT(*) FROM ViajesContratados WHERE estado_sync = 0")
    int contarPendientesSync();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(ViajeContratado viaje);

    @Update
    void update(ViajeContratado viaje);

    @Query("UPDATE ViajesContratados SET ruta_foto = :rutaFoto, estado_sync = 0, ultima_actualizacion = :fecha WHERE CodigoViaje = :codigoViaje")
    void actualizarFoto(int codigoViaje, String rutaFoto, String fecha);

    @Query("UPDATE ViajesContratados SET ruta_audio = :rutaAudio, estado_sync = 0, ultima_actualizacion = :fecha WHERE CodigoViaje = :codigoViaje")
    void actualizarAudio(int codigoViaje, String rutaAudio, String fecha);

    @Query("UPDATE ViajesContratados SET ruta_video = :rutaVideo, estado_sync = 0, ultima_actualizacion = :fecha WHERE CodigoViaje = :codigoViaje")
    void actualizarVideo(int codigoViaje, String rutaVideo, String fecha);

    @Query("UPDATE ViajesContratados SET estado_sync = 1, ultima_actualizacion = :fecha WHERE CodigoViaje = :codigoViaje")
    void marcarSincronizado(int codigoViaje, String fecha);


    // Consulta observable de viajes contratados
    @Query("SELECT vc.CodigoViaje AS codigoViaje, " +
            "t.CodigoTuristas AS codigoTurista, " +
            "t.NombreTurista AS nombreTurista, " +
            "t.ApellidosTurista AS apellidosTurista, " +
            "s.DireccionSucursal AS direccionSucursal, " +
            "e.CodigoEstancia AS codigoEstancia, " +
            "e.Pension AS pension, " +
            "e.FechaEntrada AS fechaEntrada, " +
            "e.FechaSalida AS fechaSalida, " +
            "h.NombreHotel AS nombreHotel, " +
            "h.CiudadHotel AS ciudadHotel, " +
            "vc.ruta_foto AS rutaFoto, " +
            "vc.ruta_audio AS rutaAudio, " +
            "vc.ruta_video AS rutaVideo, " +
            "vc.estado_sync AS estadoSync, " +
            "vc.ultima_actualizacion AS ultimaActualizacion " +
            "FROM ViajesContratados vc " +
            "JOIN Turistas t ON t.CodigoTuristas = vc.Turistas_CodigoTuristas " +
            "JOIN Sucursales s ON s.CodigoSucursal = vc.Sucursales_CodigoSucursal " +
            "JOIN Estancias e ON e.CodigoEstancia = vc.Estancias_CodigoEstancia " +
            "JOIN Hoteles h ON h.CodigoHotel = e.Hoteles_CodigoHotel " +
            "ORDER BY vc.CodigoViaje DESC")
    LiveData<List<ViajeDetalle>> observarViajesConDetalle();


    // Consultar un viaje específico
    @Query("SELECT vc.CodigoViaje AS codigoViaje, " +
            "t.CodigoTuristas AS codigoTurista, " +
            "t.NombreTurista AS nombreTurista, " +
            "t.ApellidosTurista AS apellidosTurista, " +
            "s.DireccionSucursal AS direccionSucursal, " +
            "e.CodigoEstancia AS codigoEstancia, " +
            "e.Pension AS pension, " +
            "e.FechaEntrada AS fechaEntrada, " +
            "e.FechaSalida AS fechaSalida, " +
            "h.NombreHotel AS nombreHotel, " +
            "h.CiudadHotel AS ciudadHotel, " +
            "vc.ruta_foto AS rutaFoto, " +
            "vc.ruta_audio AS rutaAudio, " +
            "vc.ruta_video AS rutaVideo, " +
            "vc.estado_sync AS estadoSync, " +
            "vc.ultima_actualizacion AS ultimaActualizacion " +
            "FROM ViajesContratados vc " +
            "JOIN Turistas t ON t.CodigoTuristas = vc.Turistas_CodigoTuristas " +
            "JOIN Sucursales s ON s.CodigoSucursal = vc.Sucursales_CodigoSucursal " +
            "JOIN Estancias e ON e.CodigoEstancia = vc.Estancias_CodigoEstancia " +
            "JOIN Hoteles h ON h.CodigoHotel = e.Hoteles_CodigoHotel " +
            "WHERE vc.CodigoViaje = :codigoViaje LIMIT 1")
    ViajeDetalle getDetallePorId(int codigoViaje);


    // Observar el detalle de un viaje
    @Query("SELECT vc.CodigoViaje AS codigoViaje, " +
            "t.CodigoTuristas AS codigoTurista, " +
            "t.NombreTurista AS nombreTurista, " +
            "t.ApellidosTurista AS apellidosTurista, " +
            "s.DireccionSucursal AS direccionSucursal, " +
            "e.CodigoEstancia AS codigoEstancia, " +
            "e.Pension AS pension, " +
            "e.FechaEntrada AS fechaEntrada, " +
            "e.FechaSalida AS fechaSalida, " +
            "h.NombreHotel AS nombreHotel, " +
            "h.CiudadHotel AS ciudadHotel, " +
            "vc.ruta_foto AS rutaFoto, " +
            "vc.ruta_audio AS rutaAudio, " +
            "vc.ruta_video AS rutaVideo, " +
            "vc.estado_sync AS estadoSync, " +
            "vc.ultima_actualizacion AS ultimaActualizacion " +
            "FROM ViajesContratados vc " +
            "JOIN Turistas t ON t.CodigoTuristas = vc.Turistas_CodigoTuristas " +
            "JOIN Sucursales s ON s.CodigoSucursal = vc.Sucursales_CodigoSucursal " +
            "JOIN Estancias e ON e.CodigoEstancia = vc.Estancias_CodigoEstancia " +
            "JOIN Hoteles h ON h.CodigoHotel = e.Hoteles_CodigoHotel " +
            "WHERE vc.CodigoViaje = :codigoViaje LIMIT 1")
    LiveData<ViajeDetalle> observarDetallePorId(int codigoViaje);

    // Observar cantidad de viajes pendientes
    @Query("SELECT COUNT(*) FROM ViajesContratados WHERE estado_sync = 0")
    LiveData<Integer> observarCantidadPendientes();

}
