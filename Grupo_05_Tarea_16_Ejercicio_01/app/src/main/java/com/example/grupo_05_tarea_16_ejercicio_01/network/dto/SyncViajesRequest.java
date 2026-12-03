package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Estancia;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeContratado;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.VueloTurista;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Cuerpo enviado en lote a POST /api/sync-viajes.
 */
public class SyncViajesRequest {

    @SerializedName("Turistas")
    public List<Turista> turistas;

    @SerializedName("Estancias")
    public List<Estancia> estancias;

    @SerializedName("ViajesContratados")
    public List<ViajeContratado> viajesContratados;

    @SerializedName("VuelosTurista")
    public List<VueloTurista> vuelosTurista;
}
