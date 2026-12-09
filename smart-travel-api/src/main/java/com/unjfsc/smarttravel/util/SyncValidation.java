package com.unjfsc.smarttravel.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class SyncValidation {

    private SyncValidation() {
    }

    // validacion de turistas
    public static void validarTurista(String nombre, String apellidos, String direccion, String telefono) {

        validarTexto(nombre, "NombreTurista", 45, true);
        validarTexto(apellidos, "ApellidosTurista", 45, true);
        validarTexto(direccion, "DireccionTurista", 80, false);
        validarTexto(telefono, "TelefonoTurista", 10, false);

        if (telefono != null && !telefono.trim().isEmpty() && !telefono.trim().matches("[0-9]{7,10}")) {

            throw new IllegalArgumentException("Ingrese un teléfono válido de 7 a 10 dígitos.");
        }
    }

    // validacion de estancias
    public static LocalDate parseFecha(String fecha, String campo) {

        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }

        if (!fecha.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {

            throw new IllegalArgumentException("Formato inválido en " + campo + ". Se espera yyyy-MM-dd.");
        }

        try {
            LocalDate resultado = LocalDate.parse(fecha.trim());

            if (resultado.getYear() < 1000) {
                throw new IllegalArgumentException("Año inválido en " + campo);
            }
            return resultado;

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida en " + campo + ": " + fecha);
        }
    }

    public static void validarEstancia(LocalDate entrada, LocalDate salida, String pension) {

        if (entrada == null || salida == null || !salida.isAfter(entrada)) {

            throw new IllegalArgumentException("Validación remota: FechaSalida debe ser posterior a FechaEntrada.");
        }
        validarTexto(pension, "Pension", 45, true);
    }

//validacion de clases y vuelos
    public static String normalizarClase(String clase) {

        if (clase == null || clase.trim().isEmpty()) {
            throw new IllegalArgumentException("La clase del vuelo es obligatoria.");
        }

        if ("Turista".equalsIgnoreCase(clase.trim())) {
            return "Turista";
        }

        if ("Ejecutiva".equalsIgnoreCase(clase.trim())) {
            return "Ejecutiva";
        }
        throw new IllegalArgumentException("Clase de vuelo inválida. Solo se permite Turista o Ejecutiva.");
    }

    //validacion de plazas y reservas
    public static void validarPlazas(Integer numeroVuelo, Integer plazasTotales, Integer plazasTurista,
            long reservadasTotales, long reservadasTurista, String clase) {

        clase = normalizarClase(clase);

        if (plazasTotales == null || plazasTurista == null || plazasTotales <= 0
                || plazasTurista < 0 || plazasTurista > plazasTotales) {

            throw new IllegalArgumentException("Capacidad inválida en el vuelo #" + numeroVuelo);
        }

        if (reservadasTotales < 0 || reservadasTurista < 0 || reservadasTurista > reservadasTotales) {

            throw new IllegalArgumentException("Información de reservas inconsistente.");
        }

        if (reservadasTotales >= plazasTotales) {

            throw new IllegalArgumentException("Validación remota: el vuelo #"
                    + numeroVuelo + " excede el límite de PlazasTotales.");
        }

        if ("Turista".equals(clase) && reservadasTurista >= plazasTurista) {

            throw new IllegalArgumentException(
                    "Validación remota: el vuelo #" + numeroVuelo + " excede el límite de PlazasTurista."
            );
        }

        if ("Ejecutiva".equals(clase)) {

            long plazasEjecutivas = plazasTotales - plazasTurista;
            long reservadasEjecutivas = reservadasTotales - reservadasTurista;

            if (reservadasEjecutivas >= plazasEjecutivas) {

                throw new IllegalArgumentException("Validación remota: el vuelo #"
                        + numeroVuelo + " no tiene plazas Ejecutivas disponibles.");
            }
        }
    }

    //validacion de textos
    private static void validarTexto(String valor, String campo, int longitudMaxima, boolean obligatorio) {

        if (valor == null || valor.trim().isEmpty()) {

            if (obligatorio) {
                throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
            }

            return;
        }

        if (valor.trim().length() > longitudMaxima) {

            throw new IllegalArgumentException(
                    "El campo " + campo + " no debe superar los " + longitudMaxima + " caracteres."
            );
        }
    }
}
