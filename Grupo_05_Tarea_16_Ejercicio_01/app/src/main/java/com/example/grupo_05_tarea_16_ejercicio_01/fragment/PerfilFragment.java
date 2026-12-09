package com.example.grupo_05_tarea_16_ejercicio_01.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.activity.LoginActivity;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Sucursal;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.grupo_05_tarea_16_ejercicio_01.util.DispositivoUtil;

/**
 * Muestra la información de la sesión actual (SharedPreferences) y permite cerrar sesión.
 */
public class PerfilFragment extends Fragment {

    private TextView tvUsername;
    private TextView tvRol;
    private TextView tvSucursal;
    private TextView tvModoConexion;
    private TextView tvServidor;

    private SessionManager session;
    private AppDataBase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        session = new SessionManager(requireContext());
        db = AppDataBase.getDataBase(requireContext());

        tvUsername = view.findViewById(R.id.tv_username);
        tvRol = view.findViewById(R.id.tv_rol);
        tvSucursal = view.findViewById(R.id.tv_sucursal);
        tvModoConexion = view.findViewById(R.id.tv_modo_conexion);
        tvServidor = view.findViewById(R.id.tv_servidor);

        view.findViewById(R.id.btn_cerrar_sesion).setOnClickListener(v -> cerrarSesion());

        mostrarDatosSesion();
        mostrarIdentificador(view);

        return view;
    }

    private void mostrarDatosSesion() {
        tvUsername.setText("Usuario: " + session.getUsername());
        tvRol.setText("Rol: " + session.getRol());
        tvModoConexion.setText("Modo: " + (session.esModoOffline() ? "Offline (Room local)" : "Online (WebService)"));
        tvServidor.setText("Servidor: " + session.getBaseUrl());

        Integer codigoSucursal = session.getCodigoSucursal();
        if (codigoSucursal == null || codigoSucursal <= 0) {
            tvSucursal.setText("Sucursal: No asignada");
        } else {
            tvSucursal.setText("Sucursal: #" + codigoSucursal);
            FragmentActivity activity = getActivity();
            AppDataBase.dbExecutor.execute(() -> {
                Sucursal sucursal = db.sucursalDAO().getById(codigoSucursal);
                if (sucursal != null && activity != null && isAdded()) {
                    activity.runOnUiThread(() ->
                            tvSucursal.setText("Sucursal: " + sucursal.direccionSucursal));
                }
            });
        }
    }

    private void mostrarIdentificador(View view) {

        Context contexto = requireContext().getApplicationContext();
        TextView tvDispositivo = view.findViewById(R.id.tv_valor_dispositivo);
        Handler handler = new Handler(Looper.getMainLooper());

        AppDataBase.dbExecutor.execute(() -> {
            String resultado;

            try {
                resultado = DispositivoUtil.obtenerId(contexto);

            } catch (Exception e) {

                resultado = "Error: " + e.getMessage();
            }
            final String texto = resultado;

            handler.post(() -> {

                if (isAdded() && getView() == view) {

                    tvDispositivo.setText(texto);
                }
            });
        });
    }


    private void cerrarSesion() {
        session.cerrarSesion();
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
