package com.example.grupo_05_tarea_16_ejercicio_01.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public final class DispositivoUtil {

    private static final String PREF_NAME = "smart_travel_dispositivo";
    private static final String KEY_DISPOSITIVO_ID = "dispositivo_id";
    private static final String KEY_USUARIO = "usuario_vinculado";
    private static final String KEY_SERVIDOR = "servidor_vinculado";

    private DispositivoUtil() {
    }

    public static synchronized String obtenerId(Context context) {

        SharedPreferences prefs = obtenerPreferencias(context);
        String id = prefs.getString(KEY_DISPOSITIVO_ID, null);

        if (id == null || id.trim().isEmpty()) {

            id = UUID.randomUUID().toString();

            boolean guardado = prefs.edit().putString(KEY_DISPOSITIVO_ID, id).commit();

            if (!guardado) {
                throw new IllegalStateException("No se pudo guardar la identidad de instalación.");
            }
        }
        return id;
    }

    public static synchronized void validarVinculacion(Context context, String usuario, String servidor) {

        if (usuario == null || usuario.trim().isEmpty() || servidor == null || servidor.trim().isEmpty()) {

            throw new IllegalArgumentException("Usuario o servidor inválido.");
        }

        SharedPreferences prefs = obtenerPreferencias(context);
        String usuarioGuardado = prefs.getString(KEY_USUARIO, null);
        String servidorGuardado = prefs.getString(KEY_SERVIDOR, null);

        if (usuarioGuardado == null && servidorGuardado == null) {

            boolean guardado = prefs.edit().putString(KEY_USUARIO, usuario).putString(KEY_SERVIDOR, servidor).commit();

            if (!guardado) {

                throw new IllegalStateException("No se pudo vincular la instalación.");
            }
            return;
        }

        if (!usuario.equals(usuarioGuardado) || !servidor.equals(servidorGuardado)) {

            throw new IllegalStateException("Esta instalación está vinculada a "
                            + "otra cuenta o servidor. No se pueden mezclar sus registros.");
        }
    }

    private static SharedPreferences obtenerPreferencias(Context context) {

        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
