package com.example.grupo_05_tarea_16_ejercicio_01.network;

/**
 * Configuración base del WebService REST (Smart-Travel Sync).
 * 10.0.2.2 apunta al localhost de la PC desde el emulador de Android Studio.
 */
public final class ApiConfig {

    private ApiConfig() {
    }

    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8080/";
    public static final int CONNECT_TIMEOUT_SEC = 5;
    public static final int READ_TIMEOUT_SEC = 10;
    public static final int WRITE_TIMEOUT_SEC = 10;
}
