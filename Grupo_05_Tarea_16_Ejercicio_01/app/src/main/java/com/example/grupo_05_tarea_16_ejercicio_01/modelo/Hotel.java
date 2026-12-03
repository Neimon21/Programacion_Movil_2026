package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Hoteles")
public class Hotel {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoHotel")
    @SerializedName("CodigoHotel")
    public int codigoHotel;

    @ColumnInfo(name = "NombreHotel")
    @SerializedName("NombreHotel")
    public String nombreHotel;

    @ColumnInfo(name = "DireccionHotel")
    @SerializedName("DireccionHotel")
    public String direccionHotel;

    @ColumnInfo(name = "CiudadHotel")
    @SerializedName("CiudadHotel")
    public String ciudadHotel;

    @ColumnInfo(name = "TelefonoHotel")
    @SerializedName("TelefonoHotel")
    public String telefonoHotel;

    @ColumnInfo(name = "PlazasHotel")
    @SerializedName("PlazasHotel")
    public int plazasHotel;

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
        return (nombreHotel != null ? nombreHotel : "Hotel") + " (" + (ciudadHotel != null ? ciudadHotel : "") + ")";
    }
}
