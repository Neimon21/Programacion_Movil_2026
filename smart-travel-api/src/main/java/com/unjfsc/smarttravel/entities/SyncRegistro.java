package com.unjfsc.smarttravel.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "SyncRegistro",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sync_registro",
                        columnNames = {
                                "usuario",
                                "dispositivo_id",
                                "tipo_entidad",
                                "id_local"
                        }
                )
        }
)
public class SyncRegistro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario", nullable = false, length = 100)
    private String usuario;

    @Column(name = "dispositivo_id", nullable = false, length = 36)
    private String dispositivoId;

    @Column(name = "tipo_entidad", nullable = false, length = 30)
    private String tipoEntidad;

    @Column(name = "id_local", nullable = false)
    private Integer idLocal;

    @Column(name = "id_remoto", nullable = false)
    private Integer idRemoto;

    @Column(name = "ultima_sincronizacion", nullable = false)
    private LocalDateTime ultimaSincronizacion;

    public SyncRegistro() {
    }

    public SyncRegistro(String usuario, String dispositivoId, String tipoEntidad, Integer idLocal, Integer idRemoto) {

        this.usuario = usuario;
        this.dispositivoId = dispositivoId;
        this.tipoEntidad = tipoEntidad;
        this.idLocal = idLocal;
        this.idRemoto = idRemoto;
        this.ultimaSincronizacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getDispositivoId() {
        return dispositivoId;
    }

    public void setDispositivoId(String dispositivoId) {
        this.dispositivoId = dispositivoId;
    }

    public String getTipoEntidad() {
        return tipoEntidad;
    }

    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
    }

    public Integer getIdLocal() {
        return idLocal;
    }

    public void setIdLocal(Integer idLocal) {
        this.idLocal = idLocal;
    }

    public Integer getIdRemoto() {
        return idRemoto;
    }

    public void setIdRemoto(Integer idRemoto) {
        this.idRemoto = idRemoto;
    }

    public LocalDateTime getUltimaSincronizacion() {
        return ultimaSincronizacion;
    }

    public void setUltimaSincronizacion(
            LocalDateTime ultimaSincronizacion) {

        this.ultimaSincronizacion = ultimaSincronizacion;
    }
}
