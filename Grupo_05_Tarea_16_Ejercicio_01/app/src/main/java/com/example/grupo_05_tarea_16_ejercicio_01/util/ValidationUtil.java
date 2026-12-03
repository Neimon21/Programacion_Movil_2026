package com.example.grupo_05_tarea_16_ejercicio_01.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Validaciones de negocio base (compartidas por los módulos de la arquitectura).
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    /**
     * Valida que FechaSalida sea estrictamente posterior a FechaEntrada (formato yyyy-MM-dd).
     */
    public static boolean esFechaSalidaValida(String fechaEntrada, String fechaSalida) {

        if (fechaEntrada == null || fechaSalida == null) {
            return false;
        }
        fechaEntrada = fechaEntrada.trim();
        fechaSalida = fechaSalida.trim();

        String patron = "\\d{4}-\\d{2}-\\d{2}";

        if (!fechaEntrada.matches(patron) || !fechaSalida.matches(patron)) {
            return false;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setLenient(false);

        try {
            Date entrada = sdf.parse(fechaEntrada);
            Date salida = sdf.parse(fechaSalida);

            return entrada != null && salida != null && salida.after(entrada);

        } catch (ParseException e) {
            return false;
        }
    }


    /**
     * Valida que al asignar un vuelo no se excedan PlazasTotales ni PlazasTurista.
     */

    public static boolean hayPlazasDisponibles(int plazasTotales, int plazasTurista,
                                               int reservadasTotales, int reservadasTurista, String clase) {

        if (plazasTotales <= 0 || plazasTurista < 0 || plazasTurista > plazasTotales
                || reservadasTotales < 0 || reservadasTurista < 0 || reservadasTurista > reservadasTotales) {

            return false;
        }

        if (clase == null) {
            return false;
        }

        if (reservadasTotales >= plazasTotales) {
            return false;
        }

        if ("Turista".equalsIgnoreCase(clase.trim())) {
            return reservadasTurista < plazasTurista;
        }

        if ("Ejecutiva".equalsIgnoreCase(clase.trim())) {

            int plazasEjecutivas = plazasTotales - plazasTurista;
            int reservadasEjecutivas = reservadasTotales - reservadasTurista;
            return reservadasEjecutivas < plazasEjecutivas;
        }
        return false;
    }


    public static String ahoraIso() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    public static String validarTurista(String nombre, String apellidos, String direccion, String telefono) {

        if (nombre == null || nombre.trim().isEmpty()) {
            return "Ingrese el nombre del turista.";
        }

        if (nombre.trim().length() > 45) {
            return "El nombre no debe superar los 45 caracteres.";
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            return "Ingrese los apellidos del turista.";
        }

        if (apellidos.trim().length() > 45) {
            return "Los apellidos no deben superar los 45 caracteres.";
        }

        if (direccion != null && direccion.trim().length() > 80) {
            return "La dirección no debe superar los 80 caracteres.";
        }

        if (telefono != null && !telefono.trim().isEmpty()) {

            if (!telefono.trim().matches("[0-9]{7,10}")) {
                return "Ingrese un teléfono válido de 7 a 10 dígitos.";
            }
        }
        return null;
    }

    public static String limpiarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static String validarEstancia(int codigoHotel, String pension, String fechaEntrada, String fechaSalida) {

        if (codigoHotel <= 0) {
            return "Seleccione un hotel.";
        }

        if (pension == null || pension.trim().isEmpty()) {
            return "Seleccione el tipo de pensión.";
        }

        if (pension.trim().length() > 45) {
            return "El tipo de pensión no debe superar los 45 caracteres.";
        }

        if (!esFechaSalidaValida(fechaEntrada, fechaSalida)) {
            return "La fecha de salida debe ser posterior a la fecha de entrada.";
        }
        return null;
    }


}
