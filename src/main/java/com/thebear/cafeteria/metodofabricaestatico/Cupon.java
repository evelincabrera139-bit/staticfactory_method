package com.thebear.cafeteria.metodofabricaestatico;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/**
 * <h2>Patrón Static Factory Method — Cupones de descuento de la caja</h2>
 *
 * <p>Un cupón se crea <b>solo</b> mediante métodos estáticos con nombre, cada uno con
 * tipo de retorno explícito {@code Cupon}:</p>
 * <ul>
 *   <li>{@link #porcentaje(int)}: descuento en porcentaje (1 a {@value #PORCENTAJE_MAXIMO} %).</li>
 *   <li>{@link #montoFijo(String)}: descuento de un monto en pesos (hasta $100).</li>
 *   <li>{@link #cortesia()}: producto gratis; siempre la misma instancia.</li>
 *   <li>{@link #ninguno()}: sin descuento (objeto nulo); siempre la misma instancia.</li>
 *   <li>{@link #desdeCodigo(String)}: traduce el código impreso en un volante y
 *       <b>selecciona</b> cuál de los anteriores corresponde.</li>
 * </ul>
 *
 * <p>El constructor es <b>privado</b> y la clase es {@code final}: no existe otra forma de
 * crear un cupón, así que todas las reglas del dominio se validan en un solo lugar y es
 * imposible obtener un cupón inválido (por ejemplo, de 80 % o de -$5).</p>
 *
 * <p>¿Por qué no {@code new Cupon(TipoCupon.PORCENTAJE, 10)}?</p>
 * <ol>
 *   <li><b>El nombre comunica la intención</b>: {@code Cupon.porcentaje(10)} se lee solo;
 *       con un constructor habría que adivinar qué significa el 10.</li>
 *   <li><b>Puede reutilizar instancias</b>: {@code cortesia()} y {@code ninguno()} no crean
 *       objetos nuevos (son inmutables).</li>
 *   <li><b>Valida y traduce</b> la entrada antes de crear el objeto.</li>
 * </ol>
 *
 * <p>Es la misma técnica que usa Java en {@code List.of()}, {@code Integer.valueOf()} u
 * {@code Optional.empty()}.</p>
 */
public final class Cupon {

    /** Porcentaje máximo de descuento permitido por la política de la cafetería. */
    public static final int PORCENTAJE_MAXIMO = 50;

    /** Monto máximo de un cupón de monto fijo, en pesos. */
    public static final BigDecimal MONTO_MAXIMO = Moneda.de("100.00");

    /** Única instancia del cupón de cortesía (se reutiliza porque es inmutable). */
    private static final Cupon CORTESIA = new Cupon("CORTESIA", TipoCupon.CORTESIA, BigDecimal.ZERO);

    /** Única instancia del cupón vacío (objeto nulo). */
    private static final Cupon NINGUNO = new Cupon("SIN-CUPON", TipoCupon.NINGUNO, BigDecimal.ZERO);

    /** Prefijo de los códigos impresos de porcentaje: BEAR10, BEAR15… */
    private static final String PREFIJO_PORCENTAJE = "BEAR";

    /** Prefijo de los códigos impresos de monto fijo: MENOS20, MENOS35… */
    private static final String PREFIJO_MONTO = "MENOS";

    /** Código que identifica al cupón. */
    private final String codigo;

    /** Tipo de descuento. */
    private final TipoCupon tipo;

    /** Valor del descuento (porcentaje o pesos, según el tipo). */
    private final BigDecimal valor;

