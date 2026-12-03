package com.example.grupo_05_tarea_16_ejercicio_01.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.DetalleReservaVuelo;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeDetalle;
import com.example.grupo_05_tarea_16_ejercicio_01.repository.ViajeRepository;
import com.example.grupo_05_tarea_16_ejercicio_01.util.FormatoUtil;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.List;

public class DetalleViajeActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO_VIAJE = "codigo_viaje";
    public static final String EXTRA_ABRIR_MULTIMEDIA = "abrir_multimedia";

    private int codigoViaje;
    private ViajeRepository viajeRepository;
    private ViajeDetalle viajeActual;

    private TextView tvCodigo, tvCiudad, tvEstadoSync, tvTurista, tvSucursal,
            tvHotel, tvPension, tvFechas, tvNoches, tvUltimaActualizacion, tvSinVuelos;
    private ImageView ivEstadoSync;
    private LinearLayout contenedorVuelos;
    private View btnAbrirMultimedia, scrollDetalle, progresoDetalle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_viaje);

        codigoViaje = getIntent().getIntExtra(EXTRA_CODIGO_VIAJE, -1);
        if (codigoViaje <= 0) {
            mostrarMensaje(R.string.viaje_no_encontrado);
            finish();
            return;
        }

        viajeRepository = new ViajeRepository(this);
        inicializarVistas();
        observarDetalle();
    }

    private void inicializarVistas() {
        tvCodigo = findViewById(R.id.tvDetalleCodigo);
        tvCiudad = findViewById(R.id.tvDetalleCiudad);
        tvEstadoSync = findViewById(R.id.tvDetalleEstadoSync);
        ivEstadoSync = findViewById(R.id.ivDetalleEstadoSync);
        tvTurista = findViewById(R.id.tvDetalleTurista);
        tvSucursal = findViewById(R.id.tvDetalleSucursal);
        tvHotel = findViewById(R.id.tvDetalleHotel);
        tvPension = findViewById(R.id.tvDetallePension);
        tvFechas = findViewById(R.id.tvDetalleFechas);
        tvNoches = findViewById(R.id.tvDetalleNoches);
        tvUltimaActualizacion = findViewById(R.id.tvDetalleUltimaActualizacion);
        contenedorVuelos = findViewById(R.id.contenedorDetalleVuelos);
        tvSinVuelos = findViewById(R.id.tvDetalleSinVuelos);
        btnAbrirMultimedia = findViewById(R.id.btnAbrirMultimedia);
        scrollDetalle = findViewById(R.id.scrollDetalleViaje);
        progresoDetalle = findViewById(R.id.progresoDetalleViaje);

        ((MaterialToolbar) findViewById(R.id.toolbarDetalleViaje)).setNavigationOnClickListener(v -> finish());
        btnAbrirMultimedia.setOnClickListener(v -> abrirMultimedia());
    }

    //Observación y renderizado del detalle

    private void observarDetalle() {
        viajeRepository.observarDetalleViaje(codigoViaje).observe(this, viaje -> {
            progresoDetalle.setVisibility(View.GONE);
            if (viaje == null) {
                viajeActual = null;
                btnAbrirMultimedia.setEnabled(false);
                mostrarMensaje(R.string.viaje_no_encontrado);
                finish();
                return;
            }
            viajeActual = viaje;
            mostrarDetalleViaje(viaje);
            scrollDetalle.setVisibility(View.VISIBLE);
            btnAbrirMultimedia.setEnabled(true);
        });

        viajeRepository.observarReservasViaje(codigoViaje).observe(this, this::mostrarVuelos);
    }

    private void mostrarDetalleViaje(ViajeDetalle viaje) {
        tvCodigo.setText(getString(R.string.codigo_viaje, viaje.codigoViaje));
        tvCiudad.setText(FormatoUtil.textoDisponible(viaje.ciudadHotel));
        tvTurista.setText(FormatoUtil.nombreCompleto(viaje.nombreTurista, viaje.apellidosTurista));
        tvSucursal.setText(FormatoUtil.textoDisponible(viaje.direccionSucursal));
        tvHotel.setText(FormatoUtil.textoDisponible(viaje.nombreHotel));
        tvPension.setText(FormatoUtil.textoDisponible(viaje.pension));
        tvFechas.setText(getString(R.string.periodo_estancia,
                FormatoUtil.formatearFecha(viaje.fechaEntrada), FormatoUtil.formatearFecha(viaje.fechaSalida)));

        int noches = FormatoUtil.calcularNoches(viaje.fechaEntrada, viaje.fechaSalida);
        tvNoches.setText(getResources().getQuantityString(R.plurals.cantidad_noches, noches, noches));
        tvNoches.setVisibility(noches > 0 ? View.VISIBLE : View.GONE);
        tvUltimaActualizacion.setText(getString(R.string.ultima_actualizacion_viaje,
                FormatoUtil.textoDisponible(viaje.ultimaActualizacion)));

        boolean sync = viaje.estadoSync == 1;
        int color = ContextCompat.getColor(this, sync ? R.color.verde_sync : R.color.naranja_pendiente);
        ivEstadoSync.setImageResource(sync ? R.drawable.ic_sync_ok : R.drawable.ic_sync_pendiente);
        ivEstadoSync.setColorFilter(color);
        tvEstadoSync.setText(sync ? R.string.estado_sincronizado : R.string.pendiente_sincronizacion);
        tvEstadoSync.setTextColor(color);
    }

    private void mostrarVuelos(List<DetalleReservaVuelo> reservas) {
        contenedorVuelos.removeAllViews();
        boolean vacio = reservas == null || reservas.isEmpty();
        tvSinVuelos.setVisibility(vacio ? View.VISIBLE : View.GONE);
        contenedorVuelos.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if (vacio) return;

        LayoutInflater inflater = LayoutInflater.from(this);
        for (DetalleReservaVuelo r : reservas) {
            View vista = inflater.inflate(R.layout.item_reserva_vuelo, contenedorVuelos, false);
            vista.findViewById(R.id.btnQuitarReservaVuelo).setVisibility(View.GONE);
            ((TextView) vista.findViewById(R.id.tvNumeroReservaVuelo))
                    .setText(getString(R.string.detalle_numero_vuelo, r.numeroVuelo));
            ((TextView) vista.findViewById(R.id.tvTrayectoReservaVuelo))
                    .setText(getString(R.string.detalle_trayecto_vuelo, r.origenVuelo, r.destinoVuelo));
            ((TextView) vista.findViewById(R.id.tvFechaReservaVuelo))
                    .setText(FormatoUtil.formatearFecha(r.fechaVuelo) + " · " + FormatoUtil.formatearHora(r.horaVuelo));
            ((TextView) vista.findViewById(R.id.tvClaseReservaVuelo))
                    .setText(getString(R.string.detalle_clase_vuelo, r.clase));
            contenedorVuelos.addView(vista);
        }
    }

    // --- Navegación y utilidades ---

    private void abrirMultimedia() {
        if (viajeActual == null) return;
        setResult(RESULT_OK, new Intent()
                .putExtra(EXTRA_CODIGO_VIAJE, viajeActual.codigoViaje)
                .putExtra(EXTRA_ABRIR_MULTIMEDIA, true));
        finish();
    }

    private void mostrarMensaje(@StringRes int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}