package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Sucursales")
public class Sucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoSucursal")
    private Integer codigoSucursal;

    @Column(name = "DireccionSucursal", nullable = false, length = 45)
    private String direccionSucursal;

    @Column(name = "TelefonoSucursal", length = 10)
    private String telefonoSucursal;

    @Column(name = "latitud")
    private Double latitud = 0.0;

    @Column(name = "longitud")
    private Double longitud = 0.0;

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
