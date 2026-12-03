package com.thebear.cafeteria.metodofabricaestatico;

import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Static Factory Method (extendido).
 *
 * <ul>
 *   <li><b>CA1</b>: al menos dos métodos estáticos de creación con nombres descriptivos y tipo
 *       de retorno explícito.</li>
 *   <li><b>CA2</b>: validaciones y selección de configuración centralizadas; no se pueden
 *       crear estados inválidos del dominio.</li>
 *   <li><b>CA3</b>: cada método, sus valores resultantes y sus entradas inválidas.</li>
 *   <li><b>CA4</b>: el README explica la mejora frente a constructores directos y la
 *       diferencia con Simple Factory.</li>
 * </ul>
 */
public class CriteriosAceptacionMetodoFabricaEstaticoTest {

    /** Nombres descriptivos esperados de los métodos fábrica estáticos. */
    private static final Set<String> METODOS_FABRICA =
            Set.of("porcentaje", "montoFijo", "cortesia", "ninguno", "desdeCodigo");

    /** Precio del latte usado para comprobar los descuentos. */
    private static final BigDecimal PRECIO_LATTE = Moneda.de("60.00");

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionMetodoFabricaEstaticoTest() {
        // Sin estado inicial que configurar.
    }

    /**
     * Métodos públicos y estáticos de {@link Cupon} que devuelven un {@link Cupon}.
     *
     * @return métodos fábrica estáticos encontrados por reflexión
     */
    private static List<Method> metodosFabrica() {
        return Arrays.stream(Cupon.class.getDeclaredMethods())
                .filter(metodo -> Modifier.isPublic(metodo.getModifiers()))
                .filter(metodo -> Modifier.isStatic(metodo.getModifiers()))
                .filter(metodo -> metodo.getReturnType() == Cupon.class)
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: existen al menos dos métodos estáticos de creación (aquí, cinco). */
    @Test
    public void ca1_existenAlMenosDosMetodosFabricaEstaticos() {
        List<Method> metodos = metodosFabrica();
        assertTrue("Se esperan al menos 2 métodos fábrica", metodos.size() >= 2);
        assertEquals(5, metodos.size());
    }

    /** CA1: los nombres son descriptivos y su tipo de retorno explícito es {@code Cupon}. */
    @Test
    public void ca1_losNombresSonDescriptivosYElRetornoEsExplicito() {
        Set<String> nombres = metodosFabrica().stream().map(Method::getName).collect(Collectors.toSet());
        assertEquals(METODOS_FABRICA, nombres);
        for (Method metodo : metodosFabrica()) {
            assertEquals("Tipo de retorno de " + metodo.getName(), Cupon.class, metodo.getReturnType());
            assertFalse("Nombre genérico: " + metodo.getName(),
                    Set.of("crear", "nuevo", "instancia", "obtener").contains(metodo.getName()));
        }
    }

    /** CA1: el constructor es privado y la clase es final; los métodos fábrica son el único camino. */
    @Test
    public void ca1_noHayConstructoresPublicosNiSubclases() {
        for (Constructor<?> constructor : Cupon.class.getDeclaredConstructors()) {
            assertTrue("El constructor debe ser privado", Modifier.isPrivate(constructor.getModifiers()));
        }
        assertTrue("La clase debe ser final", Modifier.isFinal(Cupon.class.getModifiers()));
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: las reglas del dominio se validan dentro de los métodos fábrica. */
    @Test
    public void ca2_noSePuedenCrearCuponesInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Cupon.porcentaje(0));
        assertThrows(IllegalArgumentException.class, () -> Cupon.porcentaje(Cupon.PORCENTAJE_MAXIMO + 1));
        assertThrows(IllegalArgumentException.class, () -> Cupon.montoFijo("0"));
        assertThrows(IllegalArgumentException.class, () -> Cupon.montoFijo("100.01"));
    }

