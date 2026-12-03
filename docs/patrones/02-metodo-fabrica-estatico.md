# Static Factory Method (Método fábrica estático)

> Patrón creacional (extendido) · Caso de uso: **CU-08 Aplicar cupones de descuento en caja** · Paquete: `com.thebear.cafeteria.metodofabricaestatico`

![Rebanada de pastel con café](../infografia/fotos/mfe-pastel.jpg)
*Rebanada de pastel con café. Foto: Lisa Fotios (Pexels License), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Un **método estático** de la propia clase que devuelve una instancia de ella, en lugar de exponer un constructor público. A diferencia de un constructor, **tiene nombre**, puede **devolver objetos ya existentes** (caché) y puede **validar o traducir** la entrada antes de crear el objeto.

## 2. Problema en la Cafetería The Bear

Un cupón puede ser de porcentaje, de monto fijo, de cortesía o no existir. Con constructores públicos el código sería `new Cupon(TipoCupon.PORCENTAJE, 10)`: poco legible, sin validación central y creando objetos idénticos una y otra vez para la cortesía.

## 3. Solución aplicada

`Cupon` tiene **constructor privado** y métodos estáticos con nombre: `porcentaje(int)`, `montoFijo(String)`, `cortesia()`, `ninguno()` y `desdeCodigo(String)`. Cada método valida antes de construir (porcentaje de 1 a 50 %, monto mayor que $0 y hasta $100). `cortesia()` y `ninguno()` devuelven **siempre la misma instancia** inmutable; `desdeCodigo` traduce `BEAR15` o `MENOS20`, **selecciona** el método adecuado y rechaza códigos inválidos.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Producto | `Cupon` (final) | Objeto del dominio inmutable con constructor privado. |
| Métodos fábrica estáticos | `porcentaje`, `montoFijo`, `cortesia`, `ninguno`, `desdeCodigo` | Crean el cupón con nombre descriptivo y retorno `Cupon`; validan las reglas. |
| Configuración | `TipoCupon` | Tipos válidos de descuento. |
| Instancias en caché | `Cupon.cortesia()`, `Cupon.ninguno()` | Objetos compartidos que se reutilizan. |
| Cliente | `CasoUsoAplicarCupones` | Crea cupones por su nombre y los aplica. |

## 5. Diagrama de clases UML

![Diagrama UML de Static Factory Method](../uml/diagrama-clases.svg)

Fuente PlantUML: [`docs/uml/diagrama-clases.puml`](../uml/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
private Cupon(String codigo, TipoCupon tipo, BigDecimal valor) { … }   // constructor privado

public static Cupon porcentaje(int porcentaje) {
    if (porcentaje < 1 || porcentaje > PORCENTAJE_MAXIMO) {
        throw new IllegalArgumentException("El porcentaje debe estar entre 1 y " + PORCENTAJE_MAXIMO);
    }
    return new Cupon(PREFIJO_PORCENTAJE + porcentaje, TipoCupon.PORCENTAJE, BigDecimal.valueOf(porcentaje));
}

public static Cupon cortesia() {
    return CORTESIA;          // siempre la misma instancia (es inmutable)
}
```

## 7. Ventajas

- Nombres descriptivos: `Cupon.montoFijo("20.00")` se explica solo.
- Puede devolver instancias en caché (`cortesia()`), ahorrando memoria.
- Validación y traducción centralizadas (`desdeCodigo`).
- Puede devolver subtipos o implementaciones ocultas sin cambiar la firma.

## 8. Desventajas

- Una clase con solo constructores privados no se puede extender por herencia.
- Los métodos estáticos no destacan en la documentación tanto como los constructores; conviene usar nombres conocidos (`of`, `de`, `desde…`).

## 9. ¿Cuándo usarlo?

En objetos de valor inmutables (dinero, fechas, cupones), cuando hay varias formas de crear el objeto o cuando conviene reutilizar instancias. Java lo usa en `List.of()`, `Integer.valueOf()` y `Optional.empty()`.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/metodofabricaestatico/CriteriosAceptacionMetodoFabricaEstaticoTest.java`](../../src/test/java/com/thebear/cafeteria/metodofabricaestatico/CriteriosAceptacionMetodoFabricaEstaticoTest.java)

## 11. Infografía

![Infografía de Static Factory Method](../infografia_patron.png)

---
[← Volver al README](../../README.md)
