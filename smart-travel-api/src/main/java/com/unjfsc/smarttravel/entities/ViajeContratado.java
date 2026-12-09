package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ViajesContratados")
public class ViajeContratado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoViaje")
    private Integer codigoViaje;

    @Column(name = "uuid", length = 36, unique = true)
    private String uuid;

    @Column(name = "Turistas_CodigoTuristas", nullable = false)
    private Integer turistasCodigoTuristas;

    @Column(name = "Sucursales_CodigoSucursal", nullable = false)
    private Integer sucursalesCodigoSucursal;

    @Column(name = "Estancias_CodigoEstancia", nullable = false)
    private Integer estanciasCodigoEstancia;

    @Column(name = "ruta_foto", length = 255)
    private String rutaFoto;

    @Column(name = "ruta_audio", length = 255)
    private String rutaAudio;

    @Column(name = "ruta_video", length = 255)
    private String rutaVideo;

    @Column(name = "estado_sync")
    private Integer estadoSync = 1;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    public Integer getCodigoViaje() { return codigoViaje; }
    public void setCodigoViaje(Integer codigoViaje) { this.codigoViaje = codigoViaje; }

    public Integer getTuristasCodigoTuristas() { return turistasCodigoTuristas; }
    public void setTuristasCodigoTuristas(Integer turistasCodigoTuristas) { this.turistasCodigoTuristas = turistasCodigoTuristas; }

    public Integer getSucursalesCodigoSucursal() { return sucursalesCodigoSucursal; }
    public void setSucursalesCodigoSucursal(Integer sucursalesCodigoSucursal) { this.sucursalesCodigoSucursal = sucursalesCodigoSucursal; }

    public Integer getEstanciasCodigoEstancia() { return estanciasCodigoEstancia; }
    public void setEstanciasCodigoEstancia(Integer estanciasCodigoEstancia) { this.estanciasCodigoEstancia = estanciasCodigoEstancia; }

    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    public String getRutaAudio() { return rutaAudio; }
    public void setRutaAudio(String rutaAudio) { this.rutaAudio = rutaAudio; }

    public String getRutaVideo() { return rutaVideo; }
    public void setRutaVideo(String rutaVideo) { this.rutaVideo = rutaVideo; }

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
