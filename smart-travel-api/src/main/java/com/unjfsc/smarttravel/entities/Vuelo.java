package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "Vuelos")
public class Vuelo {

    @Id
    @Column(name = "NumeroVuelo")
    private Integer numeroVuelo;

    @Column(name = "FechaVuelo", nullable = false)
    private LocalDate fechaVuelo;

    @Column(name = "HoraVuelo", nullable = false)
    private LocalTime horaVuelo;

    @Column(name = "OrigenVuelo", nullable = false, length = 45)
    private String origenVuelo;

    @Column(name = "DestinoVuelo", nullable = false, length = 45)
    private String destinoVuelo;

    @Column(name = "PlazasTotales", nullable = false)
    private Integer plazasTotales;

    @Column(name = "PlazasTurista", nullable = false)
    private Integer plazasTurista;

    public Integer getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(Integer numeroVuelo) { this.numeroVuelo = numeroVuelo; }

    public LocalDate getFechaVuelo() { return fechaVuelo; }
    public void setFechaVuelo(LocalDate fechaVuelo) { this.fechaVuelo = fechaVuelo; }

    public LocalTime getHoraVuelo() { return horaVuelo; }
    public void setHoraVuelo(LocalTime horaVuelo) { this.horaVuelo = horaVuelo; }

    public String getOrigenVuelo() { return origenVuelo; }
    public void setOrigenVuelo(String origenVuelo) { this.origenVuelo = origenVuelo; }

    public String getDestinoVuelo() { return destinoVuelo; }
    public void setDestinoVuelo(String destinoVuelo) { this.destinoVuelo = destinoVuelo; }

    public Integer getPlazasTotales() { return plazasTotales; }
    public void setPlazasTotales(Integer plazasTotales) { this.plazasTotales = plazasTotales; }

    public Integer getPlazasTurista() { return plazasTurista; }
    public void setPlazasTurista(Integer plazasTurista) { this.plazasTurista = plazasTurista; }
}
