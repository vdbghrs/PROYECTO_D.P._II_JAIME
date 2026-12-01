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
| 03:06 | **Paso 1 subido a GitHub.** Se añadió `.gitignore` en la raíz para no subir la configuración local de Android Studio (`.idea/`). | `.gitignore`, `app/` | `014bfd3` |
| 03:08 | Pantalla de bienvenida: se reemplazó "Hello Android!" por **"Waya"** y la frase **"Descubre Puno a tu ritmo"**, centradas con una `Column`. La función `Greeting` pasó a llamarse `Bienvenida`. | `app/app/src/main/java/com/waya/app/MainActivity.kt` | `3cad84d` |
| 03:10 | Se creó esta bitácora. Bienvenida y bitácora subidas a GitHub. | `docs/BITACORA.md` | `3cad84d` |
| 03:11 | **Paso 2:** se creó la clase `Lugar` (data class con nombre, descripción, categoría, distrito, coordenadas y calificación) y una lista de 5 lugares de prueba de Puno. La bienvenida ahora muestra "5 lugares para descubrir". | `model/Lugar.kt` (nuevo), `data/LugaresDePrueba.kt` (nuevo), `MainActivity.kt` | `2be089d` |
| 03:13 | **Arquitectura MVVM (PDF §9):** el código se ordenó en capas. `Lugar` y los datos de prueba pasaron a `data/`. Se creó `LugarRepository` (interface + versión de prueba), `BienvenidaViewModel` con estados **Cargando / Vacío / Éxito / Error** (RF-15) y `BienvenidaScreen`. `MainActivity` solo abre la pantalla. Se añadieron las librerías `lifecycle-viewmodel-compose` y `lifecycle-runtime-compose`. | `data/model/Lugar.kt`, `data/local/LugaresDePrueba.kt`, `data/repository/LugarRepository.kt` (nuevo), `ui/bienvenida/BienvenidaScreen.kt` (nuevo), `ui/bienvenida/BienvenidaViewModel.kt` (nuevo), `MainActivity.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts` | `f7d7a8c` |
| 03:15 | Se creó `docs/ARQUITECTURA.md`, que explica las capas y relaciona cada tecnología del PDF con su estado. Desde ahora cada cambio se revisa contra el PDF. | `docs/ARQUITECTURA.md` (nuevo) | `f7d7a8c` |

**Prácticas pendientes:**
1. Cambiar la frase de bienvenida por una propia y ejecutar con ▶️ Run.
2. Agregar un 6.º lugar a `data/local/LugaresDePrueba.kt` (copiar un bloque `Lugar(...)`, cambiar `id` a 6 y los datos) y comprobar que la bienvenida diga "6 lugares para descubrir".
3. Ver el estado **Error**: en `BienvenidaScreen.kt` abrir el panel *Split* y mirar el preview `BienvenidaErrorPreview`, con el botón "Reintentar".

**Siguiente paso del plan:** Paso 3, pantalla con la lista de lugares (LazyColumn con tarjetas), con su propio ViewModel y UiState (RF-02, CA-01).
