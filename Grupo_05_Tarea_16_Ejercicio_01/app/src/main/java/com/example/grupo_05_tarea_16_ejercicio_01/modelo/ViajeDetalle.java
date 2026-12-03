package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

/**
 * POJO de proyección para mostrar el resumen completo de un ViajeContratado en RecyclerView
 * (incluye datos del turista, hotel, estancia, sucursal, multimedia y estado_sync).
 */
public class ViajeDetalle {
    public int codigoViaje;
    public int codigoTurista;
    public String nombreTurista;
    public String apellidosTurista;
    public String direccionSucursal;
    public int codigoEstancia;
    public String pension;
    public String fechaEntrada;
    public String fechaSalida;
    public String nombreHotel;
    public String ciudadHotel;
    public String rutaFoto;
    public String rutaAudio;
    public String rutaVideo;
    public int estadoSync;
    public String ultimaActualizacion;
}