    /** CA2: {@code desdeCodigo} selecciona la configuración y reutiliza las mismas validaciones. */
    @Test
    public void ca2_desdeCodigoSeleccionaLaConfiguracion() {
        assertEquals(Cupon.porcentaje(15), Cupon.desdeCodigo("BEAR15"));
        assertEquals(Cupon.montoFijo("20"), Cupon.desdeCodigo("menos20"));
        assertSame(Cupon.cortesia(), Cupon.desdeCodigo(" cortesia "));
        assertSame(Cupon.ninguno(), Cupon.desdeCodigo(null));
        // La misma regla de porcentaje aplica al crear desde un código impreso.
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> Cupon.desdeCodigo("BEAR80"));
        assertTrue(error.getMessage().startsWith("El porcentaje debe estar entre 1 y 50"));
    }

    /** CA2: los cupones sin estado propio se reutilizan; los demás son objetos nuevos. */
    @Test
    public void ca2_seleccionaEntreInstanciaCompartidaYNueva() {
        assertSame(Cupon.cortesia(), Cupon.cortesia());
        assertSame(Cupon.ninguno(), Cupon.ninguno());
        assertNotSame(Cupon.porcentaje(10), Cupon.porcentaje(10));
    }

    // ---------------------------------------------------------------- CA3

    /** CA3: {@code porcentaje} produce código, tipo, valor y descuento correctos. */
    @Test
    public void ca3_porcentajeProduceValoresCorrectos() {
        Cupon cupon = Cupon.porcentaje(10);
        assertEquals("BEAR10", cupon.obtenerCodigo());
        assertEquals(TipoCupon.PORCENTAJE, cupon.obtenerTipo());
        assertEquals(0, BigDecimal.TEN.compareTo(cupon.obtenerValor()));
        assertEquals(Moneda.de("54.00"), cupon.aplicarA(PRECIO_LATTE));
        assertEquals(Moneda.de("30.00"), Cupon.porcentaje(Cupon.PORCENTAJE_MAXIMO).aplicarA(PRECIO_LATTE));
    }

    /** CA3: {@code porcentaje} rechaza valores fuera de rango con un mensaje en español. */
    @Test
    public void ca3_porcentajeRechazaEntradasInvalidas() {
        for (int invalido : new int[] {-5, 0, 51, 80}) {
            IllegalArgumentException error =
                    assertThrows(IllegalArgumentException.class, () -> Cupon.porcentaje(invalido));
            assertTrue(error.getMessage().contains("entre 1 y 50"));
        }
    }

    /** CA3: {@code montoFijo} produce código, tipo, valor y descuento correctos. */
    @Test
    public void ca3_montoFijoProduceValoresCorrectos() {
        Cupon cupon = Cupon.montoFijo("20.00");
        assertEquals("MENOS20", cupon.obtenerCodigo());
        assertEquals(TipoCupon.MONTO_FIJO, cupon.obtenerTipo());
        assertEquals(Moneda.de("20.00"), cupon.obtenerValor());
        assertEquals(Moneda.de("40.00"), cupon.aplicarA(PRECIO_LATTE));
        assertEquals("No deja precios negativos", Moneda.de("0.00"),
                Cupon.montoFijo("100").aplicarA(PRECIO_LATTE));
    }

    /** CA3: {@code montoFijo} rechaza montos faltantes, no numéricos o fuera de rango. */
    @Test
    public void ca3_montoFijoRechazaEntradasInvalidas() {
        String[][] casos = {
            {null, "Falta el monto"},
            {"  ", "Falta el monto"},
            {"veinte", "no es un número"},
            {"-5", "mayor que cero"},
            {"0.00", "mayor que cero"},
            {"150.00", "no puede superar"},
            {"20.005", "más de dos decimales"},
        };
        for (String[] caso : casos) {
            IllegalArgumentException error =
                    assertThrows(IllegalArgumentException.class, () -> Cupon.montoFijo(caso[0]));
            assertTrue("Mensaje para " + caso[0] + ": " + error.getMessage(), error.getMessage().contains(caso[1]));
        }
    }

    /** CA3: {@code cortesia} deja el precio en cero y {@code ninguno} lo deja igual. */
    @Test
    public void ca3_cortesiaYNingunoProducenValoresCorrectos() {
        assertEquals("CORTESIA", Cupon.cortesia().obtenerCodigo());
        assertEquals(TipoCupon.CORTESIA, Cupon.cortesia().obtenerTipo());
        assertEquals(Moneda.de("0.00"), Cupon.cortesia().aplicarA(PRECIO_LATTE));
        assertEquals("SIN-CUPON", Cupon.ninguno().obtenerCodigo());
        assertEquals(TipoCupon.NINGUNO, Cupon.ninguno().obtenerTipo());
        assertEquals(PRECIO_LATTE, Cupon.ninguno().aplicarA(PRECIO_LATTE));
    }

    /** CA3: {@code desdeCodigo} traduce cada formato válido al precio esperado. */
    @Test
    public void ca3_desdeCodigoProduceValoresCorrectos() {
        assertEquals(Moneda.de("51.00"), Cupon.desdeCodigo("bear15").aplicarA(PRECIO_LATTE));
        assertEquals(Moneda.de("25.00"), Cupon.desdeCodigo("MENOS35").aplicarA(PRECIO_LATTE));
        assertEquals(Moneda.de("0.00"), Cupon.desdeCodigo("CORTESIA").aplicarA(PRECIO_LATTE));
        assertEquals(PRECIO_LATTE, Cupon.desdeCodigo("").aplicarA(PRECIO_LATTE));
    }

    /** CA3: {@code desdeCodigo} rechaza códigos desconocidos o mal escritos. */
    @Test
    public void ca3_desdeCodigoRechazaEntradasInvalidas() {
        for (String codigo : List.of("GRATIS100", "BEARX", "BEAR", "BEAR-10", "MENOSabc", "MENOS200")) {
            assertThrows("Código " + codigo, IllegalArgumentException.class, () -> Cupon.desdeCodigo(codigo));
        }
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README explica la mejora frente a constructores directos y la diferencia con
     * Simple Factory.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeExplicaLaMejoraYLaDiferencia() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. ¿Qué mejora frente a los constructores directos?"));
        assertTrue(readme.contains("## 4. ¿En qué difiere de Simple Factory?"));
        assertTrue(readme.contains("new Cupon("));
        assertTrue(readme.contains("FabricaBebidas"));
    }
}
