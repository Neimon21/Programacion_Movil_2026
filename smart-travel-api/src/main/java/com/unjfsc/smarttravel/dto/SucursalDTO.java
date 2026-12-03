package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.unjfsc.smarttravel.entities.Sucursal;

public class SucursalDTO {

    @JsonProperty("CodigoSucursal")
    private Integer codigoSucursal;

    @JsonProperty("DireccionSucursal")
    private String direccionSucursal;

    @JsonProperty("TelefonoSucursal")
    private String telefonoSucursal;

    @JsonProperty("latitud")
    private Double latitud;

    @JsonProperty("longitud")
    private Double longitud;

    public static SucursalDTO fromEntity(Sucursal s) {
        SucursalDTO dto = new SucursalDTO();
        dto.codigoSucursal = s.getCodigoSucursal();
        dto.direccionSucursal = s.getDireccionSucursal();
        dto.telefonoSucursal = s.getTelefonoSucursal();
        dto.latitud = s.getLatitud() != null ? s.getLatitud() : 0.0;
        dto.longitud = s.getLongitud() != null ? s.getLongitud() : 0.0;
        return dto;
    }

    public Integer getCodigoSucursal() { return codigoSucursal; }
    public void setCodigoSucursal(Integer codigoSucursal) { this.codigoSucursal = codigoSucursal; }

    public String getDireccionSucursal() { return direccionSucursal; }
    public void setDireccionSucursal(String direccionSucursal) { this.direccionSucursal = direccionSucursal; }

    public String getTelefonoSucursal() { return telefonoSucursal; }
    public void setTelefonoSucursal(String telefonoSucursal) { this.telefonoSucursal = telefonoSucursal; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
}
