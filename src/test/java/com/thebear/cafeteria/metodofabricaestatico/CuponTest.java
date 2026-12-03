package com.thebear.cafeteria.metodofabricaestatico;

import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;

/**
 * Pruebas complementarias del objeto {@link Cupon}: igualdad, texto y aplicación del descuento.
 */
public class CuponTest {

    /**
     * Crea una instancia de {@code CuponTest}.
     */
    public CuponTest() {
        // Sin estado inicial que configurar.
    }

    /** Dos cupones con el mismo tipo y valor son iguales y tienen el mismo hash. */
    @Test
    public void laIgualdadDependeDelTipoYElValor() {
        assertEquals(Cupon.montoFijo("20"), Cupon.montoFijo("20.00"));
        assertEquals(Cupon.montoFijo("20").hashCode(), Cupon.montoFijo("20.00").hashCode());
        assertNotEquals(Cupon.porcentaje(20), Cupon.montoFijo("20"));
    }

    /** El texto del cupón muestra su código y su tipo. */
    @Test
    public void elTextoMuestraCodigoYTipo() {
        assertEquals("BEAR10 (PORCENTAJE)", Cupon.porcentaje(10).toString());
        assertEquals("MENOS12.5 (MONTO_FIJO)", Cupon.montoFijo("12.50").toString());
    }

    /** El porcentaje se redondea a centavos con redondeo comercial. */
    @Test
    public void elPorcentajeSeRedondeaACentavos() {
        assertEquals(Moneda.de("41.47"), Cupon.porcentaje(15).aplicarA(Moneda.de("48.79")));
    }

    /** Aplicar un cupón a un precio nulo es un error. */
    @Test
    public void rechazaPrecioNulo() {
        assertThrows(NullPointerException.class, () -> Cupon.cortesia().aplicarA(null));
    }
}
