/**
 * Patrón <b>Static Factory Method</b> (método fábrica estático): los cupones de descuento se crean con
 * métodos estáticos con nombre ({@code Cupon.porcentaje(10)}, {@code Cupon.cortesia()}), nunca con
 * {@code new}; así toda validación del dominio queda en un solo lugar.
 */
package com.thebear.cafeteria.metodofabricaestatico;
