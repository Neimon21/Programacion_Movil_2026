package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(
        tableName = "VuelosTurista",
        indices = {
                @Index(value = {"Vuelos_NumeroVuelo"}),
                @Index(value = {"ViajesContratados_CodigoViaje"})
        },
        foreignKeys = {
                @ForeignKey(
                        entity = Vuelo.class,
                        parentColumns = "NumeroVuelo",
                        childColumns = "Vuelos_NumeroVuelo",
                        onDelete = ForeignKey.RESTRICT),
                @ForeignKey(
                        entity = ViajeContratado.class,
                        parentColumns = "CodigoViaje",
                        childColumns = "ViajesContratados_CodigoViaje",
                        onDelete = ForeignKey.CASCADE)
        }
)
public class VueloTurista {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoVuelo")
    @SerializedName("CodigoVuelo")
    public int codigoVuelo;

    @ColumnInfo(name = "Clase")
    @SerializedName("Clase")
    public String clase;

    @ColumnInfo(name = "Vuelos_NumeroVuelo")
    @SerializedName("Vuelos_NumeroVuelo")
    public int vuelosNumeroVuelo;

    @ColumnInfo(name = "ViajesContratados_CodigoViaje")
    @SerializedName("ViajesContratados_CodigoViaje")
    public int viajesContratadosCodigoViaje;

    // Control de sincronización para el envío offline en POST /api/sync-viajes
    @ColumnInfo(name = "estado_sync", defaultValue = "0")
    @SerializedName("estado_sync")
    public int estadoSync;

    @ColumnInfo(name = "ultima_actualizacion")
    @SerializedName("ultima_actualizacion")
    public String ultimaActualizacion;
}
