package com.example.grupo_05_tarea_16_ejercicio_01.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.fragment.MapaFragment;
import com.example.grupo_05_tarea_16_ejercicio_01.fragment.MultimediaFragment;
import com.example.grupo_05_tarea_16_ejercicio_01.fragment.PerfilFragment;
import com.example.grupo_05_tarea_16_ejercicio_01.fragment.ViajesFragment;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Contenedor principal con navegación inferior para los 4 módulos de Smart-Travel Sync.
 */
public class MainActivity extends AppCompatActivity {

    // Referencia compartida entre fragments (ej. abrir Bitácora Multimedia de un viaje)
    public int codigoViajeSeleccionado = -1;

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (!session.estaLogueado()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.nav_viajes) {
                fragment = new ViajesFragment();
            } else if (id == R.id.nav_mapa) {
                fragment = new MapaFragment();
            } else if (id == R.id.nav_multimedia) {
                fragment = new MultimediaFragment();
            } else {
                fragment = new PerfilFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_viajes);
        }
    }

    public void irA(int idMenu) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(idMenu);
        }
    }
}
