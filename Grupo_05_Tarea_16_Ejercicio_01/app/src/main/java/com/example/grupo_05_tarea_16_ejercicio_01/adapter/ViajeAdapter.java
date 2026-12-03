package com.example.grupo_05_tarea_16_ejercicio_01.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ViajeDetalle;
import com.example.grupo_05_tarea_16_ejercicio_01.util.FormatoUtil;
import java.util.Objects;

public class ViajeAdapter extends ListAdapter<ViajeDetalle, ViajeAdapter.ViajeViewHolder> {

    private final ViajeListener listener;

    public interface ViajeListener {
        void onVerDetalle(ViajeDetalle viaje);
    }

    private static final DiffUtil.ItemCallback<ViajeDetalle> DIFF_CALLBACK = new DiffUtil.ItemCallback<ViajeDetalle>() {
        @Override
        public boolean areItemsTheSame(@NonNull ViajeDetalle a, @NonNull ViajeDetalle b) {
            return a.codigoViaje == b.codigoViaje;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ViajeDetalle a, @NonNull ViajeDetalle b) {
            return a.codigoTurista == b.codigoTurista
                    && a.estadoSync == b.estadoSync
                    && Objects.equals(a.nombreTurista, b.nombreTurista)
                    && Objects.equals(a.apellidosTurista, b.apellidosTurista)
                    && Objects.equals(a.nombreHotel, b.nombreHotel)
                    && Objects.equals(a.ciudadHotel, b.ciudadHotel)
                    && Objects.equals(a.fechaEntrada, b.fechaEntrada)
                    && Objects.equals(a.fechaSalida, b.fechaSalida)
                    && Objects.equals(a.ultimaActualizacion, b.ultimaActualizacion);
        }
    };

    public ViajeAdapter(ViajeListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViajeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViajeViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_viaje, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViajeViewHolder holder, int position) {
        ViajeDetalle v = getItem(position);
        Context ctx = holder.itemView.getContext();

        holder.tvCodigo.setText(ctx.getString(R.string.codigo_viaje, v.codigoViaje));
        holder.tvCiudad.setText(FormatoUtil.textoDisponible(v.ciudadHotel));
        holder.tvTurista.setText(FormatoUtil.nombreCompleto(v.nombreTurista, v.apellidosTurista));
        holder.tvHotel.setText(FormatoUtil.textoDisponible(v.nombreHotel));
        holder.tvFechas.setText(ctx.getString(R.string.periodo_estancia,
                FormatoUtil.formatearFecha(v.fechaEntrada), FormatoUtil.formatearFecha(v.fechaSalida)));

        boolean sync = v.estadoSync == 1;
        int color = ContextCompat.getColor(ctx, sync ? R.color.verde_sync : R.color.naranja_pendiente);
        holder.ivEstado.setImageResource(sync ? R.drawable.ic_sync_ok : R.drawable.ic_sync_pendiente);
        holder.ivEstado.setColorFilter(color);
        holder.tvEstado.setText(sync ? R.string.estado_sincronizado : R.string.pendiente_sincronizacion);
        holder.tvEstado.setTextColor(color);

        View.OnClickListener abrirDetalle = view -> listener.onVerDetalle(v);
        holder.btnDetalle.setOnClickListener(abrirDetalle);
        holder.itemView.setOnClickListener(abrirDetalle);
    }

    static class ViajeViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCodigo, tvCiudad, tvTurista, tvHotel, tvFechas, tvEstado;
        final ImageView ivEstado;
        final View btnDetalle;

        ViajeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCodigo = itemView.findViewById(R.id.tvCodigoViaje);
            tvCiudad = itemView.findViewById(R.id.tvCiudadViaje);
            tvTurista = itemView.findViewById(R.id.tvTuristaViaje);
            tvHotel = itemView.findViewById(R.id.tvHotelViaje);
            tvFechas = itemView.findViewById(R.id.tvFechasViaje);
            tvEstado = itemView.findViewById(R.id.tvEstadoSyncViaje);
            ivEstado = itemView.findViewById(R.id.ivEstadoSyncViaje);
            btnDetalle = itemView.findViewById(R.id.btnVerDetalleViaje);
        }
    }
}