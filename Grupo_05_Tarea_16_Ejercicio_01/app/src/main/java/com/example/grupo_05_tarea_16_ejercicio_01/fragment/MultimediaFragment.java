package com.example.grupo_05_tarea_16_ejercicio_01.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.grupo_05_tarea_16_ejercicio_01.R;

/**
 * Placeholder base para el módulo de Bitácora Multimedia del Viaje (Fotos, Audio y Video).
 * Listo para conectar con ViajeContratadoDAO (ruta_foto, ruta_audio, ruta_video) y POST /api/multimedia/upload.
 */
public class MultimediaFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_modulo_base, container, false);
        ((ImageView) view.findViewById(R.id.iv_icono_modulo)).setImageResource(R.drawable.ic_camara);
        ((TextView) view.findViewById(R.id.tv_titulo_modulo)).setText("Bitácora Multimedia");
        ((TextView) view.findViewById(R.id.tv_descripcion_modulo))
                .setText("Módulo base listo para implementar captura de fotos, notas de voz y videos cortos asociados a cada viaje.");
        return view;
    }
}
