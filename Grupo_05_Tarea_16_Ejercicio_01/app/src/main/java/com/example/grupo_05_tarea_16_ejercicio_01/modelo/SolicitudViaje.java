package com.example.grupo_05_tarea_16_ejercicio_01.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SolicitudViaje {

    public final int codigoTurista;
    public final int codigoSucursal;
    public final int codigoHotel;
    public final String pension;
    public final String fechaEntrada;
    public final String fechaSalida;

    public final List<ReservaVuelo> reservas;

    public SolicitudViaje(int codigoTurista, int codigoSucursal, int codigoHotel, String pension,
                          String fechaEntrada, String fechaSalida, List<ReservaVuelo> reservas) {

        this.codigoTurista = codigoTurista;
        this.codigoSucursal = codigoSucursal;
        this.codigoHotel = codigoHotel;
        this.pension = pension;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.reservas = Collections.unmodifiableList(reservas != null ? new ArrayList<>(reservas) : new ArrayList<>());
    }
}
