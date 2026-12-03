package com.example.grupo_05_tarea_16_ejercicio_01.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.adapter.VueloReservaAdapter;
import com.example.grupo_05_tarea_16_ejercicio_01.dialog.ReservaVueloDialog;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.*;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.CatalogoRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.ViajeRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.*;

public class RegistroViajeActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private Spinner spTurista, spSucursal, spHotel, spPension;
    private MaterialButton btnRegistrarTurista, btnFechaEntrada, btnFechaSalida, btnAgregarVuelo, btnGuardarViaje;
    private TextView tvResumenEstancia, tvSinReservas, tvMensajeProgreso;
    private View panelProgreso;
    private RecyclerView rvReservas;

    private CatalogoRepository catalogoRepository;
    private ViajeRepository viajeRepository;
    private SessionManager sessionManager;
    private VueloReservaAdapter reservaAdapter;
    private ReservaVueloDialog reservaVueloDialog;
    private ActivityResultLauncher<Intent> turistasLauncher;

    private final List<Turista> turistas = new ArrayList<>();
    private final List<Sucursal> sucursales = new ArrayList<>();
    private final List<Hotel> hoteles = new ArrayList<>();
    private final List<ReservaVuelo> reservas = new ArrayList<>();

    private String fechaEntrada = "", fechaSalida = "";
    private boolean cargandoCatalogos, catalogosCargados, guardandoViaje, sucursalBloqueada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_viaje);

        catalogoRepository = new CatalogoRepository(this);
        viajeRepository = new ViajeRepository(this);
        sessionManager = new SessionManager(this);

        inicializarVistas();
        configurarNavegacion();
        configurarRecyclerView();
        configurarEventos();
        cargarCatalogos();
    }

    private void inicializarVistas() {
        toolbar = findViewById(R.id.toolbarRegistroViaje);
        spTurista = findViewById(R.id.spTuristaViaje);
        spSucursal = findViewById(R.id.spSucursalViaje);
        spHotel = findViewById(R.id.spHotelViaje);
        spPension = findViewById(R.id.spPensionViaje);
        btnRegistrarTurista = findViewById(R.id.btnRegistrarTuristaViaje);
        btnFechaEntrada = findViewById(R.id.btnFechaEntrada);
        btnFechaSalida = findViewById(R.id.btnFechaSalida);
        btnAgregarVuelo = findViewById(R.id.btnAgregarVuelo);
        btnGuardarViaje = findViewById(R.id.btnGuardarViaje);
        tvResumenEstancia = findViewById(R.id.tvResumenEstancia);
        tvSinReservas = findViewById(R.id.tvSinReservas);
        tvMensajeProgreso = findViewById(R.id.tvMensajeProgresoViaje);
        panelProgreso = findViewById(R.id.panelProgresoViaje);
        rvReservas = findViewById(R.id.rvReservasVuelo);
    }

    private void configurarNavegacion() {
        toolbar.setNavigationOnClickListener(v -> confirmarSalida());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { confirmarSalida(); }
        });
        turistasLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), resultado -> cargarCatalogos());
    }

    private void confirmarSalida() {
        if (guardandoViaje) {
            mostrarMensaje(getString(R.string.guardando_datos));
            return;
        }
        boolean tieneDatos = obtenerSeleccionado(spTurista, turistas) != null
                || obtenerSeleccionado(spHotel, hoteles) != null
                || !fechaEntrada.isEmpty() || !fechaSalida.isEmpty() || !reservas.isEmpty();
        if (!tieneDatos) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirmar_salir_registro)
                .setMessage(R.string.mensaje_salir_registro)
                .setNegativeButton(R.string.accion_cancelar, null)
                .setPositiveButton(R.string.accion_descartar, (d, w) -> finish())
                .show();
    }

    private void configurarEventos() {
        btnRegistrarTurista.setOnClickListener(v -> turistasLauncher.launch(new Intent(this, TuristasActivity.class)));
        btnFechaEntrada.setOnClickListener(v -> mostrarSelectorFecha(true));
        btnFechaSalida.setOnClickListener(v -> mostrarSelectorFecha(false));
        btnAgregarVuelo.setOnClickListener(v -> mostrarDialogoVuelo());
        btnGuardarViaje.setOnClickListener(v -> guardarViaje());
    }

    private void cargarCatalogos() {
        if (cargandoCatalogos || guardandoViaje) return;

        Turista tActual = obtenerSeleccionado(spTurista, turistas);
        Sucursal sActual = obtenerSeleccionado(spSucursal, sucursales);
        Hotel hActual = obtenerSeleccionado(spHotel, hoteles);
        int codTurista = tActual != null ? tActual.codigoTuristas : -1;
        int codSucursal = sActual != null ? sActual.codigoSucursal : -1;
        int codHotel = hActual != null ? hActual.codigoHotel : -1;

        cargandoCatalogos = true;
        actualizarControles();

        catalogoRepository.obtenerCatalogos(new CatalogoRepository.ResultadoCallback<CatalogoRepository.Catalogos>() {
            @Override
            public void onSuccess(CatalogoRepository.Catalogos res) {
                if (isFinishing() || isDestroyed()) return;
                turistas.clear(); turistas.addAll(res.turistas);
                sucursales.clear(); sucursales.addAll(res.sucursales);
                hoteles.clear(); hoteles.addAll(res.hoteles);

                configurarSpinnerTuristas(codTurista);
                configurarSpinnerSucursales(codSucursal);
                configurarSpinnerHoteles(codHotel);

                catalogosCargados = true;
                cargandoCatalogos = false;
                actualizarControles();

                if (turistas.isEmpty()) mostrarMensaje("Primero registre un turista.");
                else if (hoteles.isEmpty() || sucursales.isEmpty())
                    mostrarMensaje("No hay suficientes catálogos locales para contratar un viaje.");
            }

            @Override
            public void onError(Exception error) {
                if (isFinishing() || isDestroyed()) return;
                cargandoCatalogos = false;
                catalogosCargados = false;
                actualizarControles();
                Log.e("RegistroViaje", "Error al cargar catálogos", error);
                new MaterialAlertDialogBuilder(RegistroViajeActivity.this)
                        .setMessage(R.string.error_cargar_catalogos)
                        .setPositiveButton("Reintentar", (d, w) -> cargarCatalogos())
                        .setNegativeButton(R.string.accion_cancelar, null)
                        .show();
            }
        });
    }

    private void configurarSpinnerTuristas(int codigoAnterior) {
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.seleccionar_turista));
        int pos = 0;
        for (int i = 0; i < turistas.size(); i++) {
            opciones.add(turistas.get(i).toString().trim());
            if (turistas.get(i).codigoTuristas == codigoAnterior) pos = i + 1;
        }
        configurarSpinner(spTurista, opciones, pos);
    }

    private void configurarSpinnerSucursales(int codigoAnterior) {
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.seleccionar_sucursal));

        Integer sucursalUsuario = sessionManager.getCodigoSucursal();
        sucursalBloqueada = "AGENTE".equalsIgnoreCase(sessionManager.getRol())
                && sucursalUsuario != null && sucursalUsuario > 0;
        int codPreferido = (sucursalBloqueada || codigoAnterior <= 0)
                ? (sucursalUsuario != null ? sucursalUsuario : -1) : codigoAnterior;

        int pos = 0;
        for (int i = 0; i < sucursales.size(); i++) {
            opciones.add(sucursales.get(i).toString());
            if (sucursales.get(i).codigoSucursal == codPreferido) pos = i + 1;
        }
        configurarSpinner(spSucursal, opciones, pos);
        if (sucursalBloqueada && pos == 0)
            mostrarMensaje("La sucursal asignada al agente no está disponible localmente.");
    }

    private void configurarSpinnerHoteles(int codigoAnterior) {
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.seleccionar_hotel));
        int pos = 0;
        for (int i = 0; i < hoteles.size(); i++) {
            opciones.add(hoteles.get(i).toString());
            if (hoteles.get(i).codigoHotel == codigoAnterior) pos = i + 1;
        }
        configurarSpinner(spHotel, opciones, pos);
    }

    private void configurarSpinner(Spinner spinner, List<String> opciones, int posicion) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opciones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(posicion);
    }

    private <T> T obtenerSeleccionado(Spinner spinner, List<T> lista) {
        int pos = spinner.getSelectedItemPosition() - 1;
        return (pos >= 0 && pos < lista.size()) ? lista.get(pos) : null;
    }

    private String obtenerPensionSeleccionada() {
        Object pension = spPension.getSelectedItem();
        return pension != null ? pension.toString() : "";
    }

    private void mostrarSelectorFecha(boolean esEntrada) {
        if (guardandoViaje || cargandoCatalogos) return;

        Calendar cal = Calendar.getInstance();
        String fechaActual = esEntrada ? fechaEntrada : (fechaSalida.isEmpty() ? fechaEntrada : fechaSalida);
        Date parsed = parsearFechaIso(fechaActual, false);
        if (parsed != null) cal.setTime(parsed);

        new DatePickerDialog(this, (view, y, m, d) -> {
            String fecha = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            if (esEntrada) {
                fechaEntrada = fecha;
                btnFechaEntrada.setText(formatearFechaVisual(fechaEntrada));
            } else {
                fechaSalida = fecha;
                btnFechaSalida.setText(formatearFechaVisual(fechaSalida));
            }
            actualizarResumenEstancia();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private Date parsearFechaIso(String fecha, boolean utc) {
        if (fecha == null || fecha.isEmpty()) return null;
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setLenient(false);
            if (utc) fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            return fmt.parse(fecha);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatearFechaVisual(String fecha) {
        Date d = parsearFechaIso(fecha, false);
        return d != null ? new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(d) : fecha;
    }

    private void actualizarResumenEstancia() {
        if (fechaEntrada.isEmpty() || fechaSalida.isEmpty()) {
            tvResumenEstancia.setVisibility(View.GONE);
            return;
        }
        tvResumenEstancia.setVisibility(View.VISIBLE);
        if (!ValidationUtil.esFechaSalidaValida(fechaEntrada, fechaSalida)) {
            tvResumenEstancia.setText(R.string.error_fechas_estancia);
            tvResumenEstancia.setTextColor(ContextCompat.getColor(this, R.color.rojo_error));
            return;
        }
        int noches = calcularNoches();
        tvResumenEstancia.setText(getResources().getQuantityString(R.plurals.cantidad_noches, noches, noches));
        tvResumenEstancia.setTextColor(ContextCompat.getColor(this, R.color.verde_sync));
    }

    private int calcularNoches() {
        Date entrada = parsearFechaIso(fechaEntrada, true);
        Date salida = parsearFechaIso(fechaSalida, true);
        return (entrada == null || salida == null) ? 0
                : (int) ((salida.getTime() - entrada.getTime()) / (24L * 60L * 60L * 1000L));
    }

    // Reservas de vuelos
    private void configurarRecyclerView() {
        reservaAdapter = new VueloReservaAdapter(this::quitarReserva);
        rvReservas.setLayoutManager(new LinearLayoutManager(this));
        rvReservas.setNestedScrollingEnabled(false);
        rvReservas.setAdapter(reservaAdapter);
        actualizarReservas();
    }

    private void mostrarDialogoVuelo() {
        if (guardandoViaje || cargandoCatalogos || (reservaVueloDialog != null && reservaVueloDialog.estaVisible())) return;
        reservaVueloDialog = new ReservaVueloDialog(this);
        reservaVueloDialog.mostrar(reservas, reserva -> {
            reservas.add(reserva);
            actualizarReservas();
        });
    }

    private void quitarReserva(ReservaVuelo reserva) {
        if (guardandoViaje || cargandoCatalogos) return;
        reservas.removeIf(item -> item.numeroVuelo == reserva.numeroVuelo);
        actualizarReservas();
    }

    private void actualizarReservas() {
        reservaAdapter.submitList(new ArrayList<>(reservas));
        boolean vacio = reservas.isEmpty();
        rvReservas.setVisibility(vacio ? View.GONE : View.VISIBLE);
        tvSinReservas.setVisibility(vacio ? View.VISIBLE : View.GONE);
    }

    //Contratación del viaje
    private void guardarViaje() {
        if (guardandoViaje || cargandoCatalogos || !catalogosCargados) return;

        Turista turista = obtenerSeleccionado(spTurista, turistas);
        Sucursal sucursal = obtenerSeleccionado(spSucursal, sucursales);
        Hotel hotel = obtenerSeleccionado(spHotel, hoteles);
        String pension = obtenerPensionSeleccionada();

        if (turista == null) { mostrarMensaje("Seleccione un turista."); return; }
        if (sucursal == null) { mostrarMensaje("Seleccione una sucursal válida."); return; }
        if (hotel == null) { mostrarMensaje("Seleccione un hotel."); return; }

        String errorEstancia = ValidationUtil.validarEstancia(hotel.codigoHotel, pension, fechaEntrada, fechaSalida);
        if (errorEstancia != null) {
            mostrarMensaje(errorEstancia);
            actualizarResumenEstancia();
            return;
        }

        SolicitudViaje solicitud = new SolicitudViaje(
                turista.codigoTuristas, sucursal.codigoSucursal, hotel.codigoHotel,
                pension, fechaEntrada, fechaSalida, reservas);

        guardandoViaje = true;
        actualizarControles();

        viajeRepository.contratarViaje(solicitud, new ViajeRepository.ResultadoCallback<Integer>() {
            @Override
            public void onSuccess(Integer codigoViaje) {
                guardandoViaje = false;
                if (isFinishing() || isDestroyed()) return;
                mostrarMensaje(getString(R.string.viaje_guardado));
                setResult(RESULT_OK, new Intent().putExtra("codigo_viaje", codigoViaje));
                finish();
            }

            @Override
            public void onError(Exception error) {
                guardandoViaje = false;
                if (isFinishing() || isDestroyed()) return;
                actualizarControles();
                Log.e("RegistroViaje", "Error al guardar viaje", error);
                String msg = (error instanceof IllegalArgumentException && error.getMessage() != null)
                        ? error.getMessage() : getString(R.string.error_guardar_viaje);
                new MaterialAlertDialogBuilder(RegistroViajeActivity.this)
                        .setTitle("No se pudo contratar")
                        .setMessage(msg)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        });
    }

    private void actualizarControles() {
        boolean ocupado = cargandoCatalogos || guardandoViaje;
        boolean disponible = catalogosCargados && !ocupado;

        spTurista.setEnabled(disponible);
        spSucursal.setEnabled(disponible && !sucursalBloqueada);
        spHotel.setEnabled(disponible);
        spPension.setEnabled(disponible);
        btnRegistrarTurista.setEnabled(!ocupado);
        btnFechaEntrada.setEnabled(disponible);
        btnFechaSalida.setEnabled(disponible);
        btnAgregarVuelo.setEnabled(disponible);
        btnGuardarViaje.setEnabled(disponible && !turistas.isEmpty() && !sucursales.isEmpty() && !hoteles.isEmpty());

        panelProgreso.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        tvMensajeProgreso.setText(guardandoViaje ? R.string.guardando_datos : R.string.cargando_catalogos);
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (reservaVueloDialog != null) {
            reservaVueloDialog.cerrar();
            reservaVueloDialog = null;
        }
        super.onDestroy();
    }
}