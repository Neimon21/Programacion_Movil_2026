
package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class SyncViajesResponseDTO {

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("message")
    private String message;

    @JsonProperty("sincronizados")
    private int sincronizados;

    @JsonProperty("confirmaciones")
    private List<SyncConfirmacionDTO> confirmaciones = List.of();

    public SyncViajesResponseDTO() {
    }

    public SyncViajesResponseDTO(boolean success, String message, int sincronizados) {

        this.success = success;
        this.message = message;
        this.sincronizados = sincronizados;
    }

    public SyncViajesResponseDTO(boolean success, String message, int sincronizados, List<SyncConfirmacionDTO> confirmaciones) {

        this.success = success;
        this.message = message;
        this.sincronizados = sincronizados;
        this.confirmaciones = confirmaciones != null ? List.copyOf(confirmaciones) : List.of();
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getSincronizados() {
        return sincronizados;
    }

    public void setSincronizados(int sincronizados) {
        this.sincronizados = sincronizados;
    }

    public List<SyncConfirmacionDTO> getConfirmaciones() {
        return confirmaciones;
    }

    public void setConfirmaciones(List<SyncConfirmacionDTO> confirmaciones) {

        this.confirmaciones = confirmaciones != null ? List.copyOf(confirmaciones) : List.of();
    }
}
