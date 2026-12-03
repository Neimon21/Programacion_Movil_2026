package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

public class ReservaVuelo {

    public final int numeroVuelo;
    public final String origen;
    public final String destino;
    public final String fecha;
    public final String hora;
    public final String clase;

    public ReservaVuelo(Vuelo vuelo, String clase) {

        this.numeroVuelo = vuelo.numeroVuelo;
        this.origen = vuelo.origenVuelo;
        this.destino = vuelo.destinoVuelo;
        this.fecha = vuelo.fechaVuelo;
        this.hora = vuelo.horaVuelo;
        this.clase = clase;
    }
}
