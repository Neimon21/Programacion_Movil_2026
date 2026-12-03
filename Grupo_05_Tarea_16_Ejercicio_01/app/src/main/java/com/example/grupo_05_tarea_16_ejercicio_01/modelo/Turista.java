package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Turistas")
public class Turista {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoTuristas")
    @SerializedName("CodigoTuristas")
    public int codigoTuristas;

    @ColumnInfo(name = "NombreTurista")
    @SerializedName("NombreTurista")
    public String nombreTurista;

    @ColumnInfo(name = "ApellidosTurista")
    @SerializedName("ApellidosTurista")
    public String apellidosTurista;

    @ColumnInfo(name = "DireccionTurista")
    @SerializedName("DireccionTurista")
    public String direccionTurista;

    @ColumnInfo(name = "TelefonoTurista")
    @SerializedName("TelefonoTurista")
    public String telefonoTurista;

    // Extensión obligatoria: Control de sincronización (0 = pendiente, 1 = sincronizado)
    @ColumnInfo(name = "estado_sync", defaultValue = "0")
    @SerializedName("estado_sync")
    public int estadoSync;

    @ColumnInfo(name = "ultima_actualizacion")
    @SerializedName("ultima_actualizacion")
    public String ultimaActualizacion;

    @NonNull
    @Override
    public String toString() {
        return (nombreTurista != null ? nombreTurista : "") + " " + (apellidosTurista != null ? apellidosTurista : "");
    }
}
