package com.example.grupo_05_tarea_16_ejercicio_01.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import java.util.Objects;

public class TuristaAdapter extends ListAdapter<Turista, TuristaAdapter.TuristaViewHolder> {

    private final TuristaListener listener;

    public interface TuristaListener {
        void onEditarTurista(Turista turista);
    }

    private static final DiffUtil.ItemCallback<Turista> DIFF_CALLBACK = new DiffUtil.ItemCallback<Turista>() {

        @Override
        public boolean areItemsTheSame(@NonNull Turista anterior, @NonNull Turista nuevo) {
            return anterior.codigoTuristas == nuevo.codigoTuristas;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Turista anterior, @NonNull Turista nuevo) {

            return Objects.equals(anterior.nombreTurista, nuevo.nombreTurista)
                    && Objects.equals(anterior.apellidosTurista, nuevo.apellidosTurista)
                    && Objects.equals(anterior.direccionTurista, nuevo.direccionTurista)
                    && Objects.equals(anterior.telefonoTurista, nuevo.telefonoTurista)
                    && anterior.estadoSync == nuevo.estadoSync
                    && Objects.equals(anterior.ultimaActualizacion, nuevo.ultimaActualizacion);
                }
            };

    public TuristaAdapter(TuristaListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TuristaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_turista, parent, false);
        return new TuristaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TuristaViewHolder holder, int position) {

        Turista turista = getItem(position);
        Context context = holder.itemView.getContext();

        holder.tvNombre.setText(turista.toString().trim());
        holder.tvTelefono.setText(textoDisponible(turista.telefonoTurista) ? turista.telefonoTurista
                : context.getString(R.string.turista_sin_telefono));
        holder.tvDireccion.setText(textoDisponible(turista.direccionTurista) ? turista.direccionTurista
                : context.getString(R.string.turista_sin_direccion));
        boolean sincronizado = turista.estadoSync == 1;

        holder.ivEstadoSync.setImageResource(sincronizado ? R.drawable.ic_sync_ok : R.drawable.ic_sync_pendiente);
        holder.tvEstadoSync.setText(sincronizado ? R.string.estado_sincronizado : R.string.estado_pendiente);
        int color = ContextCompat.getColor(context, sincronizado ? R.color.verde_sync : R.color.naranja_pendiente);
        holder.ivEstadoSync.setColorFilter(color);
        holder.tvEstadoSync.setTextColor(color);
        holder.btnEditar.setOnClickListener(v -> listener.onEditarTurista(turista));
        holder.itemView.setOnClickListener(v -> listener.onEditarTurista(turista));
    }

    private boolean textoDisponible(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    static class TuristaViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvNombre;
        private final TextView tvTelefono;
        private final TextView tvDireccion;
        private final TextView tvEstadoSync;
        private final ImageView ivEstadoSync;
        private final ImageButton btnEditar;
        public TuristaViewHolder(@NonNull View itemView) {

            super(itemView);

            tvNombre = itemView.findViewById(R.id.tvNombreCompletoTurista);
            tvTelefono = itemView.findViewById(R.id.tvTelefonoTurista);
            tvDireccion = itemView.findViewById(R.id.tvDireccionTurista);
            tvEstadoSync = itemView.findViewById(R.id.tvEstadoSyncTurista);
            ivEstadoSync = itemView.findViewById(R.id.ivEstadoSyncTurista);
            btnEditar = itemView.findViewById(R.id.btnEditarTurista);
        }
    }
}
