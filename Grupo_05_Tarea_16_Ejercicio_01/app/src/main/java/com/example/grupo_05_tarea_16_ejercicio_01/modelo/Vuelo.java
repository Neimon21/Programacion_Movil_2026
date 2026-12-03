package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Vuelos")
public class Vuelo {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "NumeroVuelo")
    @SerializedName("NumeroVuelo")
    public int numeroVuelo;

    @ColumnInfo(name = "FechaVuelo")
    @SerializedName("FechaVuelo")
    public String fechaVuelo;

    @ColumnInfo(name = "HoraVuelo")
    @SerializedName("HoraVuelo")
    public String horaVuelo;

    @ColumnInfo(name = "OrigenVuelo")
    @SerializedName("OrigenVuelo")
    public String origenVuelo;

    @ColumnInfo(name = "DestinoVuelo")
    @SerializedName("DestinoVuelo")
    public String destinoVuelo;

    @ColumnInfo(name = "PlazasTotales")
    @SerializedName("PlazasTotales")
    public int plazasTotales;

    @ColumnInfo(name = "PlazasTurista")
    @SerializedName("PlazasTurista")
    public int plazasTurista;

    @NonNull
    @Override
    public String toString() {
        return "Vuelo #" + numeroVuelo + ": " + origenVuelo + " → " + destinoVuelo + " (" + fechaVuelo + ")";
    }
}
