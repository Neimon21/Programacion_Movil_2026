package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.unjfsc.smarttravel.entities.Hotel;

public class HotelDTO {

    @JsonProperty("CodigoHotel")
    private Integer codigoHotel;

    @JsonProperty("NombreHotel")
    private String nombreHotel;

    @JsonProperty("DireccionHotel")
    private String direccionHotel;

    @JsonProperty("CiudadHotel")
    private String ciudadHotel;

    @JsonProperty("TelefonoHotel")
    private String telefonoHotel;

    @JsonProperty("PlazasHotel")
    private Integer plazasHotel;

    @JsonProperty("latitud")
    private Double latitud;

    @JsonProperty("longitud")
    private Double longitud;

    public static HotelDTO fromEntity(Hotel h) {
        HotelDTO dto = new HotelDTO();
        dto.codigoHotel = h.getCodigoHotel();
        dto.nombreHotel = h.getNombreHotel();
        dto.direccionHotel = h.getDireccionHotel();
        dto.ciudadHotel = h.getCiudadHotel();
        dto.telefonoHotel = h.getTelefonoHotel();
        dto.plazasHotel = h.getPlazasHotel() != null ? h.getPlazasHotel() : 0;
        dto.latitud = h.getLatitud() != null ? h.getLatitud() : 0.0;
        dto.longitud = h.getLongitud() != null ? h.getLongitud() : 0.0;
        return dto;
    }

    public Integer getCodigoHotel() { return codigoHotel; }
    public void setCodigoHotel(Integer codigoHotel) { this.codigoHotel = codigoHotel; }

    public String getNombreHotel() { return nombreHotel; }
    public void setNombreHotel(String nombreHotel) { this.nombreHotel = nombreHotel; }

    public String getDireccionHotel() { return direccionHotel; }
    public void setDireccionHotel(String direccionHotel) { this.direccionHotel = direccionHotel; }

    public String getCiudadHotel() { return ciudadHotel; }
    public void setCiudadHotel(String ciudadHotel) { this.ciudadHotel = ciudadHotel; }

    public String getTelefonoHotel() { return telefonoHotel; }
    public void setTelefonoHotel(String telefonoHotel) { this.telefonoHotel = telefonoHotel; }

    public Integer getPlazasHotel() { return plazasHotel; }
    public void setPlazasHotel(Integer plazasHotel) { this.plazasHotel = plazasHotel; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
}
