package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.unjfsc.smarttravel.entities.Usuario;

public class UsuarioDTO {

    @JsonProperty("id_usuario")
    private Integer idUsuario;

    @JsonProperty("username")
    private String username;

    @JsonProperty("rol")
    private String rol;

    @JsonProperty("CodigoSucursal")
    private Integer codigoSucursal;

    public static UsuarioDTO fromEntity(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.idUsuario = u.getIdUsuario();
        dto.username = u.getUsername();
        dto.rol = u.getRol();
        dto.codigoSucursal = u.getCodigoSucursal();
        return dto;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getCodigoSucursal() { return codigoSucursal; }
    public void setCodigoSucursal(Integer codigoSucursal) { this.codigoSucursal = codigoSucursal; }
}
