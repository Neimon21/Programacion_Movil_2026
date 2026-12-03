package com.example.grupo_05_tarea_16_ejercicio_01.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.grupo_05_tarea_16_ejercicio_01.network.ApiConfig;

/**
 * Gestiona la sesión del usuario y el token de autenticación en SharedPreferences.
 */
public class SessionManager {

    private static final String PREF_NAME = "sesion_smart_travel";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ID_USUARIO = "id_usuario";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ROL = "rol";
    private static final String KEY_CODIGO_SUCURSAL = "codigo_sucursal";
    private static final String KEY_MODO_OFFLINE = "modo_offline";
    private static final String KEY_BASE_URL = "base_url";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void guardarSesion(String token, int idUsuario, String username, String rol,
                              Integer codigoSucursal, boolean modoOffline) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);
        editor.putInt(KEY_ID_USUARIO, idUsuario);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_ROL, rol);
        if (codigoSucursal != null) {
            editor.putInt(KEY_CODIGO_SUCURSAL, codigoSucursal);
        } else {
            editor.remove(KEY_CODIGO_SUCURSAL);
        }
        editor.putBoolean(KEY_MODO_OFFLINE, modoOffline);
        editor.apply();
    }

    public boolean estaLogueado() {
        String token = getToken();
        return token != null && !token.isEmpty() && getIdUsuario() != -1;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    public int getIdUsuario() {
        return prefs.getInt(KEY_ID_USUARIO, -1);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getRol() {
        return prefs.getString(KEY_ROL, "");
    }

    public Integer getCodigoSucursal() {
        if (!prefs.contains(KEY_CODIGO_SUCURSAL)) {
            return null;
        }
        return prefs.getInt(KEY_CODIGO_SUCURSAL, -1);
    }

    public boolean esModoOffline() {
        return prefs.getBoolean(KEY_MODO_OFFLINE, false);
    }

    public String getBaseUrl() {
        return prefs.getString(KEY_BASE_URL, ApiConfig.DEFAULT_BASE_URL);
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return;
        }
        String url = baseUrl.trim();
        if (!url.endsWith("/")) {
            url = url + "/";
        }
        prefs.edit().putString(KEY_BASE_URL, url).apply();
    }

    public void cerrarSesion() {
        String baseUrl = getBaseUrl();
        prefs.edit().clear().putString(KEY_BASE_URL, baseUrl).apply();
    }
}
