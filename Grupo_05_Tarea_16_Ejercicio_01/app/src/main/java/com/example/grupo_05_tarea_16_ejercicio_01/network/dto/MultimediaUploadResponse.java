package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.google.gson.annotations.SerializedName;

public class MultimediaUploadResponse {

    @SerializedName("success")
    public boolean success;

    @SerializedName("url")
    public String url;

    @SerializedName("message")
    public String message;
}
