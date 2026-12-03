package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

/**
 * Extensión obligatoria para Login y Control de Acceso (Tarea 16).
 */
@Entity(
        tableName = "Usuarios",
        indices = {
                @Index(value = {"username"}, unique = true),
                @Index(value = {"CodigoSucursal"})
        },
        foreignKeys = @ForeignKey(
                entity = Sucursal.class,
                parentColumns = "CodigoSucursal",
                childColumns = "CodigoSucursal",
                onDelete = ForeignKey.SET_NULL)
)
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_usuario")
    @SerializedName("id_usuario")
    public int idUsuario;

    @ColumnInfo(name = "username")
    @SerializedName("username")
    public String username;

    @ColumnInfo(name = "password_hash")
    @SerializedName("password_hash")
    public String passwordHash;

    @ColumnInfo(name = "rol")
    @SerializedName("rol")
    public String rol;

    // Opcional según especificación
    @ColumnInfo(name = "CodigoSucursal")
    @SerializedName("CodigoSucursal")
    public Integer codigoSucursal;
}
