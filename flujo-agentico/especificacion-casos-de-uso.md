# Especificación del caso de uso — Cafetería The Bear · Static Factory Method

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón de creación **Static Factory Method** (patrón extendido).

### Actores

| Actor | Descripción |
|-------|-------------|
| Cajero | Aplica los cupones de descuento en la caja punto de venta. |

## 2. Caso de uso

### CU-08 · Aplicar cupones de descuento en caja — **Static Factory Method**
- **Problema:** La caja maneja cupones de porcentaje, de monto fijo, de cortesía y "sin cupón", además de códigos impresos en volantes. Con constructores públicos (`new Cupon(tipo, valor)`) no se entiende qué se crea y nada impide crear cupones inválidos.
- **Flujo principal:** 1) El cajero elige el cupón por su nombre (`porcentaje`, `montoFijo`, `cortesia`) o escribe el código del volante (`desdeCodigo`). 2) El método fábrica valida la entrada y crea el cupón, o devuelve la instancia compartida. 3) La caja aplica el cupón al precio del latte ($60.00).
- **Reglas de negocio:** porcentaje de 1 a 50 %; monto fijo mayor que $0, hasta $100.00 y con dos decimales como máximo; el precio con descuento nunca es negativo; códigos válidos `BEARnn`, `MENOSnn`, `CORTESIA`; código vacío = sin cupón.
- **Flujos alternos:** porcentaje fuera de rango, monto inválido o código desconocido → `IllegalArgumentException` con mensaje en español y el cupón no se crea.
- **Criterios de aceptación:** (CA1) al menos dos métodos estáticos de creación con nombres descriptivos y tipo de retorno explícito; (CA2) validación y selección de configuración centralizadas, sin estados inválidos; (CA3) pruebas de cada método, sus valores y sus entradas inválidas; (CA4) el README explica la mejora frente a constructores directos y la diferencia con Simple Factory.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. Montos con `BigDecimal` (nunca `double`).
