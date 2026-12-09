package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "VuelosTurista")
public class VueloTurista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CodigoVuelo")
    private Integer codigoVuelo;

    @Column(name = "uuid", length = 36, unique = true)
    private String uuid;

    @Column(name = "Clase", nullable = false, length = 20)
    private String clase;

    @Column(name = "Vuelos_NumeroVuelo", nullable = false)
    private Integer vuelosNumeroVuelo;

    @Column(name = "ViajesContratados_CodigoViaje", nullable = false)
    private Integer viajesContratadosCodigoViaje;

    @Column(name = "estado_sync")
    private Integer estadoSync = 1;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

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

    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
