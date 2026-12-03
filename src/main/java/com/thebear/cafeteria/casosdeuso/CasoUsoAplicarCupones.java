package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.metodofabricaestatico.Cupon;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * <b>CU-08 · Aplicar cupones de descuento en caja</b> (Static Factory Method).
 *
 * <p>La caja crea los cupones con métodos estáticos con nombre, los aplica al precio de
 * un latte y traduce los códigos impresos en los volantes. Los intentos de crear cupones
 * inválidos se rechazan en el propio método fábrica, antes de que exista el objeto.</p>
 */
public class CasoUsoAplicarCupones implements CasoDeUso {

    /** Precio del latte sobre el que se aplican los cupones. */
    public static final BigDecimal PRECIO_LATTE = Moneda.de("60.00");

    /**
     * Crea el caso de uso.
     */
    public CasoUsoAplicarCupones() {
        // Sin estado inicial.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-08 Aplicar cupones de descuento en caja";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Static Factory Method";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        bitacora.add("Precio del latte: " + Moneda.formatear(PRECIO_LATTE));

        // 1. Cada método fábrica dice QUÉ se crea: no hay que adivinar parámetros.
        Map<String, Cupon> cupones = new LinkedHashMap<>();
        cupones.put("Cupon.porcentaje(10)", Cupon.porcentaje(10));
        cupones.put("Cupon.montoFijo(\"20.00\")", Cupon.montoFijo("20.00"));
        cupones.put("Cupon.cortesia()", Cupon.cortesia());
        cupones.put("Cupon.desdeCodigo(\"bear15\")", Cupon.desdeCodigo("bear15"));
        cupones.put("Cupon.desdeCodigo(\"\")", Cupon.desdeCodigo(""));
        cupones.forEach((llamada, cupon) -> bitacora.add(String.format("%-28s → %-22s → %s",
                llamada, cupon, Moneda.formatear(cupon.aplicarA(PRECIO_LATTE)))));

        // 2. Instancias compartidas: cortesia() no crea un objeto nuevo cada vez.
        bitacora.add("¿cortesia() devuelve siempre la misma instancia? "
                + (Cupon.cortesia() == Cupon.cortesia() ? "Sí" : "No"));

        // 3. Validación centralizada: los estados inválidos nunca llegan a existir.
        Map<String, Supplier<Cupon>> intentosInvalidos = new LinkedHashMap<>();
        intentosInvalidos.put("Cupon.porcentaje(80)", () -> Cupon.porcentaje(80));
        intentosInvalidos.put("Cupon.montoFijo(\"150.00\")", () -> Cupon.montoFijo("150.00"));
        intentosInvalidos.put("Cupon.desdeCodigo(\"GRATIS100\")", () -> Cupon.desdeCodigo("GRATIS100"));
        intentosInvalidos.forEach((llamada, creacion) -> {
            try {
                creacion.get();
                bitacora.add(llamada + " → se creó (no debería)");
            } catch (IllegalArgumentException error) {
                bitacora.add("Rechazado " + llamada + ": " + error.getMessage());
            }
        });
        return bitacora;
    }
}
