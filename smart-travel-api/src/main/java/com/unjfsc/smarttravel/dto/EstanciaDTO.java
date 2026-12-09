package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EstanciaDTO {

    @JsonProperty("CodigoEstancia")
    private Integer codigoEstancia;

    @JsonProperty("Pension")
    private String pension;

    @JsonProperty("FechaEntrada")
    private String fechaEntrada;

    @JsonProperty("FechaSalida")
    private String fechaSalida;

    @JsonProperty("Hoteles_CodigoHotel")
    private Integer hotelesCodigoHotel;

    @JsonProperty("estado_sync")
    private Integer estadoSync;

    @JsonProperty("ultima_actualizacion")
    private String ultimaActualizacion;

    public Integer getCodigoEstancia() { return codigoEstancia; }
    public void setCodigoEstancia(Integer codigoEstancia) { this.codigoEstancia = codigoEstancia; }

    public String getPension() { return pension; }
    public void setPension(String pension) { this.pension = pension; }

    public String getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(String fechaEntrada) { this.fechaEntrada = fechaEntrada; }

    public String getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(String fechaSalida) { this.fechaSalida = fechaSalida; }

    public Integer getHotelesCodigoHotel() { return hotelesCodigoHotel; }
    public void setHotelesCodigoHotel(Integer hotelesCodigoHotel) { this.hotelesCodigoHotel = hotelesCodigoHotel; }

    public Integer getEstadoSync() { return estadoSync; }
    public void setEstadoSync(Integer estadoSync) { this.estadoSync = estadoSync; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

}
