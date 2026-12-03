package com.example.grupo_05_tarea_16_ejercicio_01.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.db.AppDataBase;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Usuario;
import com.example.grupo_05_tarea_16_ejercicio_01.network.ApiService;
import com.example.grupo_05_tarea_16_ejercicio_01.network.RetrofitClient;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.LoginRequest;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.LoginResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.util.HashUtil;
import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.UUID;

import retrofit2.Response;

/**
 * Pantalla de inicio de sesión (Requerimiento 1 - Smart-Travel Sync).
 * Intenta autenticar contra POST /api/login del WebService remoto y guarda el token en SharedPreferences.
 * Si el servidor no está disponible (enfoque Offline-First), autentica contra la tabla local Usuarios (Room).
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText tieUsername;
    private TextInputEditText tiePassword;
    private Button btnIngresar;
    private ProgressBar pbLogin;
    private TextView tvServidorActual;

    private AppDataBase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.estaLogueado()) {
            irAMain();
            return;
        }

        setContentView(R.layout.activity_login);
        db = AppDataBase.getDataBase(this);

        tieUsername = findViewById(R.id.tie_username);
        tiePassword = findViewById(R.id.tie_password);
        btnIngresar = findViewById(R.id.btn_ingresar);
        pbLogin = findViewById(R.id.pb_login);
        tvServidorActual = findViewById(R.id.tv_servidor_actual);

        actualizarTextoServidor();

        btnIngresar.setOnClickListener(v -> iniciarSesion());
        findViewById(R.id.btn_config_servidor).setOnClickListener(v -> mostrarDialogoServidor());
    }

    private void iniciarSesion() {
        String username = tieUsername.getText() != null ? tieUsername.getText().toString().trim() : "";
        String password = tiePassword.getText() != null ? tiePassword.getText().toString().trim() : "";

        if (username.isEmpty()) {
            tieUsername.setError("Ingrese su usuario");
            tieUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            tiePassword.setError("Ingrese su contraseña");
            tiePassword.requestFocus();
            return;
        }

        mostrarCargando(true);

        AppDataBase.dbExecutor.execute(() -> {
            // 1. Intentar autenticación con el WebService remoto (POST /api/login)
            try {
                ApiService api = RetrofitClient.getApiService(LoginActivity.this);
                Response<LoginResponse> response = api.login(new LoginRequest(username, password)).execute();

                if (response.isSuccessful() && response.body() != null
                        && response.body().token != null && !response.body().token.isEmpty()) {
                    LoginResponse body = response.body();
                    Usuario usuarioRemoto = body.usuario;
                    if (usuarioRemoto == null) {
                        usuarioRemoto = new Usuario();
                        usuarioRemoto.idUsuario = 1;
                        usuarioRemoto.username = username;
                        usuarioRemoto.rol = "AGENTE";
                    }
                    usuarioRemoto.passwordHash = HashUtil.sha256(password);
                    db.usuarioDAO().insert(usuarioRemoto);

                    Usuario finalUsuario = usuarioRemoto;
                    session.guardarSesion(
                            body.token,
                            finalUsuario.idUsuario,
                            finalUsuario.username,
                            finalUsuario.rol != null ? finalUsuario.rol : "AGENTE",
                            finalUsuario.codigoSucursal,
                            false
                    );

                    runOnUiThread(() -> {
                        mostrarCargando(false);
                        Toast.makeText(LoginActivity.this, "Bienvenido " + finalUsuario.username, Toast.LENGTH_SHORT).show();
                        irAMain();
                    });
                    return;
                }

                // El servidor respondió rechazando credenciales (401/403)
                if (response.code() == 401 || response.code() == 403) {
                    runOnUiThread(() -> {
                        mostrarCargando(false);
                        Toast.makeText(LoginActivity.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
            } catch (IOException | IllegalArgumentException ignored) {
                // Sin conexión o servidor remoto no disponible -> continuar a validación Offline-First
            }

            // 2. Respaldo Offline-First: validar contra tabla local Usuarios en Room
            String hash = HashUtil.sha256(password);
            Usuario usuarioLocal = db.usuarioDAO().login(username, hash);

            runOnUiThread(() -> {
                mostrarCargando(false);
                if (usuarioLocal == null) {
                    Toast.makeText(LoginActivity.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                } else {
                    String tokenOffline = "offline-" + UUID.randomUUID().toString();
                    session.guardarSesion(
                            tokenOffline,
                            usuarioLocal.idUsuario,
                            usuarioLocal.username,
                            usuarioLocal.rol != null ? usuarioLocal.rol : "AGENTE",
                            usuarioLocal.codigoSucursal,
                            true
                    );
                    Toast.makeText(LoginActivity.this,
                            "Sesión iniciada en modo Offline (" + usuarioLocal.username + ")",
                            Toast.LENGTH_SHORT).show();
                    irAMain();
                }
            });
        });
    }

    private void mostrarDialogoServidor() {
        EditText etUrl = new EditText(this);
        etUrl.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        etUrl.setText(session.getBaseUrl());
        etUrl.setHint("http://10.0.2.2:8080/");
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        etUrl.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle("URL del WebService")
                .setMessage("Configure la dirección base de la API REST:")
                .setView(etUrl)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevaUrl = etUrl.getText().toString().trim();
                    if (!nuevaUrl.startsWith("http://") && !nuevaUrl.startsWith("https://")) {
                        Toast.makeText(this, "La URL debe iniciar con http:// o https://", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    session.setBaseUrl(nuevaUrl);
                    RetrofitClient.reset();
                    actualizarTextoServidor();
                    Toast.makeText(this, "Servidor actualizado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarTextoServidor() {
        tvServidorActual.setText("WebService: " + session.getBaseUrl());
    }

    private void mostrarCargando(boolean cargando) {
        pbLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnIngresar.setEnabled(!cargando);
    }

    private void irAMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
