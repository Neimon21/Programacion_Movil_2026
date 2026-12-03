package com.example.grupo_05_tarea_16_ejercicio_01.dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import com.example.grupo_05_tarea_16_ejercicio_01.R;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class TuristaDialog {

    private final Context context;
    private AlertDialog dialog;
    private TextInputEditText etNombre;
    private TextInputEditText etApellidos;
    private TextInputEditText etDireccion;
    private TextInputEditText etTelefono;
    private View panelGuardando;
    private boolean guardando = false;

    public interface TuristaListener {

        void onGuardar(int codigo, String nombre, String apellidos, String direccion, String telefono);
    }

    public TuristaDialog(Context context) {
        this.context = context;
    }

    public void mostrar(@Nullable Turista turista, TuristaListener listener) {

        View vista = LayoutInflater.from(context).inflate(R.layout.dialog_turista, null);

        etNombre = vista.findViewById(R.id.etNombreTurista);
        etApellidos = vista.findViewById(R.id.etApellidosTurista);
        etDireccion = vista.findViewById(R.id.etDireccionTurista);
        etTelefono = vista.findViewById(R.id.etTelefonoTurista);
        panelGuardando = vista.findViewById(R.id.panelGuardandoTurista);
        boolean editando = turista != null;
        int codigo = editando ? turista.codigoTuristas : 0;

        if (editando) {
            etNombre.setText(turista.nombreTurista);
            etApellidos.setText(turista.apellidosTurista);
            etDireccion.setText(turista.direccionTurista);
            etTelefono.setText(turista.telefonoTurista);
        }

        guardando = false;

        dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(editando ? R.string.editar_turista : R.string.registrar_turista)
                .setView(vista)
                .setPositiveButton(R.string.accion_guardar, null)
                .setNegativeButton(R.string.accion_cancelar, null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                if (guardando) {
                    return;
                }
                String nombre = obtenerTexto(etNombre);
                String apellidos = obtenerTexto(etApellidos);
                String direccion = obtenerTexto(etDireccion);
                String telefono = obtenerTexto(etTelefono);
                String error = ValidationUtil.validarTurista(nombre, apellidos, direccion, telefono);

                if (error != null) {
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                    return;
                }

                establecerGuardando(true);

                listener.onGuardar(codigo, nombre, apellidos, direccion, telefono);
            });
        });
        dialog.show();
    }

    private String obtenerTexto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }

    public void establecerGuardando(boolean valor) {

        guardando = valor;

        if (dialog == null || !dialog.isShowing()) {
            return;
        }

        panelGuardando.setVisibility(valor ? View.VISIBLE : View.GONE);
        etNombre.setEnabled(!valor);
        etApellidos.setEnabled(!valor);
        etDireccion.setEnabled(!valor);
        etTelefono.setEnabled(!valor);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!valor);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!valor);
        dialog.setCancelable(!valor);
        dialog.setCanceledOnTouchOutside(!valor);
    }

    public void mostrarError(String mensaje) {

        establecerGuardando(false);
        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show();
    }

    public boolean estaVisible() {
        return dialog != null && dialog.isShowing();
    }

    public void cerrar() {

        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }
}
