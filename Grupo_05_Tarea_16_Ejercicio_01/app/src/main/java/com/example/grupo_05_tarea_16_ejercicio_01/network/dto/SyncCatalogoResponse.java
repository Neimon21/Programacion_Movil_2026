package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Hotel;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Sucursal;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Vuelo;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Respuesta esperada de GET /api/sincronizacion.
 */
public class SyncCatalogoResponse {

    @SerializedName("Hoteles")
    public List<Hotel> hoteles;

    @SerializedName("Sucursales")
    public List<Sucursal> sucursales;

    @SerializedName("Vuelos")
    public List<Vuelo> vuelos;
}
