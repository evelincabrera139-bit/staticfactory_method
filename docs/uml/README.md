# Diagramas UML · Patrón Static Factory Method

Las **fuentes oficiales** son los archivos PlantUML (`.puml`) de esta carpeta. Junto a cada uno está su
exportación en **PNG** y **SVG**.

| Diagrama | Tipo UML | Fuente PlantUML | Exportación |
|----------|----------|-----------------|-------------|
| Roles del patrón Static Factory Method | **Clases** | [`diagrama-clases.puml`](diagrama-clases.puml) | [PNG](diagrama-clases.png) · [SVG](diagrama-clases.svg) |
| CU-08 Aplicar cupones de descuento en caja | **Secuencia** | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) | [PNG](diagrama-secuencia.png) · [SVG](diagrama-secuencia.svg) |
| Actor y caso de uso | Casos de uso | [`diagrama-casos-de-uso.puml`](diagrama-casos-de-uso.puml) | [PNG](diagrama-casos-de-uso.png) · [SVG](diagrama-casos-de-uso.svg) |
| Paquetes del proyecto | Paquetes | [`diagrama-paquetes.puml`](diagrama-paquetes.puml) | [PNG](diagrama-paquetes.png) · [SVG](diagrama-paquetes.svg) |

## Cómo regenerar las exportaciones

```bash
./scripts/generar-diagramas.sh
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para
  clases, paquetes y casos de uso, y un script de Python para la secuencia. Así se generaron las imágenes
  incluidas, porque en el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido
  (clases, roles, relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code** también se pueden ver y exportar con la extensión *PlantUML* (jebbs.plantuml):
  abrir el `.puml` → `Alt+D` para la vista previa → *Export Current Diagram*.

## Roles del patrón en el diagrama de clases

| Estereotipo / sección | Elemento | Rol |
|-----------------------|----------|-----|
| `«Producto con métodos fábrica estáticos»` | `Cupon` (final) | Objeto del dominio inmutable; su constructor es `«privado»` |
| Sección *métodos fábrica estáticos* | `porcentaje`, `montoFijo`, `cortesia`, `ninguno`, `desdeCodigo` | Crean el cupón; nombre descriptivo y retorno explícito `Cupon` |
| Sección *validación centralizada* | `convertirMonto` | Regla común para montos, usada por `montoFijo` y `desdeCodigo` |
| `«instancia compartida»` | `CORTESIA`, `NINGUNO` | Objetos que se reutilizan en lugar de crear nuevos |
| `«Configuración»` | `TipoCupon` | Tipos de descuento válidos |
| `«Cliente»` | `CasoUsoAplicarCupones` | Pide cupones por su nombre y los aplica |
| `«Raíz de la aplicación»` | `AplicacionCafeteria` | Crea el caso de uso y lo ejecuta |

## Diagrama de clases

![Diagrama de clases](diagrama-clases.png)

## Diagrama de secuencia

Muestra los tres caminos del patrón: un cupón **nuevo** y validado (`porcentaje(10)`), una **instancia
compartida** (`cortesia()`), la **selección de configuración** (`desdeCodigo("bear15")`) y una entrada
**rechazada** (`montoFijo("150.00")`), que nunca llega a crear un objeto.

![Diagrama de secuencia](diagrama-secuencia.png)

## Casos de uso y paquetes

| | |
|---|---|
| ![Casos de uso](diagrama-casos-de-uso.png) | ![Paquetes](diagrama-paquetes.png) |
