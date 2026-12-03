package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TuristaDTO {

    @JsonProperty("CodigoTuristas")
    private Integer codigoTuristas;

    @JsonProperty("NombreTurista")
    private String nombreTurista;

    @JsonProperty("ApellidosTurista")
    private String apellidosTurista;

    @JsonProperty("DireccionTurista")
    private String direccionTurista;

    @JsonProperty("TelefonoTurista")
    private String telefonoTurista;

    @JsonProperty("estado_sync")
    private Integer estadoSync;

    @JsonProperty("ultima_actualizacion")
    private String ultimaActualizacion;

    public Integer getCodigoTuristas() { return codigoTuristas; }
    public void setCodigoTuristas(Integer codigoTuristas) { this.codigoTuristas = codigoTuristas; }

    public String getNombreTurista() { return nombreTurista; }
    public void setNombreTurista(String nombreTurista) { this.nombreTurista = nombreTurista; }

    public String getApellidosTurista() { return apellidosTurista; }
    public void setApellidosTurista(String apellidosTurista) { this.apellidosTurista = apellidosTurista; }

    public String getDireccionTurista() { return direccionTurista; }
    public void setDireccionTurista(String direccionTurista) { this.direccionTurista = direccionTurista; }

    public String getTelefonoTurista() { return telefonoTurista; }
    public void setTelefonoTurista(String telefonoTurista) { this.telefonoTurista = telefonoTurista; }

    public Integer getEstadoSync() { return estadoSync; }
    public void setEstadoSync(Integer estadoSync) { this.estadoSync = estadoSync; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }
}
