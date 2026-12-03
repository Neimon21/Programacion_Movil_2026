package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class SyncCatalogoResponseDTO {

    @JsonProperty("Hoteles")
    private List<HotelDTO> hoteles;

    @JsonProperty("Sucursales")
    private List<SucursalDTO> sucursales;

    @JsonProperty("Vuelos")
    private List<VueloDTO> vuelos;

    public SyncCatalogoResponseDTO() {
    }

    public SyncCatalogoResponseDTO(List<HotelDTO> hoteles, List<SucursalDTO> sucursales, List<VueloDTO> vuelos) {
        this.hoteles = hoteles;
        this.sucursales = sucursales;
        this.vuelos = vuelos;
    }

    public List<HotelDTO> getHoteles() { return hoteles; }
    public void setHoteles(List<HotelDTO> hoteles) { this.hoteles = hoteles; }

    public List<SucursalDTO> getSucursales() { return sucursales; }
    public void setSucursales(List<SucursalDTO> sucursales) { this.sucursales = sucursales; }

    public List<VueloDTO> getVuelos() { return vuelos; }
    public void setVuelos(List<VueloDTO> vuelos) { this.vuelos = vuelos; }
}
