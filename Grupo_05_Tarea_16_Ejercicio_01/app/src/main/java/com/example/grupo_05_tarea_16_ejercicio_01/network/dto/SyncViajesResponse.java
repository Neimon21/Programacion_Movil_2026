package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.google.gson.annotations.SerializedName;

public class SyncViajesResponse {

    @SerializedName("success")
    public boolean success;

    @SerializedName("message")
    public String message;

    @SerializedName("sincronizados")
    public int sincronizados;
}
