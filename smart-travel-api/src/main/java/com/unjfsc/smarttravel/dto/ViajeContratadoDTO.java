package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ViajeContratadoDTO {

    @JsonProperty("CodigoViaje")
    private Integer codigoViaje;

    @JsonProperty("Turistas_CodigoTuristas")
    private Integer turistasCodigoTuristas;

    @JsonProperty("Sucursales_CodigoSucursal")
    private Integer sucursalesCodigoSucursal;

    @JsonProperty("Estancias_CodigoEstancia")
    private Integer estanciasCodigoEstancia;

    @JsonProperty("ruta_foto")
    private String rutaFoto;

    @JsonProperty("ruta_audio")
    private String rutaAudio;

    @JsonProperty("ruta_video")
    private String rutaVideo;

    @JsonProperty("estado_sync")
    private Integer estadoSync;

    @JsonProperty("ultima_actualizacion")
    private String ultimaActualizacion;

    public Integer getCodigoViaje() { return codigoViaje; }
    public void setCodigoViaje(Integer codigoViaje) { this.codigoViaje = codigoViaje; }

    public Integer getTuristasCodigoTuristas() { return turistasCodigoTuristas; }
    public void setTuristasCodigoTuristas(Integer turistasCodigoTuristas) { this.turistasCodigoTuristas = turistasCodigoTuristas; }

    public Integer getSucursalesCodigoSucursal() { return sucursalesCodigoSucursal; }
    public void setSucursalesCodigoSucursal(Integer sucursalesCodigoSucursal) { this.sucursalesCodigoSucursal = sucursalesCodigoSucursal; }

    public Integer getEstanciasCodigoEstancia() { return estanciasCodigoEstancia; }
    public void setEstanciasCodigoEstancia(Integer estanciasCodigoEstancia) { this.estanciasCodigoEstancia = estanciasCodigoEstancia; }

    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    public String getRutaAudio() { return rutaAudio; }
    public void setRutaAudio(String rutaAudio) { this.rutaAudio = rutaAudio; }

    public String getRutaVideo() { return rutaVideo; }
    public void setRutaVideo(String rutaVideo) { this.rutaVideo = rutaVideo; }

    public Integer getEstadoSync() { return estadoSync; }
    public void setEstadoSync(Integer estadoSync) { this.estadoSync = estadoSync; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

}
