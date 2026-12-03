package com.example.grupo_05_tarea_16_ejercicio_01;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.grupo_05_tarea_16_ejercicio_01.util.HashUtil;
import com.example.grupo_05_tarea_16_ejercicio_01.util.ValidationUtil;

public class ExampleUnitTest {

    @Test
    public void sha256_generaHashConsistente() {
        String h1 = HashUtil.sha256("1234");
        String h2 = HashUtil.sha256("1234");
        assertEquals(64, h1.length());
        assertEquals(h1, h2);
        assertNotEquals(h1, HashUtil.sha256("otro"));
    }

    @Test
    public void validacionFechasEstancia_correcta() {
        assertTrue(ValidationUtil.esFechaSalidaValida("2026-12-10", "2026-12-15"));
        assertFalse(ValidationUtil.esFechaSalidaValida("2026-12-15", "2026-12-15"));
        assertFalse(ValidationUtil.esFechaSalidaValida("2026-12-15", "2026-12-10"));
    }

    @Test
    public void validacionPlazasVuelo_correcta() {
        assertTrue(ValidationUtil.hayPlazasDisponibles(120, 90, 50, 40, "Turista"));
        assertFalse(ValidationUtil.hayPlazasDisponibles(120, 90, 95, 90, "Turista"));
        assertTrue(ValidationUtil.hayPlazasDisponibles(120, 90, 95, 90, "Ejecutiva"));
        assertFalse(ValidationUtil.hayPlazasDisponibles(120, 90, 120, 80, "Ejecutiva"));
    }
}
