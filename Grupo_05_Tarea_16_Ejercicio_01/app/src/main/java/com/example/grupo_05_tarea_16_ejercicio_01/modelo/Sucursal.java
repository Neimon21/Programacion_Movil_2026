package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Sucursales")
public class Sucursal {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoSucursal")
    @SerializedName("CodigoSucursal")
    public int codigoSucursal;

    @ColumnInfo(name = "DireccionSucursal")
    @SerializedName("DireccionSucursal")
    public String direccionSucursal;

    @ColumnInfo(name = "TelefonoSucursal")
    @SerializedName("TelefonoSucursal")
    public String telefonoSucursal;

    // Extensión obligatoria: Geolocalización
    @ColumnInfo(name = "latitud")
    @SerializedName("latitud")
    public double latitud;

    @ColumnInfo(name = "longitud")
    @SerializedName("longitud")
    public double longitud;

    @NonNull
    @Override
    public String toString() {
        return "Sucursal #" + codigoSucursal + " - " + (direccionSucursal != null ? direccionSucursal : "");
    }
}
