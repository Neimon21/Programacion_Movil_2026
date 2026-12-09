package com.example.grupo_05_tarea_16_ejercicio_01.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.DetalleViajeActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.LoginActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.MainActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.RegistroViajeActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.TuristasActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.adapter.ViajeAdapter;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeDetalle;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.SyncRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.ViajeRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ViajesFragment extends Fragment {

    private ViajeRepository viajeRepository;
    private SyncRepository syncRepository;
    private ViajeAdapter viajeAdapter;
    private RecyclerView rvViajes;
    private TextView tvTotalViajes, tvViajesPendientes;
    private TextInputEditText etBuscar;
    private MaterialButton btnSincronizar;
    private View panelVacio, progresoViajes;

    private boolean datosCargados = false;
    private boolean sincronizando = false;
    private final List<ViajeDetalle> listaCompleta = new ArrayList<>();

    private final ActivityResultLauncher<Intent> detalleLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultado -> {
                Intent datos = resultado.getData();
                if (resultado.getResultCode() != Activity.RESULT_OK || datos == null) return;
                int codigoViaje = datos.getIntExtra(DetalleViajeActivity.EXTRA_CODIGO_VIAJE, -1);
                if (datos.getBooleanExtra(DetalleViajeActivity.EXTRA_ABRIR_MULTIMEDIA, false)
                        && codigoViaje > 0 && getActivity() instanceof MainActivity) {
                    MainActivity main = (MainActivity) getActivity();
                    main.codigoViajeSeleccionado = codigoViaje;
                    main.irA(R.id.nav_multimedia);
                }
            });

    public ViajesFragment() {
        super(R.layout.fragment_viajes);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        datosCargados = false;
        sincronizando = false;
        listaCompleta.clear();
        viajeRepository = new ViajeRepository(requireContext());
        syncRepository = new SyncRepository(requireContext());

        rvViajes = view.findViewById(R.id.rvViajes);
        tvTotalViajes = view.findViewById(R.id.tvTotalViajes);
        tvViajesPendientes = view.findViewById(R.id.tvViajesPendientes);
        etBuscar = view.findViewById(R.id.etBuscarViaje);
        btnSincronizar = view.findViewById(R.id.btnSincronizarViajes);
        panelVacio = view.findViewById(R.id.panelViajesVacio);
        progresoViajes = view.findViewById(R.id.progresoViajes);

        viajeAdapter = new ViajeAdapter(this::abrirDetalleViaje);
        rvViajes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvViajes.setAdapter(viajeAdapter);

        configurarEventos(view);
        observarViajes();
    }

    private void configurarEventos(View view) {
        view.findViewById(R.id.btnGestionTuristas).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), TuristasActivity.class)));
        view.findViewById(R.id.btnNuevoViaje).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), RegistroViajeActivity.class)));
        btnSincronizar.setOnClickListener(v -> ejecutarSincronizacion());

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filtrarViajes(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void ejecutarSincronizacion() {
        if (sincronizando) return;
        if (SyncRepository.estaSincronizando()) {
            Toast.makeText(requireContext(), "Ya existe una sincronización en curso.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Conservar la referencia a esta versión de la vista.
        final View vistaActual = getView();
        if (vistaActual == null) return;

        sincronizando = true;
        actualizarEstadoBotonSync(true);

        syncRepository.sincronizarTodo(new SyncRepository.SyncCallback() {
            @Override
            public void onSuccess(SyncRepository.SyncResultado resultado) {
                if (!vistaVigente(vistaActual)) return;
                sincronizando = false;
                actualizarEstadoBotonSync(false);

                String resumen = "Registros confirmados localmente: " + resultado.registrosSubidos
                        + "\n\nCatálogos recibidos:"
                        + "\nHoteles: " + resultado.hotelesActualizados
                        + "\nSucursales: " + resultado.sucursalesActualizadas
                        + "\nVuelos: " + resultado.vuelosActualizados
                        + "\n\nLos registros modificados durante el envío permanecerán pendientes.";

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.sync_titulo_exito)
                        .setMessage(resumen)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }

            @Override
            public void onAuthRequired(String mensaje) {
                if (!vistaVigente(vistaActual)) return;
                sincronizando = false;
                actualizarEstadoBotonSync(false);

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.sync_titulo_sesion)
                        .setMessage(mensaje)
                        .setNegativeButton(R.string.accion_cancelar, null)
                        .setPositiveButton(R.string.sync_ir_login, (dialog, which) -> {
                            new SessionManager(requireContext()).cerrarSesion();
                            Intent intent = new Intent(requireActivity(), LoginActivity.class)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .show();
            }

            @Override
            public void onError(String mensaje) {
                if (!vistaVigente(vistaActual)) return;
                sincronizando = false;
                actualizarEstadoBotonSync(false);

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.sync_titulo_error)
                        .setMessage(mensaje)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        });
    }

    private boolean vistaVigente(View vista) {
        return isAdded() && getView() == vista && btnSincronizar != null;
    }

    private void actualizarEstadoBotonSync(boolean enProceso) {
        if (btnSincronizar == null) return;
        btnSincronizar.setEnabled(!enProceso);
        btnSincronizar.setText(enProceso ? R.string.sincronizando_servidor : R.string.sincronizar_ahora);
    }

    private void observarViajes() {
        viajeRepository.observarViajes().observe(getViewLifecycleOwner(), viajes -> {
            datosCargados = true;
            progresoViajes.setVisibility(View.GONE);
            listaCompleta.clear();
            if (viajes != null) listaCompleta.addAll(viajes);
            tvTotalViajes.setText(String.valueOf(listaCompleta.size()));
            filtrarViajes(etBuscar.getText() != null ? etBuscar.getText().toString() : "");
        });

        viajeRepository.observarCantidadPendientes().observe(getViewLifecycleOwner(),
                cantidad -> tvViajesPendientes.setText(String.valueOf(cantidad != null ? cantidad : 0)));
    }

    private void filtrarViajes(String consulta) {
        if (!datosCargados || viajeAdapter == null) return;
        String termino = normalizarTexto(consulta);
        List<ViajeDetalle> resultado = new ArrayList<>();

        if (termino.isEmpty()) {
            resultado.addAll(listaCompleta);
        } else {
            for (ViajeDetalle v : listaCompleta) {
                String turista = normalizarTexto(textoSeguro(v.nombreTurista) + " " + textoSeguro(v.apellidosTurista));
                if (turista.contains(termino) || normalizarTexto(v.nombreHotel).contains(termino)
                        || normalizarTexto(v.ciudadHotel).contains(termino)
                        || String.valueOf(v.codigoViaje).contains(termino)) {
                    resultado.add(v);
                }
            }
        }

        viajeAdapter.submitList(resultado);
        boolean vacio = resultado.isEmpty();
        rvViajes.setVisibility(vacio ? View.GONE : View.VISIBLE);
        panelVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
    }

    private String normalizarTexto(String texto) {
        return Normalizer.normalize(textoSeguro(texto), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    private String textoSeguro(String texto) {
        return texto != null ? texto : "";
    }

    private void abrirDetalleViaje(ViajeDetalle viaje) {
        detalleLauncher.launch(new Intent(requireContext(), DetalleViajeActivity.class)
                .putExtra(DetalleViajeActivity.EXTRA_CODIGO_VIAJE, viaje.codigoViaje));
    }

    @Override
    public void onDestroyView() {
        if (rvViajes != null) rvViajes.setAdapter(null);
        viajeAdapter = null;
        rvViajes = null;
        btnSincronizar = null;
        tvTotalViajes = tvViajesPendientes = null;
        etBuscar = null;
        panelVacio = progresoViajes = null;
        listaCompleta.clear();
        datosCargados = false;
        sincronizando = false;
        super.onDestroyView();
    }
}