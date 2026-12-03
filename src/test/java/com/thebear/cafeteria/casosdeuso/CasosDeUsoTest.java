package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-08 (Static Factory Method): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Static Factory Method", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** Aplica cada cupón al latte de $60 y rechaza los tres intentos inválidos. */
    @Test
    public void aplicaLosCuponesYRechazaLosInvalidos() {
        String bitacora = String.join("\n", new CasoUsoAplicarCupones().ejecutar());
        assertTrue(bitacora.contains("BEAR10 (PORCENTAJE)"));
        assertTrue(bitacora.contains("$54.00 MXN"));
        assertTrue(bitacora.contains("$40.00 MXN"));
        assertTrue(bitacora.contains("$0.00 MXN"));
        assertTrue(bitacora.contains("$51.00 MXN"));
        assertTrue(bitacora.contains("misma instancia? Sí"));
        assertEquals(3, bitacora.split("Rechazado ", -1).length - 1);
        assertFalse(bitacora.contains("no debería"));
    }
}
