package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Turistas")
public class Turista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoTuristas")
    private Integer codigoTuristas;

    @Column(name = "uuid", length = 36, unique = true)
    private String uuid;

    @Column(name = "NombreTurista", nullable = false, length = 45)
    private String nombreTurista;

    @Column(name = "ApellidosTurista", nullable = false, length = 45)
    private String apellidosTurista;

    @Column(name = "DireccionTurista", length = 80)
    private String direccionTurista;

    @Column(name = "TelefonoTurista", length = 10)
    private String telefonoTurista;

    @Column(name = "estado_sync")
    private Integer estadoSync = 1;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    public Integer getCodigoTuristas() { return codigoTuristas; }
    public void setCodigoTuristas(Integer codigoTuristas) { this.codigoTuristas = codigoTuristas; }

    public String getNombreTurista() { return nombreTurista; }
    public void setNombreTurista(String nombreTurista) { this.nombreTurista = nombreTurista; }

    public String getApellidosTurista() { return apellidosTurista; }
    public void setApellidosTurista(String apellidosTurista) { this.apellidosTurista = apellidosTurista; }

    public String getDireccionTurista() { return direccionTurista; }
    public void setDireccionTurista(String direccionTurista) { this.direccionTurista = direccionTurista; }

    public String getTelefonoTurista() { return telefonoTurista; }
    public void setTelefonoTurista(String telefonoTurista) { this.telefonoTurista = telefonoTurista; }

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
