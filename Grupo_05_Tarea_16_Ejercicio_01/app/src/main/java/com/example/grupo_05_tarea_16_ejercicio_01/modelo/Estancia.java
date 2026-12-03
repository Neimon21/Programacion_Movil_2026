package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(
        tableName = "Estancias",
        indices = {@Index(value = {"Hoteles_CodigoHotel"})},
        foreignKeys = @ForeignKey(
                entity = Hotel.class,
                parentColumns = "CodigoHotel",
                childColumns = "Hoteles_CodigoHotel",
                onDelete = ForeignKey.RESTRICT)
)
public class Estancia {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoEstancia")
    @SerializedName("CodigoEstancia")
    public int codigoEstancia;

    @ColumnInfo(name = "Pension")
    @SerializedName("Pension")
    public String pension;

    @ColumnInfo(name = "FechaEntrada")
    @SerializedName("FechaEntrada")
    public String fechaEntrada;

    @ColumnInfo(name = "FechaSalida")
    @SerializedName("FechaSalida")
    public String fechaSalida;

    @ColumnInfo(name = "Hoteles_CodigoHotel")
    @SerializedName("Hoteles_CodigoHotel")
    public int hotelesCodigoHotel;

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
        return "Estancia #" + codigoEstancia + " (" + pension + ": " + fechaEntrada + " a " + fechaSalida + ")";
    }
}
