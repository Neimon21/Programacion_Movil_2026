package com.example.grupo_05_tarea_16_ejercicio_01.dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ReservaVuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.CatalogoRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.CatalogoRepository.DisponibilidadVuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.CatalogoRepository.ResultadoCallback;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;

public class ReservaVueloDialog {

    private final Context context;
    private final CatalogoRepository catalogoRepository;
    private final List<DisponibilidadVuelo> vuelosDisponibles = new ArrayList<>();
    private final List<ReservaVuelo> reservasSeleccionadas = new ArrayList<>();

    private AlertDialog dialog;
    private Spinner spVuelo, spClaseVuelo;
    private TextView tvFechaHora, tvPlazasTotales, tvPlazasTurista, tvPlazasEjecutiva, tvError;
    private View progreso, cardDisponibilidad;
    private boolean cargando = false;

    public interface ReservaListener {
        void onAgregarReserva(ReservaVuelo reserva);
    }

    public ReservaVueloDialog(Context context) {
        this.context = context;
        this.catalogoRepository = new CatalogoRepository(context);
    }

    public void mostrar(List<ReservaVuelo> reservas, ReservaListener listener) {
        if (estaVisible()) return;

        reservasSeleccionadas.clear();
        if (reservas != null) reservasSeleccionadas.addAll(reservas);
        vuelosDisponibles.clear();

        View vista = LayoutInflater.from(context).inflate(R.layout.dialog_reserva_vuelo, null);
        inicializarVistas(vista);

        dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.agregar_vuelo)
                .setView(vista)
                .setPositiveButton(R.string.agregar_vuelo, null)
                .setNegativeButton(R.string.accion_cancelar, null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> agregarReserva(listener));
            configurarSpinners();
            cargarVuelos();
        });
        dialog.show();
    }

    private void inicializarVistas(View v) {
        spVuelo = v.findViewById(R.id.spVuelo);
        spClaseVuelo = v.findViewById(R.id.spClaseVuelo);
        tvFechaHora = v.findViewById(R.id.tvFechaHoraVuelo);
        tvPlazasTotales = v.findViewById(R.id.tvPlazasTotales);
        tvPlazasTurista = v.findViewById(R.id.tvPlazasTurista);
        tvPlazasEjecutiva = v.findViewById(R.id.tvPlazasEjecutiva);
        tvError = v.findViewById(R.id.tvErrorReservaVuelo);
        progreso = v.findViewById(R.id.progresoReservaVuelo);
        cardDisponibilidad = v.findViewById(R.id.cardDisponibilidadVuelo);
    }

    private void configurarSpinners() {
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                actualizarDisponibilidad();
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {
                actualizarDisponibilidad();
            }
        };
        spVuelo.setOnItemSelectedListener(listener);
        spClaseVuelo.setOnItemSelectedListener(listener);
    }

    private void cargarVuelos() {
        establecerCargando(true);
        cardDisponibilidad.setVisibility(View.GONE);

        catalogoRepository.obtenerVuelosConDisponibilidad(new ResultadoCallback<List<DisponibilidadVuelo>>() {
            @Override
            public void onSuccess(List<DisponibilidadVuelo> resultado) {
                if (!estaVisible()) return;
                vuelosDisponibles.clear();
                vuelosDisponibles.addAll(resultado);

                List<String> opciones = new ArrayList<>();
                opciones.add(context.getString(R.string.seleccionar_vuelo));
                for (DisponibilidadVuelo item : vuelosDisponibles) opciones.add(item.vuelo.toString());

                ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, opciones);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spVuelo.setAdapter(adapter);

                establecerCargando(false);
                actualizarDisponibilidad();
            }

            @Override
            public void onError(Exception error) {
                if (!estaVisible()) return;
                establecerCargando(false);
                mostrarError(R.string.error_cargar_vuelos);
            }
        });
    }

    private DisponibilidadVuelo obtenerVueloSeleccionado() {
        int pos = spVuelo.getSelectedItemPosition() - 1;
        return (pos >= 0 && pos < vuelosDisponibles.size()) ? vuelosDisponibles.get(pos) : null;
    }

    private String obtenerClaseSeleccionada() {
        Object clase = spClaseVuelo.getSelectedItem();
        return clase != null ? clase.toString() : "";
    }

    private boolean vueloYaSeleccionado(int numeroVuelo) {
        for (ReservaVuelo r : reservasSeleccionadas) {
            if (r.numeroVuelo == numeroVuelo) return true;
        }
        return false;
    }

    private void actualizarDisponibilidad() {
        if (!estaVisible() || cargando) return;
        tvError.setVisibility(View.GONE);

        DisponibilidadVuelo item = obtenerVueloSeleccionado();
        if (item == null) {
            cardDisponibilidad.setVisibility(View.GONE);
            habilitarAgregar(false);
            if (vuelosDisponibles.isEmpty()) mostrarError(R.string.sin_vuelos);
            return;
        }

        cardDisponibilidad.setVisibility(View.VISIBLE);
        tvFechaHora.setText(item.vuelo.fechaVuelo + " · " + item.vuelo.horaVuelo);
        tvPlazasTotales.setText(context.getString(R.string.plazas_totales_disponibles, item.obtenerDisponiblesTotales()));
        tvPlazasTurista.setText(context.getString(R.string.plazas_turista_disponibles, item.obtenerDisponiblesTurista()));
        tvPlazasEjecutiva.setText(context.getString(R.string.plazas_ejecutiva_disponibles, item.obtenerDisponiblesEjecutiva()));

        if (vueloYaSeleccionado(item.vuelo.numeroVuelo)) {
            habilitarAgregar(false);
            mostrarError(R.string.vuelo_ya_seleccionado);
            return;
        }

        boolean disponible = item.hayDisponibilidad(obtenerClaseSeleccionada());
        habilitarAgregar(disponible);
        if (!disponible) mostrarError(R.string.vuelo_sin_plazas);
    }

    private void agregarReserva(ReservaListener listener) {
        DisponibilidadVuelo item = obtenerVueloSeleccionado();
        if (cargando || item == null) {
            return;
        }

        int numeroVuelo = item.vuelo.numeroVuelo;
        String clase = obtenerClaseSeleccionada();
        if (vueloYaSeleccionado(numeroVuelo)) {
            actualizarDisponibilidad();
            return;
        }
        establecerCargando(true);
        catalogoRepository.obtenerDisponibilidad(numeroVuelo, new ResultadoCallback<DisponibilidadVuelo>() {
            @Override
            public void onSuccess(DisponibilidadVuelo resultado) {
                if (!estaVisible()) return;
                for (int i = 0; i < vuelosDisponibles.size(); i++) {
                    if (vuelosDisponibles.get(i).vuelo.numeroVuelo == numeroVuelo) {
                        vuelosDisponibles.set(i, resultado);
                        break;
                    }
                }
                establecerCargando(false);
                actualizarDisponibilidad();
                if (!resultado.hayDisponibilidad(clase)) return;

                cerrar();
                listener.onAgregarReserva(new ReservaVuelo(resultado.vuelo, clase));
            }

            @Override
            public void onError(Exception error) {
                if (!estaVisible()) return;
                establecerCargando(false);
                actualizarDisponibilidad();
                mostrarError(R.string.error_cargar_vuelos);
            }
        });
    }

    private void establecerCargando(boolean valor) {
        cargando = valor;
        if (!estaVisible()) return;
        progreso.setVisibility(valor ? View.VISIBLE : View.GONE);
        spVuelo.setEnabled(!valor);
        spClaseVuelo.setEnabled(!valor);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!valor);
        dialog.setCancelable(!valor);
        dialog.setCanceledOnTouchOutside(!valor);
        habilitarAgregar(false);
    }

    private void habilitarAgregar(boolean habilitado) {
        if (estaVisible()) dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(habilitado && !cargando);
    }

    private void mostrarError(@StringRes int resId) {
        tvError.setText(resId);
        tvError.setVisibility(View.VISIBLE);
    }

    public boolean estaVisible() {
        return dialog != null && dialog.isShowing();
    }

    public void cerrar() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }
}