    /**
     * Constructor <b>privado</b>: obliga a usar los métodos fábrica estáticos, que son
     * los únicos que validan las reglas del dominio.
     *
     * @param codigo código del cupón
     * @param tipo   tipo de descuento
     * @param valor  valor del descuento
     */
    private Cupon(String codigo, TipoCupon tipo, BigDecimal valor) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.valor = valor;
    }

    /**
     * Crea un cupón de descuento en porcentaje.
     *
     * @param porcentaje porcentaje entre 1 y {@value #PORCENTAJE_MAXIMO}
     * @return cupón nuevo con código {@code BEAR<porcentaje>}
     * @throws IllegalArgumentException si el porcentaje está fuera de rango
     */
    public static Cupon porcentaje(int porcentaje) {
        if (porcentaje < 1 || porcentaje > PORCENTAJE_MAXIMO) {
            throw new IllegalArgumentException(
                    "El porcentaje debe estar entre 1 y " + PORCENTAJE_MAXIMO + " (se recibió " + porcentaje + ")");
        }
        return new Cupon(PREFIJO_PORCENTAJE + porcentaje, TipoCupon.PORCENTAJE, BigDecimal.valueOf(porcentaje));
    }

    /**
     * Crea un cupón de descuento por monto fijo.
     *
     * @param monto monto en pesos, por ejemplo {@code "20.00"}; mayor que cero, hasta
     *              $100.00 y con dos decimales como máximo
     * @return cupón nuevo con código {@code MENOS<monto>}
     * @throws IllegalArgumentException si el monto falta, no es un número, tiene más de
     *                                  dos decimales o está fuera de rango
     */
    public static Cupon montoFijo(String monto) {
        BigDecimal valor = convertirMonto(monto);
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException("El monto del cupón debe ser mayor que cero");
        }
        if (valor.compareTo(MONTO_MAXIMO) > 0) {
            throw new IllegalArgumentException("El monto del cupón no puede superar " + Moneda.formatear(MONTO_MAXIMO));
        }
        BigDecimal montoEnCentavos = Moneda.redondear(valor);
        return new Cupon(PREFIJO_MONTO + montoEnCentavos.stripTrailingZeros().toPlainString(),
                TipoCupon.MONTO_FIJO, montoEnCentavos);
    }

    /**
     * Devuelve el cupón de cortesía. <b>Siempre es la misma instancia.</b>
     *
     * @return cupón de cortesía compartido
     */
    public static Cupon cortesia() {
        return CORTESIA;
    }

    /**
     * Devuelve el cupón vacío (sin descuento). <b>Siempre es la misma instancia.</b>
     *
     * @return cupón vacío compartido
     */
    public static Cupon ninguno() {
        return NINGUNO;
    }

    /**
     * Traduce el código impreso en un volante y <b>selecciona</b> la configuración del
     * cupón que le corresponde, delegando en los demás métodos fábrica para que las
     * validaciones sean las mismas.
     *
     * <p>Formatos válidos: {@code BEAR10} (porcentaje), {@code MENOS20} (monto fijo) y
     * {@code CORTESIA}. Un código vacío o nulo devuelve {@link #ninguno()}.</p>
     *
     * @param codigo código escrito por el cliente (no distingue mayúsculas ni espacios)
     * @return cupón correspondiente
     * @throws IllegalArgumentException si el código no tiene un formato válido o su valor
     *                                  está fuera de rango
     */
    public static Cupon desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return ninguno();
        }
        String limpio = codigo.trim().toUpperCase(Locale.ROOT);
        if (limpio.equals("CORTESIA")) {
            return cortesia();
        }
        if (limpio.startsWith(PREFIJO_PORCENTAJE)) {
            String numero = limpio.substring(PREFIJO_PORCENTAJE.length());
            if (!numero.matches("\\d{1,3}")) {
                throw new IllegalArgumentException("Código de cupón inválido: " + codigo);
            }
            return porcentaje(Integer.parseInt(numero));
        }
        if (limpio.startsWith(PREFIJO_MONTO)) {
            return montoFijo(limpio.substring(PREFIJO_MONTO.length()));
        }
        throw new IllegalArgumentException("Código de cupón inválido: " + codigo);
    }

    /**
     * Convierte el texto de un monto a número, con mensajes de error en español.
     *
     * @param monto texto del monto
     * @return el monto como {@link BigDecimal}
     * @throws IllegalArgumentException si falta, no es un número o tiene más de dos decimales
     */
    private static BigDecimal convertirMonto(String monto) {
        if (monto == null || monto.isBlank()) {
            throw new IllegalArgumentException("Falta el monto del cupón");
        }
        BigDecimal valor;
        try {
            valor = new BigDecimal(monto.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El monto del cupón no es un número: " + monto, error);
        }
        if (valor.stripTrailingZeros().scale() > Moneda.DECIMALES) {
            throw new IllegalArgumentException("El monto del cupón no puede tener más de dos decimales");
        }
        return valor;
    }

    /**
     * Aplica el descuento a un precio. Nunca devuelve un precio negativo.
     *
     * @param precio precio original
     * @return precio con descuento, redondeado a centavos
     */
    public BigDecimal aplicarA(BigDecimal precio) {
        Objects.requireNonNull(precio, "Falta el precio");
        BigDecimal resultado = switch (tipo) {
            case PORCENTAJE -> precio.subtract(
                    precio.multiply(valor).divide(BigDecimal.valueOf(100), Moneda.DECIMALES, RoundingMode.HALF_UP));
            case MONTO_FIJO -> precio.subtract(valor);
            case CORTESIA -> BigDecimal.ZERO;
            case NINGUNO -> precio;
        };
        return Moneda.redondear(resultado.max(BigDecimal.ZERO));
    }

    /**
     * Código del cupón.
     *
     * @return por ejemplo "BEAR10"
     */
    public String obtenerCodigo() {
        return codigo;
    }

    /**
     * Tipo de descuento.
     *
     * @return tipo del cupón
     */
    public TipoCupon obtenerTipo() {
        return tipo;
    }

    /**
     * Valor del descuento.
     *
     * @return porcentaje o monto, según el tipo
     */
    public BigDecimal obtenerValor() {
        return valor;
    }

    /**
     * Dos cupones son iguales si tienen el mismo tipo y valor.
     *
     * @param otro objeto a comparar
     * @return {@code true} si son equivalentes
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cupon cupon)) {
            return false;
        }
        return tipo == cupon.tipo && valor.compareTo(cupon.valor) == 0;
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return código hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(tipo, valor.stripTrailingZeros());
    }

    /**
     * Texto legible del cupón.
     *
     * @return por ejemplo "BEAR10 (PORCENTAJE)"
     */
    @Override
    public String toString() {
        return codigo + " (" + tipo + ")";
    }
}
