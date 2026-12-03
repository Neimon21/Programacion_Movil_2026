package com.example.grupo_05_tarea_16_ejercicio_01.network.dto;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Usuario;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("token")
    public String token;

    @SerializedName("message")
    public String message;

    @SerializedName("usuario")
    public Usuario usuario;
}
