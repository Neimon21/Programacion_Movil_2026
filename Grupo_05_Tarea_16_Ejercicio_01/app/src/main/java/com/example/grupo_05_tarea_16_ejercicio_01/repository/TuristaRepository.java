package com.example.grupo_05_tarea_16_ejercicio_01.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.grupo_05_tarea_16_ejercicio_01.dao.TuristaDAO;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import java.util.List;

public class TuristaRepository {

    private final AppDataBase database;
    private final TuristaDAO turistaDAO;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface ResultadoCallback<T> {
        void onSuccess(T resultado);
        void onError(Exception error);
    }

    public TuristaRepository(Context context) {
        database = AppDataBase.getDataBase(context.getApplicationContext());
        turistaDAO = database.turistaDAO();
    }

    public LiveData<List<Turista>> observarTodos() {
        return turistaDAO.observarTodos();
    }

    public LiveData<Integer> observarCantidadPendientes() {
        return turistaDAO.observarCantidadPendientes();
    }

    public void registrar(String nombre, String apellidos, String direccion, String telefono, ResultadoCallback<Long> callback) {

        AppDataBase.dbExecutor.execute(() -> {

            try {
                validarDatos(nombre, apellidos, direccion, telefono);
                Turista turista = new Turista();
                asignarDatos(turista, nombre, apellidos, direccion, telefono);
                long codigoGenerado = turistaDAO.insert(turista);
                notificarExito(callback, codigoGenerado);

            } catch (Exception e) {
                notificarError(callback, e);
            }
        });
    }

    public void actualizar(int codigo, String nombre, String apellidos, String direccion, String telefono, ResultadoCallback<Boolean> callback) {

        AppDataBase.dbExecutor.execute(() -> {

            try {
                validarDatos(nombre, apellidos, direccion, telefono);

                database.runInTransaction(() -> {Turista turista = turistaDAO.getById(codigo);

                    if (turista == null) {
                        throw new IllegalStateException("No se encontró el turista.");
                    }
                    asignarDatos(turista, nombre, apellidos, direccion, telefono);
                    turistaDAO.update(turista);
                });
                notificarExito(callback, true);

            } catch (Exception e) {
                notificarError(callback, e);
            }
        });
    }

    private void validarDatos(String nombre, String apellidos, String direccion, String telefono) {

        String error = ValidationUtil.validarTurista(nombre, apellidos, direccion, telefono);

        if (error != null) {
            throw new IllegalArgumentException(error);
        }
    }

    // Asignar información y estado de sincronización
    private void asignarDatos(Turista turista, String nombre, String apellidos, String direccion, String telefono) {

        turista.nombreTurista = ValidationUtil.limpiarTexto(nombre);
        turista.apellidosTurista = ValidationUtil.limpiarTexto(apellidos);
        turista.direccionTurista = ValidationUtil.limpiarTexto(direccion);
        turista.telefonoTurista = ValidationUtil.limpiarTexto(telefono);
        turista.estadoSync = 0;
        turista.ultimaActualizacion = ValidationUtil.ahoraIso();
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
