# ☕ Cafetería The Bear — Patrón Static Factory Method (extendido)

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Static Factory Method** (método fábrica
estático) en Java: los cupones de descuento de la caja se crean con **métodos estáticos con nombre**
(`Cupon.porcentaje(10)`, `Cupon.cortesia()`…) que dicen qué se crea y nunca permiten un cupón inválido.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [¿Qué mejora frente a los constructores directos?](#3-qué-mejora-frente-a-los-constructores-directos)
4. [¿En qué difiere de Simple Factory?](#4-en-qué-difiere-de-simple-factory)
5. [¿Cuándo conviene Static Factory Method?](#5-cuándo-conviene-static-factory-method)
6. [Estructura de carpetas](#6-estructura-de-carpetas)
7. [Requisitos](#7-requisitos)
8. [Instrucciones para ejecutar](#8-instrucciones-para-ejecutar)
9. [Pruebas: comando y resultado](#9-pruebas-comando-y-resultado)
10. [UML, infografía y flujo agéntico](#10-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** En la caja de The Bear hay cupones de **porcentaje** (10 %), de **monto fijo** ($20 menos), de
**cortesía** (producto gratis) y el caso "**sin cupón**"; además, los clientes llegan con códigos impresos en
volantes (`BEAR15`, `MENOS20`). Si el cupón se creara con un constructor público:

- `new Cupon(TipoCupon.PORCENTAJE, 10)` no dice si el 10 son pesos o porcentaje;
- cualquiera podría crear un cupón de 80 % o de -$5;
- cada cortesía sería un objeto nuevo e idéntico;
- la lógica para traducir el código del volante quedaría repetida en cada caja.

**Caso de uso CU-08 · Aplicar cupones de descuento en caja.**

| | |
|---|---|
| **Actor** | Cajero |
| **Precondición** | El cliente pidió un latte de $60.00 |
| **Flujo principal** | 1. El cajero elige el cupón por su nombre o escribe el código del volante. 2. El método fábrica valida la entrada y crea el cupón (o entrega la instancia compartida). 3. La caja aplica el cupón al precio. |
| **Reglas** | Porcentaje de 1 a 50 %; monto fijo mayor que $0, hasta $100.00 y con dos decimales como máximo; el precio nunca queda negativo; códigos `BEARnn`, `MENOSnn`, `CORTESIA`; código vacío = sin cupón |
| **Flujo alterno** | Entrada inválida → `IllegalArgumentException` con mensaje en español; **el cupón no llega a existir** |
| **Postcondición** | El precio con descuento queda calculado, o el cupón se rechaza con su motivo |

## 2. Patrón aplicado

**Static Factory Method**: la clase ofrece **métodos estáticos con nombre** que devuelven instancias de sí
misma, en lugar de exponer constructores públicos.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Producto | [`Cupon`](src/main/java/com/thebear/cafeteria/metodofabricaestatico/Cupon.java) (`final`) | Objeto del dominio inmutable; su constructor es **privado** |
| Métodos fábrica estáticos | `porcentaje(int)`, `montoFijo(String)`, `cortesia()`, `ninguno()`, `desdeCodigo(String)` | Crean el cupón; nombre descriptivo y retorno explícito `Cupon` |
| Validación centralizada | `porcentaje`, `montoFijo` y `convertirMonto` | Aplican las reglas antes de construir |
| Selección de configuración | `desdeCodigo(String)` | Normaliza el código del volante y delega en el método que corresponde |
| Instancias compartidas | `CORTESIA`, `NINGUNO` | Se reutilizan; no se crean de nuevo |
| Configuración | [`TipoCupon`](src/main/java/com/thebear/cafeteria/metodofabricaestatico/TipoCupon.java) | Tipos de descuento válidos |
| Cliente | [`CasoUsoAplicarCupones`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoAplicarCupones.java) | Pide cupones por su nombre y los aplica |

```java
private Cupon(String codigo, TipoCupon tipo, BigDecimal valor) { … }   // nadie más puede hacer new

public static Cupon porcentaje(int porcentaje) {
    if (porcentaje < 1 || porcentaje > PORCENTAJE_MAXIMO) {
        throw new IllegalArgumentException(
                "El porcentaje debe estar entre 1 y " + PORCENTAJE_MAXIMO + " (se recibió " + porcentaje + ")");
    }
    return new Cupon(PREFIJO_PORCENTAJE + porcentaje, TipoCupon.PORCENTAJE, BigDecimal.valueOf(porcentaje));
}

public static Cupon cortesia() {
    return CORTESIA;                       // siempre la misma instancia (es inmutable)
}

public static Cupon desdeCodigo(String codigo) {
    …
    if (limpio.startsWith(PREFIJO_PORCENTAJE)) {
        return porcentaje(Integer.parseInt(numero));   // selecciona y reutiliza la misma validación
    }
    …
}
```

| Método | Instancia | Validación | Ejemplo con latte de $60 |
|--------|-----------|------------|--------------------------|
| `porcentaje(int)` | Nueva | 1 a 50 % | `porcentaje(10)` → $54.00 |
| `montoFijo(String)` | Nueva | > $0, ≤ $100.00, máximo 2 decimales | `montoFijo("20.00")` → $40.00 |
| `cortesia()` | Compartida | — | $0.00 |
| `ninguno()` | Compartida | — | $60.00 |
| `desdeCodigo(String)` | Según el código | Formato `BEARnn`, `MENOSnn`, `CORTESIA` + reglas del método elegido | `desdeCodigo("bear15")` → $51.00 |

## 3. ¿Qué mejora frente a los constructores directos?

| Con constructor público | Con métodos fábrica estáticos |
|-------------------------|-------------------------------|
| `new Cupon(TipoCupon.PORCENTAJE, 10)`: hay que adivinar qué significa cada parámetro | `Cupon.porcentaje(10)`: **el nombre comunica la intención** |
| Todos los constructores se llaman igual; dos formas de crear con los mismos tipos de parámetro chocan | Cada forma de crear tiene **su propio nombre** (`porcentaje(int)` y un hipotético `piezasGratis(int)` pueden convivir) |
| Un constructor **siempre crea un objeto nuevo** | `cortesia()` y `ninguno()` **reutilizan** la misma instancia inmutable |
| Las validaciones se reparten (o se olvidan) en cada lugar que hace `new` | **Validación en un solo lugar**; como el constructor es privado, no hay forma de saltarla |
| Traducir el código del volante requiere lógica externa | `desdeCodigo("BEAR15")` **selecciona la configuración** y delega en `porcentaje(15)` |
| Un constructor solo puede devolver su propia clase | Un método fábrica podría devolver un subtipo o una implementación oculta sin cambiar su firma |

## 4. ¿En qué difiere de Simple Factory?

Ambos encapsulan la creación, pero no son lo mismo:

| | **Static Factory Method** (este proyecto) | **Simple Factory** |
|---|---|---|
| ¿Dónde vive? | En la **propia clase** del producto: `Cupon.porcentaje(10)` | En una **clase aparte**: `FabricaBebidas` |
| ¿Cuántos métodos? | **Varios**, uno por intención, cada uno con su nombre | Normalmente **uno**, que recibe un parámetro: `crear(TipoBebida.LATTE)` |
| ¿Qué devuelve? | Una instancia de **la misma clase** (o un subtipo oculto) | **Una de varias clases concretas** de una familia (`Latte`, `Americano`…) bajo una interfaz común |
| ¿Qué decide? | Cómo construir y validar **un tipo** de objeto | **Qué clase** instanciar según el parámetro |
| Visibilidad del constructor | Privado: los métodos estáticos son el único camino | Las clases concretas suelen tener constructores visibles para la fábrica |
| Ejemplos en Java | `List.of()`, `Integer.valueOf()`, `Optional.empty()`, `LocalDate.of()` | Una clase `FabricaBebidas` con un `switch` sobre `TipoBebida` |

```java
// Static Factory Method: la clase se crea a sí misma, con nombres de intención
Cupon diezPorCiento = Cupon.porcentaje(10);
Cupon gratis        = Cupon.cortesia();

// Simple Factory: una clase aparte elige QUÉ clase concreta crear
Bebida bebida = FabricaBebidas.crear(TipoBebida.LATTE);   // devuelve un Latte
```

En resumen: **Static Factory Method** es una alternativa al constructor de **una** clase; **Simple Factory**
centraliza la decisión de **qué** clase de una familia crear.

## 5. ¿Cuándo conviene Static Factory Method?

**Conviene cuando:**

- un objeto se puede crear de varias formas y cada una significa algo distinto;
- hay reglas del dominio que ningún objeto debe saltarse (rangos, formatos, montos);
- conviene reutilizar instancias inmutables (cortesía, sin cupón, valores frecuentes);
- hay que traducir una entrada externa (un código, un texto) al objeto correcto.

**No conviene cuando:** el objeto tiene una sola forma obvia de crearse, o se necesita elegir entre muchas
clases distintas de una familia (ahí encaja mejor Simple Factory o Factory Method).

**Limitaciones:** una clase con constructor privado no se puede extender por herencia; los métodos estáticos
no destacan tanto en la documentación como los constructores (conviene usar nombres claros); y si la lógica
de creación crece mucho, el producto se sobrecarga y es mejor mover la creación a una fábrica aparte.

## 6. Estructura de carpetas

```text
sfm-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a PNG/SVG
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoAplicarCupones.java      ← CU-08
│   │   ├── metodofabricaestatico/
│   │   │   ├── Cupon.java                      ← producto + métodos fábrica estáticos
│   │   │   └── TipoCupon.java                  ← tipos de descuento
│   │   └── util/Moneda.java                    ← dinero con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── metodofabricaestatico/
│           ├── CriteriosAceptacionMetodoFabricaEstaticoTest.java  ← criterios CA1 a CA4
│           └── CuponTest.java
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/02-metodo-fabrica-estatico.md  ← guía del patrón
│   └── uml/                           ← fuentes .puml y exportaciones PNG/SVG
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 7. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para regenerar diagramas: **PlantUML**, o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 8. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

### Resultado esperado

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Static Factory Method
==============================================

▶ CU-08 Aplicar cupones de descuento en caja  [Static Factory Method]
----------------------------------------------
  Precio del latte: $60.00 MXN
  Cupon.porcentaje(10)         → BEAR10 (PORCENTAJE)    → $54.00 MXN
  Cupon.montoFijo("20.00")     → MENOS20 (MONTO_FIJO)   → $40.00 MXN
  Cupon.cortesia()             → CORTESIA (CORTESIA)    → $0.00 MXN
  Cupon.desdeCodigo("bear15")  → BEAR15 (PORCENTAJE)    → $51.00 MXN
  Cupon.desdeCodigo("")        → SIN-CUPON (NINGUNO)    → $60.00 MXN
  ¿cortesia() devuelve siempre la misma instancia? Sí
  Rechazado Cupon.porcentaje(80): El porcentaje debe estar entre 1 y 50 (se recibió 80)
  Rechazado Cupon.montoFijo("150.00"): El monto del cupón no puede superar $100.00 MXN
  Rechazado Cupon.desdeCodigo("GRATIS100"): Código de cupón inválido: GRATIS100
```

Los tres últimos intentos se rechazan **dentro del método fábrica**: el cupón inválido nunca llega a existir.

## 9. Pruebas: comando y resultado

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

Resultado:

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
....................
Time: 0.06

OK (20 tests)
```

**Trazabilidad de los criterios de aceptación** (todas en
[`CriteriosAceptacionMetodoFabricaEstaticoTest`](src/test/java/com/thebear/cafeteria/metodofabricaestatico/CriteriosAceptacionMetodoFabricaEstaticoTest.java), 14 pruebas):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Al menos dos métodos estáticos con nombre descriptivo y retorno explícito | `ca1_existenAlMenosDosMetodosFabricaEstaticos`, `ca1_losNombresSonDescriptivosYElRetornoEsExplicito`, `ca1_noHayConstructoresPublicosNiSubclases` |
| **CA2** · Validación y selección de configuración centralizadas; sin estados inválidos | `ca2_noSePuedenCrearCuponesInvalidos`, `ca2_desdeCodigoSeleccionaLaConfiguracion`, `ca2_seleccionaEntreInstanciaCompartidaYNueva` |
| **CA3** · Cada método, sus valores resultantes y entradas inválidas | `ca3_porcentajeProduceValoresCorrectos`, `ca3_porcentajeRechazaEntradasInvalidas`, `ca3_montoFijoProduceValoresCorrectos`, `ca3_montoFijoRechazaEntradasInvalidas`, `ca3_cortesiaYNingunoProducenValoresCorrectos`, `ca3_desdeCodigoProduceValoresCorrectos`, `ca3_desdeCodigoRechazaEntradasInvalidas` |
| **CA4** · README: mejora frente a constructores y diferencia con Simple Factory | `ca4_elReadmeExplicaLaMejoraYLaDiferencia` (comprueba las secciones 3 y 4 de este documento) |

Entradas inválidas probadas: porcentajes `-5`, `0`, `51`, `80`; montos `null`, vacío, `"veinte"`, `"-5"`,
`"0.00"`, `"150.00"`, `"20.005"`; códigos `GRATIS100`, `BEARX`, `BEAR`, `BEAR-10`, `MENOSabc`, `MENOS200`, `BEAR80`.

Además: [`CuponTest`](src/test/java/com/thebear/cafeteria/metodofabricaestatico/CuponTest.java)
(4 pruebas de igualdad, texto y redondeo) y
[`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas del caso de uso completo).

El flujo completo (compilación, pruebas, Javadoc sin avisos, diagramas, documentación y demostración) se
comprueba con `./flujo-agentico/orquestador.sh`; su último resultado está en
[`flujo-agentico/reportes/reporte-ejecucion.md`](flujo-agentico/reportes/reporte-ejecucion.md).

## 10. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): fuentes PlantUML (`.puml`) y exportaciones PNG/SVG.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-08) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.png) | ![Secuencia](docs/uml/diagrama-secuencia.png) |

- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  métodos y sus reglas, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/02-metodo-fabrica-estatico.md`](docs/patrones/02-metodo-fabrica-estatico.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
