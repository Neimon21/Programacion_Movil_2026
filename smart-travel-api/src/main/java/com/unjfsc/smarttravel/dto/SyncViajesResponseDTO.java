package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SyncViajesResponseDTO {

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("message")
    private String message;

    @JsonProperty("sincronizados")
    private int sincronizados;

    public SyncViajesResponseDTO() {
    }

    public SyncViajesResponseDTO(boolean success, String message, int sincronizados) {
        this.success = success;
        this.message = message;
        this.sincronizados = sincronizados;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getSincronizados() { return sincronizados; }
    public void setSincronizados(int sincronizados) { this.sincronizados = sincronizados; }
}
