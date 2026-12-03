package com.example.grupo_05_tarea_16_ejercicio_01.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Hotel;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Sucursal;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Vuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import java.util.ArrayList;
import java.util.List;

public class CatalogoRepository {

    private final AppDataBase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface ResultadoCallback<T> {
        void onSuccess(T resultado);
        void onError(Exception error);
    }

    public CatalogoRepository(Context context) {
        database = AppDataBase.getDataBase(context.getApplicationContext());
    }

    // Datos necesarios para contratar un viaje
    public static class Catalogos {

        public final List<Turista> turistas;
        public final List<Hotel> hoteles;
        public final List<Sucursal> sucursales;
        public final List<Vuelo> vuelos;

        public Catalogos(List<Turista> turistas, List<Hotel> hoteles, List<Sucursal> sucursales, List<Vuelo> vuelos) {
            this.turistas = turistas;
            this.hoteles = hoteles;
            this.sucursales = sucursales;
            this.vuelos = vuelos;
        }
    }

    public static class DisponibilidadVuelo {

        public final Vuelo vuelo;
        public final int reservadasTotales;
        public final int reservadasTurista;

        public DisponibilidadVuelo(Vuelo vuelo, int reservadasTotales, int reservadasTurista) {
            this.vuelo = vuelo;
            this.reservadasTotales = reservadasTotales;
            this.reservadasTurista = reservadasTurista;
        }

        public int obtenerDisponiblesTotales() {
            return Math.max(0, vuelo.plazasTotales - reservadasTotales);
        }

        public int obtenerDisponiblesTurista() {
            return Math.max(0, Math.min(obtenerDisponiblesTotales(), vuelo.plazasTurista - reservadasTurista));
        }

        public int obtenerDisponiblesEjecutiva() {
            int plazasEjecutivas = vuelo.plazasTotales - vuelo.plazasTurista;
            int reservadasEjecutivas = reservadasTotales - reservadasTurista;
            return Math.max(0, Math.min(obtenerDisponiblesTotales(), plazasEjecutivas - reservadasEjecutivas));
        }

        public boolean hayDisponibilidad(String clase) {
            return ValidationUtil.hayPlazasDisponibles(vuelo.plazasTotales, vuelo.plazasTurista,
                    reservadasTotales, reservadasTurista, clase);
        }
    }

    public void obtenerCatalogos(ResultadoCallback<Catalogos> callback) {

        AppDataBase.dbExecutor.execute(() -> {

            try {
                Catalogos catalogos = database.runInTransaction(() -> new Catalogos(database.turistaDAO().getAll(),
                        database.hotelDAO().getAll(), database.sucursalDAO().getAll(), database.vueloDAO().getAll()));
                notificarExito(callback, catalogos);

            } catch (Exception e) {
                notificarError(callback, e);
            }
        });
    }

    public void obtenerVuelosConDisponibilidad(ResultadoCallback<List<DisponibilidadVuelo>> callback) {

        AppDataBase.dbExecutor.execute(() -> {

            try {
                List<DisponibilidadVuelo> resultado = database.runInTransaction(() -> {

                    List<DisponibilidadVuelo> lista = new ArrayList<>();

                    List<Vuelo> vuelos = database.vueloDAO().getAll();

                    for (Vuelo vuelo : vuelos) {

                        lista.add(calcularDisponibilidad(vuelo));
                    }
                    return lista;
                });
                notificarExito(callback, resultado);

            } catch (Exception e) {
                notificarError(callback, e);
            }
        });
    }

    // Consultar disponibilidad de un vuelo específico
    public void obtenerDisponibilidad(int numeroVuelo, ResultadoCallback<DisponibilidadVuelo> callback) {

        AppDataBase.dbExecutor.execute(() -> {

            try {
                DisponibilidadVuelo resultado = database.runInTransaction(() -> {

                    Vuelo vuelo = database.vueloDAO().getByNumero(numeroVuelo);

                    if (vuelo == null) {
                        throw new IllegalArgumentException("No se encontró el vuelo.");
                    }
                    return calcularDisponibilidad(vuelo);
                });
                notificarExito(callback, resultado);

            } catch (Exception e) {
                notificarError(callback, e);
            }
        });
    }

    private DisponibilidadVuelo calcularDisponibilidad(Vuelo vuelo) {

        int reservadasTotales = database.vueloTuristaDAO().contarReservasPorVuelo(vuelo.numeroVuelo);
        int reservadasTurista = database.vueloTuristaDAO().contarReservasPorVueloYClase(vuelo.numeroVuelo, "Turista");
        return new DisponibilidadVuelo(vuelo, reservadasTotales, reservadasTurista);
    }

    private <T> void notificarExito(ResultadoCallback<T> callback, T resultado) {

        if (callback != null) {
            mainHandler.post(() -> callback.onSuccess(resultado));
        }
    }

    private <T> void notificarError(ResultadoCallback<T> callback, Exception error) {

        if (callback != null) {
            mainHandler.post(() -> callback.onError(error));
        }
    }
}
