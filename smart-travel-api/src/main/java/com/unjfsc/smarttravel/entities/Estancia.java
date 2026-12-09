package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Estancias")
public class Estancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoEstancia")
    private Integer codigoEstancia;

    @Column(name = "uuid", length = 36, unique = true)
    private String uuid;

    @Column(name = "Pension", length = 45)
    private String pension;

    @Column(name = "FechaEntrada", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "FechaSalida", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "Hoteles_CodigoHotel", nullable = false)
    private Integer hotelesCodigoHotel;

    @Column(name = "estado_sync")
    private Integer estadoSync = 1;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    public Integer getCodigoEstancia() { return codigoEstancia; }
    public void setCodigoEstancia(Integer codigoEstancia) { this.codigoEstancia = codigoEstancia; }

    public String getPension() { return pension; }
    public void setPension(String pension) { this.pension = pension; }

    public LocalDate getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(LocalDate fechaEntrada) { this.fechaEntrada = fechaEntrada; }

    public LocalDate getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }

    public Integer getHotelesCodigoHotel() { return hotelesCodigoHotel; }
    public void setHotelesCodigoHotel(Integer hotelesCodigoHotel) { this.hotelesCodigoHotel = hotelesCodigoHotel; }

    public Integer getEstadoSync() { return estadoSync; }
    public void setEstadoSync(Integer estadoSync) { this.estadoSync = estadoSync; }

    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
