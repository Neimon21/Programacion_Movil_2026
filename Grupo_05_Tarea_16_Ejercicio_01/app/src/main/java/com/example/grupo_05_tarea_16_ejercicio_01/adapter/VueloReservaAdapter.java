package com.example.grupo_05_tarea_16_ejercicio_01.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.ReservaVuelo;
import java.util.Objects;

public class VueloReservaAdapter extends ListAdapter<ReservaVuelo, VueloReservaAdapter.ReservaViewHolder> {

    private final ReservaListener listener;

    public interface ReservaListener {
        void onQuitarReserva(ReservaVuelo reserva);
    }

    private static final DiffUtil.ItemCallback<ReservaVuelo> DIFF_CALLBACK = new DiffUtil.ItemCallback<ReservaVuelo>() {
        @Override
        public boolean areItemsTheSame(@NonNull ReservaVuelo a, @NonNull ReservaVuelo b) {
            return a.numeroVuelo == b.numeroVuelo;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ReservaVuelo a, @NonNull ReservaVuelo b) {
            return Objects.equals(a.clase, b.clase)
                    && Objects.equals(a.origen, b.origen)
                    && Objects.equals(a.destino, b.destino)
                    && Objects.equals(a.fecha, b.fecha)
                    && Objects.equals(a.hora, b.hora);
        }
    };

    public VueloReservaAdapter(ReservaListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReservaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reserva_vuelo, parent, false);
        return new ReservaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservaViewHolder holder, int position) {
        ReservaVuelo r = getItem(position);
        holder.tvNumero.setText("Vuelo #" + r.numeroVuelo);
        holder.tvTrayecto.setText(r.origen + " → " + r.destino);
        holder.tvFecha.setText(r.fecha + " · " + r.hora);
        holder.tvClase.setText("Clase " + r.clase);
        holder.btnQuitar.setOnClickListener(v -> listener.onQuitarReserva(r));
    }

    static class ReservaViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumero, tvTrayecto, tvFecha, tvClase;
        final ImageButton btnQuitar;

        ReservaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumero = itemView.findViewById(R.id.tvNumeroReservaVuelo);
            tvTrayecto = itemView.findViewById(R.id.tvTrayectoReservaVuelo);
            tvFecha = itemView.findViewById(R.id.tvFechaReservaVuelo);
            tvClase = itemView.findViewById(R.id.tvClaseReservaVuelo);
            btnQuitar = itemView.findViewById(R.id.btnQuitarReservaVuelo);
        }
    }
}