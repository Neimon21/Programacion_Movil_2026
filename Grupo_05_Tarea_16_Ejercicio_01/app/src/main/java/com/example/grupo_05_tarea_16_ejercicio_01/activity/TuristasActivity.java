package com.example.grupo_05_tarea_16_ejercicio_01.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.adapter.TuristaAdapter;
import com.example.grupo_05_tarea_16_ejercicio_01.dialog.TuristaDialog;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.TuristaRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TuristasActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private RecyclerView rvTuristas;
    private TextInputEditText etBuscar;
    private TextView tvTotalTuristas;
    private TextView tvPendientesTuristas;
    private View panelVacio;
    private View progresoTuristas;
    private MaterialButton btnRegistrarTurista;
    private TuristaRepository turistaRepository;
    private TuristaAdapter turistaAdapter;
    private TuristaDialog turistaDialog;
    private final List<Turista> listaCompleta = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_turistas);
        turistaRepository = new TuristaRepository(this);
        inicializarVistas();
        configurarToolbar();
        configurarRecyclerView();
        configurarEventos();
        observarTuristas();
    }

    private void inicializarVistas() {

        toolbar = findViewById(R.id.toolbarTuristas);
        rvTuristas = findViewById(R.id.rvTuristas);
        etBuscar = findViewById(R.id.etBuscarTurista);
        tvTotalTuristas = findViewById(R.id.tvTotalTuristas);
        tvPendientesTuristas = findViewById(R.id.tvPendientesTuristas);
        panelVacio = findViewById(R.id.panelTuristasVacio);
        progresoTuristas = findViewById(R.id.progresoTuristas);
        btnRegistrarTurista = findViewById(R.id.btnRegistrarTurista);
    }

    private void configurarToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarRecyclerView() {

        turistaAdapter = new TuristaAdapter(this::mostrarDialogoTurista);
        rvTuristas.setLayoutManager(new LinearLayoutManager(this));
        rvTuristas.setAdapter(turistaAdapter);
    }

    private void configurarEventos() {

        btnRegistrarTurista.setOnClickListener(v -> mostrarDialogoTurista(null));

        etBuscar.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarTuristas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // OBSERVACIÓN DE DATOS LOCALES
    private void observarTuristas() {

        turistaRepository.observarTodos().observe(this, turistas -> {

            progresoTuristas.setVisibility(View.GONE);
            listaCompleta.clear();

            if (turistas != null) {
                listaCompleta.addAll(turistas);
            }
            tvTotalTuristas.setText(String.valueOf(listaCompleta.size()));

            String consulta = etBuscar.getText() != null ? etBuscar.getText().toString() : "";
            filtrarTuristas(consulta);
        });

        turistaRepository.observarCantidadPendientes().observe(this, cantidad -> {
            tvPendientesTuristas.setText(String.valueOf(cantidad != null ? cantidad : 0));
        });
    }

    private void filtrarTuristas(String consulta) {

        String termino = normalizarTexto(consulta);
        List<Turista> resultado = new ArrayList<>();

        for (Turista turista : listaCompleta) {

            String nombreCompleto = normalizarTexto(turista.toString());
            String telefono = normalizarTexto(turista.telefonoTurista);
            String direccion = normalizarTexto(turista.direccionTurista);

            if (termino.isEmpty() || nombreCompleto.contains(termino) || telefono.contains(termino)
                    || direccion.contains(termino)) {
                resultado.add(turista);
            }
        }
        turistaAdapter.submitList(resultado);
        boolean vacio = resultado.isEmpty();
        rvTuristas.setVisibility(vacio ? View.GONE : View.VISIBLE);
        panelVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
    }

    private String normalizarTexto(String texto) {

        if (texto == null) {
            return "";
        }
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return normalizado.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    // REGISTRO Y EDICIÓN
    private void mostrarDialogoTurista(Turista turista) {

        if (turistaDialog != null && turistaDialog.estaVisible()) {
            return;
        }
        turistaDialog = new TuristaDialog(this);
        turistaDialog.mostrar(turista, (codigo, nombre, apellidos, direccion, telefono) -> {

            if (codigo == 0) {
                registrarTurista(nombre, apellidos, direccion, telefono);

            } else {
                actualizarTurista(codigo, nombre, apellidos, direccion, telefono);
            }
        });
    }

    private void registrarTurista(String nombre, String apellidos, String direccion, String telefono) {

        turistaRepository.registrar(nombre, apellidos, direccion, telefono, new TuristaRepository.ResultadoCallback<Long>() {

            @Override
            public void onSuccess(Long resultado) {
                finalizarGuardado(R.string.turista_guardado);
            }

            @Override
            public void onError(Exception error) {
                gestionarError(error);
            }
        });
    }

    private void actualizarTurista(int codigo, String nombre, String apellidos, String direccion, String telefono) {

        turistaRepository.actualizar(codigo, nombre, apellidos, direccion, telefono,
                new TuristaRepository.ResultadoCallback<Boolean>() {

            @Override
            public void onSuccess(Boolean resultado) {
                finalizarGuardado(R.string.turista_actualizado);
            }

            @Override
            public void onError(Exception error) {
                gestionarError(error);
            }
        });
    }

    private void finalizarGuardado(int mensajeRes) {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        if (turistaDialog != null) {
            turistaDialog.cerrar();
            turistaDialog = null;
        }
        Toast.makeText(this, mensajeRes, Toast.LENGTH_SHORT).show();
    }

    private void gestionarError(Exception error) {

        android.util.Log.e("TuristasActivity", "Error al guardar turista", error);

        if (isFinishing() || isDestroyed()) {
            return;
        }

        String mensaje = error instanceof IllegalArgumentException && error.getMessage() != null
                ? error.getMessage() : getString(R.string.error_guardar_datos);

        if (turistaDialog != null && turistaDialog.estaVisible()) {
            turistaDialog.mostrarError(mensaje);

        } else {
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {

        if (turistaDialog != null) {
            turistaDialog.cerrar();
            turistaDialog = null;
        }
        super.onDestroy();
    }
}
