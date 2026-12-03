package com.thebear.cafeteria.metodofabricaestatico;

/**
 * Tipos de cupón que maneja la Cafetería The Bear.
 */
public enum TipoCupon {

    /** Descuento en porcentaje sobre el precio (por ejemplo, 10 %). */
    PORCENTAJE,

    /** Descuento de un monto fijo en pesos (por ejemplo, $20). */
    MONTO_FIJO,

    /** Producto de cortesía: el precio queda en cero. */
    CORTESIA,

    /** Sin descuento (objeto nulo, evita comprobar {@code null}). */
    NINGUNO
}
