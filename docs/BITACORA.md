# Bitácora del proyecto Waya

Registro de cada cambio hecho en el proyecto, por sesión y con la hora.
Lo más reciente va al final de cada sesión.

---

## Sesión 1: 01/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 02:53 | Se creó el proyecto Android **Waya** en Android Studio (plantilla *Empty Activity*, Kotlin + Jetpack Compose, minSdk 24). | `AndroidStudioProjects\Waya` | — |
| 03:00 | Se copió el proyecto dentro del repositorio, en la carpeta `app/`, y se cambió el package de `com.example.waya` a `com.waya.app`. La copia original quedó en `AndroidStudioProjects\Waya` sin tocar. | `app/` | — |
| 03:04 | Se abrió `PROYECTO_D.P._II_JAIME\app` en Android Studio; quedó conectado a Git. | — | — |
| 03:06 | **Paso 1 subido a GitHub.** Se añadió `.gitignore` en la raíz para no subir la configuración local de Android Studio (`.idea/`). | `.gitignore`, `app/` | `759d113` |
| 03:08 | Pantalla de bienvenida: se reemplazó "Hello Android!" por **"Waya"** y la frase **"Descubre Puno a tu ritmo"**, centradas con una `Column`. La función `Greeting` pasó a llamarse `Bienvenida`. | `app/app/src/main/java/com/waya/app/MainActivity.kt` | `52508e1` |
| 03:10 | Se creó esta bitácora. Bienvenida y bitácora subidas a GitHub. | `docs/BITACORA.md` | `52508e1` |
| 03:11 | **Paso 2:** se creó la clase `Lugar` (data class con nombre, descripción, categoría, distrito, coordenadas y calificación) y una lista de 5 lugares de prueba de Puno. La bienvenida ahora muestra "5 lugares para descubrir". | `model/Lugar.kt` (nuevo), `data/LugaresDePrueba.kt` (nuevo), `MainActivity.kt` | `1cc9ffd` |
| 03:13 | **Arquitectura MVVM (PDF §9):** el código se ordenó en capas. `Lugar` y los datos de prueba pasaron a `data/`. Se creó `LugarRepository` (interface + versión de prueba), `BienvenidaViewModel` con estados **Cargando / Vacío / Éxito / Error** (RF-15) y `BienvenidaScreen`. `MainActivity` solo abre la pantalla. Se añadieron las librerías `lifecycle-viewmodel-compose` y `lifecycle-runtime-compose`. | `data/model/Lugar.kt`, `data/local/LugaresDePrueba.kt`, `data/repository/LugarRepository.kt` (nuevo), `ui/bienvenida/BienvenidaScreen.kt` (nuevo), `ui/bienvenida/BienvenidaViewModel.kt` (nuevo), `MainActivity.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts` | `6aecec8` |
| 03:15 | Se creó `docs/ARQUITECTURA.md`, que explica las capas y relaciona cada tecnología del PDF con su estado. Desde ahora cada cambio se revisa contra el PDF. | `docs/ARQUITECTURA.md` (nuevo) | `6aecec8` |
| 03:18 | Se instaló la app en el emulador (Pixel 8) desde la terminal y se comprobó que muestra la bienvenida nueva. Sin cambios de código. | — | — |
| 03:22 | **Paso 3 (RF-02, CA-01):** pantalla **Lugares de Puno** con una `LazyColumn` de tarjetas (nombre, categoría · distrito, ★ calificación). Tiene su propio `LugaresViewModel` con estados Cargando / Vacío / Éxito / Error (RF-15). La bienvenida tiene un botón **"Explorar lugares"** que abre la lista, y el botón atrás del celular vuelve a la bienvenida. El cambio de pantalla es temporal; en el Paso 5 se usará Navigation Compose. | `ui/lugares/LugaresScreen.kt` (nuevo), `ui/lugares/LugaresViewModel.kt` (nuevo), `ui/bienvenida/BienvenidaScreen.kt`, `MainActivity.kt` | `c72a386` |
| 03:23 | **Probado en el emulador:** la bienvenida muestra el botón, la lista aparece con los 5 lugares y el botón atrás vuelve a la bienvenida. | — | — |
| 03:39 | **Investigación de la problemática** de Puno (estadísticas, problemas del destino, uso del celular por los turistas y apps existentes), con fuentes citadas, y alcance de Waya: qué SÍ y qué NO haremos. Guardada **fuera del repositorio**, en `C:\Users\USUARIO\Documents\Waya investigacion\reports\Problemática turística de Puno.pdf`. Sin cambios de código. | — (fuera del repo) | — |
| 03:45 | **Modelo `Lugar` ampliado** según el PDF (módulos 2 y 3) y la investigación: nuevo `TipoLugar` (Atractivo / Negocio), `recomendaciones` para atractivos, `direccion`, `horario` y `telefono` para negocios, `ultimaActualizacion` y `esDatoDeReferencia`. Se añadieron 2 negocios **ficticios** (prefijo "Demo:"): ahora hay 7 lugares. | `data/model/Lugar.kt`, `data/local/LugaresDePrueba.kt` | `07ade9c` |
| 03:50 | **Paso 4 (RF-02, RF-03, CA-01):** pantalla de **detalle** al tocar una tarjeta. Tiene `DetalleViewModel` con estados Cargando / No encontrado / Éxito / Error, y muestra solo los datos que el lugar tiene, el aviso "Dato de referencia" y la fecha "Actualizado". El repositorio tiene `obtenerLugar(id)`. Las tarjetas muestran el tipo. Botón atrás: detalle → lista → bienvenida. | `ui/detalle/DetalleScreen.kt` (nuevo), `ui/detalle/DetalleViewModel.kt` (nuevo), `data/repository/LugarRepository.kt`, `ui/lugares/LugaresScreen.kt`, `MainActivity.kt` | `40085ae` |
| 03:52 | **Probado en el emulador:** detalle de un atractivo (Uros, con recomendaciones) y de un negocio (Demo: Hospedaje Titicaca, con dirección, horario y teléfono); "Volver a la lista" y el botón atrás funcionan. | — | — |
| 19:46 | **Quitar a Claude como coautor:** se reescribió el historial de `main` para borrar la línea `Co-Authored-By: Claude` de 14 commits; el código, los autores y el resto de los mensajes no cambiaron. Por eso los commits tienen códigos nuevos (ya corregidos en esta bitácora). Respaldo del historial anterior en la rama local `respaldo-antes-de-limpiar`. Se añadieron `.claude/settings.json` (sin atribución en commits ni PRs) y `CLAUDE.md` con la instrucción. | `.claude/settings.json` (nuevo), `CLAUDE.md` (nuevo), `docs/BITACORA.md` | `0d0097a` |
| 19:55 | **Paso 5 (RNF-01 navegación consistente):** navegación con **Navigation Compose** y **barra inferior** de 4 pestañas: Inicio, Mapa (módulo 4), Itinerarios (módulo 5) y Perfil (módulo 1). Cada pantalla tiene una ruta en `Rutas.kt`; el detalle recibe el id en la ruta (`detalle/3`). Mapa, Itinerarios y Perfil muestran por ahora una pantalla **"Próximamente"**. Reemplaza el cambio de pantallas temporal de `MainActivity` (se quitaron los `BackHandler`). Se añadieron las librerías `navigation-compose` 2.10.2 y `material-icons-core`. | `ui/navegacion/Rutas.kt` (nuevo), `ui/navegacion/WayaApp.kt` (nuevo), `ui/proximamente/ProximamenteScreen.kt` (nuevo), `MainActivity.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `docs/ARQUITECTURA.md` | `dd3cb7a` |
| 19:57 | **Probado en el emulador:** Inicio → Explorar lugares → detalle de los Uros; la pestaña Mapa muestra "Próximamente"; al volver a Inicio sigue abierto el detalle; el botón atrás va detalle → lista → bienvenida. | — | — |

**Prácticas pendientes:**
1. Cambiar la frase de bienvenida por una propia y ejecutar con ▶️ Run.
2. Agregar un 8.º lugar a `data/local/LugaresDePrueba.kt` (copiar un bloque `Lugar(...)`, cambiar `id` a 8 y los datos) y comprobar que la bienvenida diga "8 lugares para descubrir".
3. Ver el estado **Error**: en `BienvenidaScreen.kt` abrir el panel *Split* y mirar el preview `BienvenidaErrorPreview`, con el botón "Reintentar".
4. En `LugarCard` (`ui/lugares/LugaresScreen.kt`), agregar un cuarto `Text` que muestre `lugar.descripcion`.
5. Agregar un campo nuevo `precioReferencial: String? = null` a `Lugar` y mostrarlo en el detalle con `Dato(...)`, igual que `horario`. Es el tipo de cambio que podría pedir el ingeniero.
6. Cambiar el ícono de la pestaña **Mapa** en `ui/navegacion/Rutas.kt` (por ejemplo `Icons.Filled.LocationOn`, que hay que importar) y ver el cambio con ▶️ Run.
7. Cambiar el texto de la pantalla "Próximamente" de **Perfil** en `ui/navegacion/WayaApp.kt`.

**Siguiente paso del plan (por confirmar):** Paso 6, **Hilt** (PDF §9, inyección de dependencias): que el repositorio llegue a los ViewModel desde fuera en lugar de crearlo dentro, para después cambiarlo por la versión con Retrofit sin tocar las pantallas.
