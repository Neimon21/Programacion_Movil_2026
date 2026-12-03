package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginResponseDTO {

    @JsonProperty("token")
    private String token;

    @JsonProperty("message")
    private String message;

    @JsonProperty("usuario")
    private UsuarioDTO usuario;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String token, String message, UsuarioDTO usuario) {
        this.token = token;
        this.message = message;
        this.usuario = usuario;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }
}
