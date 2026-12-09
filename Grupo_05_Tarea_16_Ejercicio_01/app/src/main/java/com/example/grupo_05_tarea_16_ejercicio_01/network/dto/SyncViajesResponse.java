package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SyncViajesResponse {

    @SerializedName("success")
    public boolean success;

    @SerializedName("message")
    public String message;

    @SerializedName("sincronizados")
    public int sincronizados;

    @SerializedName("confirmaciones")
    public List<SyncConfirmacion> confirmaciones;
}
