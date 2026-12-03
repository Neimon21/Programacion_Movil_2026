package com.example.grupo_05_tarea_16_ejercicio_01.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.grupo_05_tarea_16_ejercicio_01.dao.EstanciaDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.HotelDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.SucursalDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.TuristaDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.UsuarioDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.ViajeContratadoDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.VueloDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.VueloTuristaDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Estancia;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Hotel;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Sucursal;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Usuario;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeContratado;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Vuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.VueloTurista;
import com.example.grupo_05_tarea_16_ejercicio_01.util.HashUtil;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Base de datos local Room/SQLite para Smart-Travel Sync (Tarea 16).
 * Incluye las 7 tablas del diagrama ER + tabla Usuarios y extensiones obligatorias
 * de Geolocalización, Control de Sincronización y Multimedia.
 */
@Database(
        entities = {
                Sucursal.class,
                Hotel.class,
                Estancia.class,
                Turista.class,
                ViajeContratado.class,
                Vuelo.class,
                VueloTurista.class,
                Usuario.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDataBase extends RoomDatabase {

    public abstract SucursalDAO sucursalDAO();
    public abstract HotelDAO hotelDAO();
    public abstract EstanciaDAO estanciaDAO();
    public abstract TuristaDAO turistaDAO();
    public abstract ViajeContratadoDAO viajeContratadoDAO();
    public abstract VueloDAO vueloDAO();
    public abstract VueloTuristaDAO vueloTuristaDAO();
    public abstract UsuarioDAO usuarioDAO();

    private static volatile AppDataBase INSTANCE;

    // Pool de hilos para garantizar que toda consulta BD se ejecute fuera del Main/UI Thread
    public static final ExecutorService dbExecutor = Executors.newFixedThreadPool(4);

    public static AppDataBase getDataBase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDataBase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDataBase.class,
                                    "db_smart_travel_sync"
                            )
                            .addCallback(callback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback callback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            // 1. Sucursales (con coordenadas GPS)
            sql(db, "INSERT INTO Sucursales (CodigoSucursal, DireccionSucursal, TelefonoSucursal, latitud, longitud) VALUES (?,?,?,?,?)",
                    1, "Av. 28 de Julio 450, Huacho", "987654321", -11.1067, -77.6050);
            sql(db, "INSERT INTO Sucursales (CodigoSucursal, DireccionSucursal, TelefonoSucursal, latitud, longitud) VALUES (?,?,?,?,?)",
                    2, "Av. Larco 780, Miraflores, Lima", "912345678", -12.1219, -77.0297);
            sql(db, "INSERT INTO Sucursales (CodigoSucursal, DireccionSucursal, TelefonoSucursal, latitud, longitud) VALUES (?,?,?,?,?)",
                    3, "Av. El Sol 320, Cusco", "945678901", -13.5183, -71.9781);

            // 2. Hoteles (con coordenadas GPS)
            sql(db, "INSERT INTO Hoteles (CodigoHotel, NombreHotel, DireccionHotel, CiudadHotel, TelefonoHotel, PlazasHotel, latitud, longitud) VALUES (?,?,?,?,?,?,?,?)",
                    1, "Hotel Costa del Sol", "Malecón Roca 120", "Huacho", "012321001", 40, -11.1089, -77.6114);
            sql(db, "INSERT INTO Hoteles (CodigoHotel, NombreHotel, DireccionHotel, CiudadHotel, TelefonoHotel, PlazasHotel, latitud, longitud) VALUES (?,?,?,?,?,?,?,?)",
                    2, "Hotel Miraflores Park", "Av. Malecón de la Reserva 1035", "Lima", "016104000", 85, -12.1310, -77.0303);
            sql(db, "INSERT INTO Hoteles (CodigoHotel, NombreHotel, DireccionHotel, CiudadHotel, TelefonoHotel, PlazasHotel, latitud, longitud) VALUES (?,?,?,?,?,?,?,?)",
                    3, "Palacio del Inka Hotel", "Plazoleta Santo Domingo 259", "Cusco", "084231961", 60, -13.5200, -71.9756);
            sql(db, "INSERT INTO Hoteles (CodigoHotel, NombreHotel, DireccionHotel, CiudadHotel, TelefonoHotel, PlazasHotel, latitud, longitud) VALUES (?,?,?,?,?,?,?,?)",
                    4, "Casa Andina Select Arequipa", "Plaza de Armas 150", "Arequipa", "054214455", 50, -16.3989, -71.5350);

            // 3. Vuelos
            sql(db, "INSERT INTO Vuelos (NumeroVuelo, FechaVuelo, HoraVuelo, OrigenVuelo, DestinoVuelo, PlazasTotales, PlazasTurista) VALUES (?,?,?,?,?,?,?)",
                    101, "2026-12-10", "08:30", "Lima", "Cusco", 120, 90);
            sql(db, "INSERT INTO Vuelos (NumeroVuelo, FechaVuelo, HoraVuelo, OrigenVuelo, DestinoVuelo, PlazasTotales, PlazasTurista) VALUES (?,?,?,?,?,?,?)",
                    202, "2026-12-12", "14:15", "Lima", "Arequipa", 100, 75);
            sql(db, "INSERT INTO Vuelos (NumeroVuelo, FechaVuelo, HoraVuelo, OrigenVuelo, DestinoVuelo, PlazasTotales, PlazasTurista) VALUES (?,?,?,?,?,?,?)",
                    303, "2026-12-15", "18:00", "Cusco", "Lima", 120, 90);

            // 4. Turistas iniciales
            sql(db, "INSERT INTO Turistas (CodigoTuristas, NombreTurista, ApellidosTurista, DireccionTurista, TelefonoTurista, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?)",
                    1, "Carlos", "Mendoza Quispe", "Jr. Libertad 234, Huacho", "987112233", 1, "2026-11-26 10:00:00");
            sql(db, "INSERT INTO Turistas (CodigoTuristas, NombreTurista, ApellidosTurista, DireccionTurista, TelefonoTurista, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?)",
                    2, "Lucía", "Fernández Rojas", "Av. Grau 510, Barranca", "966445566", 0, "2026-11-26 11:30:00");

            // 5. Estancias iniciales
            sql(db, "INSERT INTO Estancias (CodigoEstancia, Pension, FechaEntrada, FechaSalida, Hoteles_CodigoHotel, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?)",
                    1, "Completa", "2026-12-10", "2026-12-15", 3, 1, "2026-11-26 10:05:00");
            sql(db, "INSERT INTO Estancias (CodigoEstancia, Pension, FechaEntrada, FechaSalida, Hoteles_CodigoHotel, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?)",
                    2, "Media", "2026-12-12", "2026-12-16", 4, 0, "2026-11-26 11:35:00");

            // 6. ViajesContratados iniciales (uno sincronizado y uno pendiente para pruebas)
            sql(db, "INSERT INTO ViajesContratados (CodigoViaje, Turistas_CodigoTuristas, Sucursales_CodigoSucursal, Estancias_CodigoEstancia, ruta_foto, ruta_audio, ruta_video, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?,?,?)",
                    1, 1, 1, 1, null, null, null, 1, "2026-11-26 10:10:00");
            sql(db, "INSERT INTO ViajesContratados (CodigoViaje, Turistas_CodigoTuristas, Sucursales_CodigoSucursal, Estancias_CodigoEstancia, ruta_foto, ruta_audio, ruta_video, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?,?,?,?)",
                    2, 2, 2, 2, null, null, null, 0, "2026-11-26 11:40:00");

            // 7. VuelosTurista iniciales
            sql(db, "INSERT INTO VuelosTurista (CodigoVuelo, Clase, Vuelos_NumeroVuelo, ViajesContratados_CodigoViaje, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?)",
                    1, "Turista", 101, 1, 1, "2026-11-26 10:15:00");
            sql(db, "INSERT INTO VuelosTurista (CodigoVuelo, Clase, Vuelos_NumeroVuelo, ViajesContratados_CodigoViaje, estado_sync, ultima_actualizacion) VALUES (?,?,?,?,?,?)",
                    2, "Ejecutiva", 202, 2, 0, "2026-11-26 11:45:00");

            // 8. Usuarios iniciales para Login (contraseñas con hash SHA-256)
            sql(db, "INSERT INTO Usuarios (id_usuario, username, password_hash, rol, CodigoSucursal) VALUES (?,?,?,?,?)",
                    1, "agente1", HashUtil.sha256("1234"), "AGENTE", 1);
            sql(db, "INSERT INTO Usuarios (id_usuario, username, password_hash, rol, CodigoSucursal) VALUES (?,?,?,?,?)",
                    2, "admin", HashUtil.sha256("admin123"), "ADMIN", 2);
            sql(db, "INSERT INTO Usuarios (id_usuario, username, password_hash, rol, CodigoSucursal) VALUES (?,?,?,?,?)",
                    3, "turista1", HashUtil.sha256("1234"), "TURISTA", null);
        }
    };

    private static void sql(SupportSQLiteDatabase db, String consulta, Object... args) {
        db.execSQL(consulta, args);
    }
}
