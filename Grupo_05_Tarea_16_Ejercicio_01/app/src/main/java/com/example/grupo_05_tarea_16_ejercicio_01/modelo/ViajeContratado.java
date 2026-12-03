package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(
        tableName = "ViajesContratados",
        indices = {
                @Index(value = {"Turistas_CodigoTuristas"}),
                @Index(value = {"Sucursales_CodigoSucursal"}),
                @Index(value = {"Estancias_CodigoEstancia"})
        },
        foreignKeys = {
                @ForeignKey(
                        entity = Turista.class,
                        parentColumns = "CodigoTuristas",
                        childColumns = "Turistas_CodigoTuristas",
                        onDelete = ForeignKey.RESTRICT),
                @ForeignKey(
                        entity = Sucursal.class,
                        parentColumns = "CodigoSucursal",
                        childColumns = "Sucursales_CodigoSucursal",
                        onDelete = ForeignKey.RESTRICT),
                @ForeignKey(
                        entity = Estancia.class,
                        parentColumns = "CodigoEstancia",
                        childColumns = "Estancias_CodigoEstancia",
                        onDelete = ForeignKey.RESTRICT)
        }
)
public class ViajeContratado {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CodigoViaje")
    @SerializedName("CodigoViaje")
    public int codigoViaje;

    @ColumnInfo(name = "Turistas_CodigoTuristas")
    @SerializedName("Turistas_CodigoTuristas")
    public int turistasCodigoTuristas;

    @ColumnInfo(name = "Sucursales_CodigoSucursal")
    @SerializedName("Sucursales_CodigoSucursal")
    public int sucursalesCodigoSucursal;

    @ColumnInfo(name = "Estancias_CodigoEstancia")
    @SerializedName("Estancias_CodigoEstancia")
    public int estanciasCodigoEstancia;

    // Extensión obligatoria: Multimedia (solo rutas locales o URLs, prohibido BLOB)
    @ColumnInfo(name = "ruta_foto")
    @SerializedName("ruta_foto")
    public String rutaFoto;

    @ColumnInfo(name = "ruta_audio")
    @SerializedName("ruta_audio")
    public String rutaAudio;

    @ColumnInfo(name = "ruta_video")
    @SerializedName("ruta_video")
    public String rutaVideo;

    // Extensión obligatoria: Control de sincronización (0 = pendiente, 1 = sincronizado)
    @ColumnInfo(name = "estado_sync", defaultValue = "0")
    @SerializedName("estado_sync")
    public int estadoSync;

    @ColumnInfo(name = "ultima_actualizacion")
    @SerializedName("ultima_actualizacion")
    public String ultimaActualizacion;
}
