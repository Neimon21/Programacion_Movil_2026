package com.unjfsc.smarttravel.util;

import java.util.UUID;

public final class SyncIdentity {

    private SyncIdentity() {
    }

    // Identidades de los registros iniciales compartidos.

    public static final String TURISTA_INICIAL = "10000000-0000-4000-8000-000000000001";
    public static final String ESTANCIA_INICIAL = "20000000-0000-4000-8000-000000000001";
    public static final String VIAJE_INICIAL = "30000000-0000-4000-8000-000000000001";
    public static final String RESERVA_INICIAL = "40000000-0000-4000-8000-000000000001";

    public static String validarUuid(String valor, String campo) {

        if (valor == null || valor.isBlank()) {

            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }

        String texto = valor.trim();

        try {

            UUID uuid = UUID.fromString(texto);

            if (!uuid.toString().equalsIgnoreCase(texto)) {

                throw new IllegalArgumentException("Formato UUID incorrecto.");
            }

            return uuid.toString();

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException("UUID inválido en " + campo);
        }
    }
}
