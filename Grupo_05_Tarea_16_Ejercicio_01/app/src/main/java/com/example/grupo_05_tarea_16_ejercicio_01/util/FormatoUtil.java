package com.example.grupo_05_tarea_16_ejercicio_01.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class FormatoUtil {

    private FormatoUtil() {
    }

    public static String formatearFecha(String fecha) {

        if (fecha == null || fecha.trim().isEmpty()) {
            return "Sin fecha";
        }

        try {
            SimpleDateFormat origen = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            origen.setLenient(false);
            SimpleDateFormat destino =new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date resultado = origen.parse(fecha);

            return resultado != null ? destino.format(resultado) : fecha;

        } catch (Exception e) {
            return fecha;
        }
    }

    public static String formatearHora(String hora) {

        if (hora == null || hora.trim().isEmpty()) {
            return "Sin hora";
        }
        return hora.length() >= 5 ? hora.substring(0, 5) : hora;
    }

    public static String nombreCompleto(String nombre, String apellidos) {

        return ((nombre != null ? nombre : "") + " " + (apellidos != null ? apellidos : "")).trim();
    }

    public static String textoDisponible(String texto) {

        return texto == null || texto.trim().isEmpty() ? "No especificado" : texto;
    }

    public static int calcularNoches(String fechaEntrada, String fechaSalida) {

        if (!ValidationUtil.esFechaSalidaValida(fechaEntrada, fechaSalida)) {
            return 0;
        }

        try {
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            formato.setLenient(false);
            formato.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date entrada = formato.parse(fechaEntrada);
            Date salida = formato.parse(fechaSalida);

            if (entrada == null || salida == null) {
                return 0;
            }
            return (int) ((salida.getTime() - entrada.getTime()) / 86400000L);

        } catch (Exception e) {
            return 0;
        }
    }
}
