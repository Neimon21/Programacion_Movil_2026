package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Hoteles")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoHotel")
    private Integer codigoHotel;

    @Column(name = "NombreHotel", nullable = false, length = 45)
    private String nombreHotel;

    @Column(name = "DireccionHotel", length = 45)
    private String direccionHotel;

    @Column(name = "CiudadHotel", length = 45)
    private String ciudadHotel;

    @Column(name = "TelefonoHotel", length = 10)
    private String telefonoHotel;

    @Column(name = "PlazasHotel")
    private Integer plazasHotel = 0;

    @Column(name = "latitud")
    private Double latitud = 0.0;

    @Column(name = "longitud")
    private Double longitud = 0.0;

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
