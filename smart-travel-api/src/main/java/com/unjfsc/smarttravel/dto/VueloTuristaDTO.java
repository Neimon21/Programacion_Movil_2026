package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class VueloTuristaDTO {

    @JsonProperty("CodigoVuelo")
    private Integer codigoVuelo;

    @JsonProperty("Clase")
    private String clase;

    @JsonProperty("Vuelos_NumeroVuelo")
    private Integer vuelosNumeroVuelo;

    @JsonProperty("ViajesContratados_CodigoViaje")
    private Integer viajesContratadosCodigoViaje;

    @JsonProperty("estado_sync")
    private Integer estadoSync;

    @JsonProperty("ultima_actualizacion")
    private String ultimaActualizacion;

    public Integer getCodigoVuelo() { return codigoVuelo; }
    public void setCodigoVuelo(Integer codigoVuelo) { this.codigoVuelo = codigoVuelo; }

    public String getClase() { return clase; }
    public void setClase(String clase) { this.clase = clase; }

    public Integer getVuelosNumeroVuelo() { return vuelosNumeroVuelo; }
    public void setVuelosNumeroVuelo(Integer vuelosNumeroVuelo) { this.vuelosNumeroVuelo = vuelosNumeroVuelo; }

    public Integer getViajesContratadosCodigoViaje() { return viajesContratadosCodigoViaje; }
    public void setViajesContratadosCodigoViaje(Integer viajesContratadosCodigoViaje) { this.viajesContratadosCodigoViaje = viajesContratadosCodigoViaje; }

    public Integer getEstadoSync() { return estadoSync; }
    public void setEstadoSync(Integer estadoSync) { this.estadoSync = estadoSync; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

}
