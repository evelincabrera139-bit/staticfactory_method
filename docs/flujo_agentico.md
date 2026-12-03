# Flujo de trabajo asistido (flujo agéntico) · Patrón Static Factory Method

Este documento describe **cómo se construyó** el caso de uso CU-08 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, probar y documentar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Static Factory Method (método fábrica estático)**: ofrecer métodos estáticos con nombre que creen cupones de
descuento válidos y comuniquen la intención de cada creación, y cumplir los criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| Al menos dos métodos estáticos con nombre descriptivo y retorno explícito | Cinco: `porcentaje`, `montoFijo`, `cortesia`, `ninguno` y `desdeCodigo`, todos `public static Cupon` |
| Validación o selección de configuración centralizadas; sin estados inválidos | Constructor privado y clase `final`; rangos de porcentaje y monto validados en los métodos; `desdeCodigo` selecciona el método adecuado |
| Prueba de cada método, sus valores y entradas inválidas | `CriteriosAceptacionMetodoFabricaEstaticoTest` (pruebas `ca3_*` por método) |
| README: mejora frente a constructores y diferencia con Simple Factory | Secciones 3 y 4 del [README](../README.md), verificadas por la prueba `ca4_*` |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Static Factory Method | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, UML con `.puml`, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `02-metodo-fabrica-estatico` de los patrones extendidos | Iteración anterior del mismo flujo |
| Estructura de entrega validada en las actividades anteriores (Prototype y Dependency Injection) | Equipo (humano) |
| Fotografías de licencia libre (Pexels, rawpixel) | Las mismas de la infografía original del patrón |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-08, sus reglas de negocio y criterios | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar la clase con los roles del patrón y la secuencia de creación | Arquitecto UML | `docs/uml/*.puml` + PNG/SVG | Existen los `.puml` de clases y secuencia y sus exportaciones |
| 3 | Reforzar `Cupon`: monto máximo, decimales, mensajes en español, selección en `desdeCodigo` | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio y por método | Tester QA | `src/test/java/…` | 20/20 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración muestra la instancia compartida |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación firmada | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java | Comprobar que los métodos fábrica son `public static Cupon` y que el constructor es privado |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml`) | Descripción oficial de los diagramas UML |
| Graphviz + Python | Exportación PNG/SVG de los diagramas (equivalente a los `.puml`, ver [`uml/README.md`](uml/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/metodofabricaestatico/Cupon.java` | Producto con constructor privado y los cinco métodos fábrica estáticos |
| `src/main/java/com/thebear/cafeteria/metodofabricaestatico/TipoCupon.java` | Tipos de descuento válidos |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoAplicarCupones.java` | CU-08: crea, aplica y rechaza cupones |
| `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` | Punto de entrada de la demostración |
| `src/test/java/…/metodofabricaestatico/CriteriosAceptacionMetodoFabricaEstaticoTest.java` | Pruebas de los criterios CA1 a CA4 |
| `src/test/java/…/metodofabricaestatico/CuponTest.java` | Pruebas complementarias (igualdad, texto, redondeo) |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.puml` / `.png` / `.svg` | Diagrama de clases con los roles del patrón |
| `docs/uml/diagrama-secuencia.puml` / `.png` / `.svg` | Diagrama de secuencia de CU-08 |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/02-metodo-fabrica-estatico.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** y pidió los patrones extendidos, cada uno en su carpeta.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las de Prototype y Dependency Injection.
- Ante la duda entre Static Factory Method y Simple Factory, **confirmó que esta entrega es de Static Factory
  Method**, con los criterios de aceptación que dieron origen a `CriteriosAceptacionMetodoFabricaEstaticoTest`.

Antes de entregar, un integrante del equipo debe completar esta lista **ejecutando y leyendo** el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 20 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☐ |
| 2 | La demostración aplica los cupones al latte y rechaza los tres intentos inválidos | `./scripts/ejecutar.sh` | ☐ |
| 3 | Puede explicar por qué no se puede escribir `new Cupon(…)` fuera de la clase | `Cupon.java` y README, sección 2 | ☐ |
| 4 | Puede explicar la mejora frente a constructores y la diferencia con Simple Factory | README, secciones 3 y 4 | ☐ |
| 5 | El diagrama de clases muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.png` vs. `src/` | ☐ |
| 6 | El diagrama de secuencia corresponde al flujo de `CasoUsoAplicarCupones` | `docs/uml/diagrama-secuencia.png` | ☐ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☐ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☐ |

**Revisó:** ______________________ **Fecha:** ____________ **Observaciones:** ______________________________
