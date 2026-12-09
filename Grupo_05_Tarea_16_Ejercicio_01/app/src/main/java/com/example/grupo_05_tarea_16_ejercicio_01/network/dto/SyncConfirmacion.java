package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.google.gson.annotations.SerializedName;

public class SyncConfirmacion {

    @SerializedName("tipo_entidad")
    public String tipoEntidad;

    @SerializedName("id_local")
    public int idLocal;

    @SerializedName("id_remoto")
    public int idRemoto;
}
