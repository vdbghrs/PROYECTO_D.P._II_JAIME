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
| 19:55 | **Paso 5 (RNF-01 navegación consistente):** navegación con **Navigation Compose** y **barra inferior** de 4 pestañas: Inicio, Mapa (módulo 4), Itinerarios (módulo 5) y Perfil (módulo 1). Cada pantalla tiene una ruta en `Rutas.kt`; el detalle recibe el id en la ruta (`detalle/3`). Mapa, Itinerarios y Perfil muestran por ahora una pantalla **"Próximamente"**. Reemplaza el cambio de pantallas temporal de `MainActivity` (se quitaron los `BackHandler`). Se añadieron las librerías `navigation-compose` 2.10.2 y `material-icons-core`. | `ui/navegacion/Rutas.kt` (nuevo), `ui/navegacion/WayaApp.kt` (nuevo), `ui/proximamente/ProximamenteScreen.kt` (nuevo), `MainActivity.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `docs/ARQUITECTURA.md` | `dd3cb7a` |
| 19:57 | **Probado en el emulador:** Inicio → Explorar lugares → detalle de los Uros; la pestaña Mapa muestra "Próximamente"; al volver a Inicio sigue abierto el detalle; el botón atrás va detalle → lista → bienvenida. | — | — |

**Prácticas pendientes:**
1. Cambiar la frase de bienvenida por una propia y ejecutar con ▶️ Run.
2. Agregar un 13.º lugar a `data/local/LugaresDePrueba.kt` (copiar un bloque `Lugar(...)`, cambiar `id` a 13 y los datos) y comprobar que la bienvenida diga "13 lugares para descubrir".
3. Ver el estado **Error**: en `BienvenidaScreen.kt` abrir el panel *Split* y mirar el preview `BienvenidaErrorPreview`, con el botón "Reintentar".
4. En `LugarCard` (`ui/lugares/LugaresScreen.kt`), agregar un cuarto `Text` que muestre `lugar.descripcion`.
5. Agregar un campo nuevo `precioReferencial: String? = null` a `Lugar` y mostrarlo en el detalle con `Dato(...)`, igual que `horario`. Es el tipo de cambio que podría pedir el ingeniero.
6. Cambiar el ícono de la pestaña **Mapa** en `ui/navegacion/Rutas.kt` (por ejemplo `Icons.Filled.LocationOn`, que hay que importar) y ver el cambio con ▶️ Run.
7. Cambiar el texto de la pantalla "Próximamente" de **Perfil** en `ui/navegacion/WayaApp.kt`.

**Siguiente paso del plan (por confirmar):** Paso 6, **Hilt** (PDF §9, inyección de dependencias): que el repositorio llegue a los ViewModel desde fuera en lugar de crearlo dentro, para después cambiarlo por la versión con Retrofit sin tocar las pantallas.

---

## Sesión 2: 03/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 17:49 | **Paso 6 (RF-04, CA-02): búsqueda y filtros** en la lista de lugares. Se busca por texto (nombre, descripción, categoría o distrito, sin importar tildes ni mayúsculas) y se filtra por tipo y por categoría. Muestra la cantidad de resultados y, si nada coincide, un mensaje con el botón **"Limpiar filtros"**. Sale de la investigación: los turistas buscan sobre todo lugares y restaurantes, y casi solo conocen Uros. Se hizo antes que Hilt, que pasa a ser un paso posterior. | `ui/lugares/FiltrosLugares.kt` (nuevo), `ui/lugares/LugaresViewModel.kt`, `ui/lugares/LugaresScreen.kt`, `docs/ARQUITECTURA.md` | `f410cfc` |
| 17:49 | **Pruebas:** 6 pruebas unitarias de los filtros, todas correctas. En el emulador: "Negocio" muestra 2 lugares; "Hospedaje", 1; "amantani" sin tilde encuentra Isla Taquile; al volver del detalle se conserva la búsqueda; "xyz" muestra el mensaje y "Limpiar filtros" devuelve los 7 lugares. | `app/src/test/java/com/waya/app/FiltrosLugaresTest.kt` (nuevo) | `f410cfc` |
| 18:02 | **Paso 7 (RF-02, CA-01): 5 atractivos poco visibles:** Isla Amantaní, Llachón, Chucuito e Inca Uyo, Templos coloniales de Juli y Chullpas de Cutimbo. Ahora hay 12 lugares. Nueva categoría **"Turismo comunitario"** (Amantaní y Llachón), que aparece sola en los filtros. Sale de la investigación: el turismo se concentra en Uros. Ubicación y distrito consultados en OpenStreetMap y Wikipedia; las **calificaciones son de prueba** y todo está marcado como "Dato de referencia". | `data/local/LugaresDePrueba.kt` | `604b3bf` |
| 18:02 | **Pruebas:** se ajustaron 2 pruebas a los datos nuevos y las 6 pasan. En el emulador: la bienvenida dice "12 lugares para descubrir", el buscador encuentra los 5 y "Turismo comunitario" muestra 2. | `app/src/test/java/com/waya/app/FiltrosLugaresTest.kt` | `604b3bf` |

**Práctica pendiente (además de las de la sesión 1):**
8. En `filtrarLugares` (`ui/lugares/FiltrosLugares.kt`), hacer que la búsqueda también encuentre texto de `recomendaciones` (es opcional: usar `lugar.recomendaciones.orEmpty()`). Probar buscando "bloqueador": debe aparecer Uros.

**Siguiente paso (por confirmar):** **Hilt** (PDF §9, inyección de dependencias).

---

## Sesión 3: 10/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 01:00 | **Aporte de MelvinPandia32:** se agregó el lugar 13, **Mirador Kuntur Wasi** (Atractivo · Mirador). Ahora hay 13 lugares. | `data/local/LugaresDePrueba.kt` | `e3f7de3` |
| 18:10 | Android Studio no podía ejecutar la app ("Couldn't terminate previous instance of app"): el emulador Pixel 8 estaba trabado. El código compilaba bien. Se reinició el emulador. Sin cambios de código. | — | — |
| 18:25 | **Corrección del lugar 13:** sus datos lo ubicaban en Juliaca ("cerro Monos"), pero el Mirador Kuntur Wasi está en la ciudad de Puno, en Orkapata (OpenStreetMap). Se corrigieron distrito, coordenadas y descripción, y se añadió una recomendación por la altura. **Probado:** 7 pruebas correctas; en el emulador la bienvenida dice "13 lugares para descubrir" y "kuntur" encuentra el mirador en Puno. | `data/local/LugaresDePrueba.kt` | `55bcbdd` |

**Siguiente paso (por confirmar):** **Hilt** (PDF §9, inyección de dependencias).

---

## Sesión 4: 13/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 13:04 | **Aporte de 2004melenudo:** lugares 14 y 15, **Lampa, la ciudad rosada** y **Complejo Arqueológico de Pucará** (Patrimonio cultural, RF-02). Ahora hay 15 lugares. Botón **"Volver a la lista"** con forma de globo en el detalle. Cambios en el README. | `data/local/LugaresDePrueba.kt`, `ui/theme/FormaGlobo.kt` (nuevo), `ui/detalle/DetalleScreen.kt`, `README.md` | `95ff105`, `03af60b` |
| 15:51 | **Aporte de 2004melenudo:** foto de los Uros como fondo de la bienvenida (W. Bulach, Wikimedia Commons, CC BY-SA 4.0). La imagen `fondo_puno` no se subió, así que la app no compilaba. | `ui/theme/FondoFoto.kt` (nuevo), `ui/bienvenida/BienvenidaScreen.kt` | `2f84a7c` |
| 18:58 | **Corrección:** se agregó la imagen que faltaba, `fondo_puno.jpg` (la misma foto de W. Bulach, "00 1634 Titicacasee - Uros islands", a 1280 px). Va en `drawable-nodpi` para que Android no la escale según la pantalla. **Probado:** la app compila y las pruebas unitarias pasan. Falta verla en el emulador. | `res/drawable-nodpi/fondo_puno.jpg` (nuevo) | `81d6277` |
| 19:05 | Revisión de los documentos: `ARQUITECTURA.md` ahora incluye `FormaGlobo.kt`, `FondoFoto.kt` y la imagen de fondo con su crédito. Se revisaron los lugares 14 y 15: tienen todos los datos y están marcados como "Dato de referencia". | `docs/ARQUITECTURA.md` | `e4dfa21` |
| 19:10 | **README restaurado:** el commit `95ff105` (2004melenudo) había borrado la explicación de la base de datos (PostgreSQL 16 + Docker Compose). Se volvió a poner y se conservaron sus líneas "LUGARES TURISTICOS EXPLORADOS Y VISUALIZADOS EN PUNO" y "NOTA: EDITADO POR JAIME, MELVIN Y VANESA". | `README.md` | `1b79dcf` |
| 19:20 | **Foto de fondo cambiada a la que eligió el grupo:** en el chat de WhatsApp eligieron la **opción 9, "Islas de los Uros"** (balsa de totora con personas, mensajes de May a las 15:16–15:23). La imagen agregada a las 18:58 era otra foto de los Uros (casas de totora). Se reemplazó por la correcta: "00 1635 Reed Islands of Lake Titicaca", del mismo autor (W. Bulach, CC BY-SA 4.0), a 1280 px. **Probado:** la app compila y las pruebas pasan. | `res/drawable-nodpi/fondo_puno.jpg` | `f8947a8` |
| 19:25 | **Revisión del chat del curso (WhatsApp):** el Ing. Aceituno mandó un ejemplo de **mapa y ruta óptima con Google**, `github.com/mighel15/Sample_Maps_Routes`. La key va en `local.properties` como `MAPS_API_KEY` y se crea en Google Cloud con *Maps SDK for Android* y *Routes API*. En el sorteo, nuestro **grupo 07 (Elfer Jaime, Vanesa May y Marconi Melvin) salió en el turno 3: expone el 15/12/2026**. | — | — |
| 19:45 | **Paso 8 (RF-05, módulo 4): pestaña Mapa.** Mapa de Google con un marcador por cada uno de los 15 lugares. Al tocar un marcador se ve el nombre, y al tocar el nombre se abre el detalle. Tiene `MapaViewModel` con estados Cargando / Vacío / Éxito / Error (RF-15). Se hizo como el ejemplo del ingeniero: `maps-compose`, `play-services-maps` y `secrets-gradle-plugin`, que lee la key de `local.properties` (no se sube a GitHub). Se añadió `local.defaults.properties` para que compile sin key. Se pasó a **Kotlin 2.4.20 y Java 17**, igual que el ejemplo, porque maps-compose 9 lo pide. **Probado:** compila y las pruebas pasan. Falta poner la key real y verlo en el emulador. | `ui/mapa/MapaScreen.kt` (nuevo), `ui/mapa/MapaViewModel.kt` (nuevo), `ui/navegacion/WayaApp.kt`, `AndroidManifest.xml`, `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `local.defaults.properties` (nuevo), `docs/ARQUITECTURA.md` | `f6bba51` |
| 20:05 | Revisión del chat: el 3/12 el ingeniero mandó **MiBolsillo-API** (backend Node.js + Express + MySQL con Swagger) y **MyBalance** (la app que lo usa con Retrofit). Son el modelo del backend; no hay una key que él entregue. El 10/12 pidió para el **informe**: prototipo a mano, prototipo con software, enlace a GitHub (repositorio público) y manual de usuario. En la **exposición** se ve la app y el código, y cada integrante responde una pregunta técnica. | — | — |
| 20:15 | **PostgreSQL 16 instalado** en la PC (winget, servicio `postgresql-16`). Se creó la base `explorepuno` y se cargaron el esquema y los datos de `db/`. | — | — |
| 20:25 | **Paso 9a (PDF §9, backend propio + OpenAPI):** backend en `backend/` con la misma estructura que MiBolsillo-API (Express, rutas, controladores, Swagger) pero con PostgreSQL. Endpoints `GET /api/lugares` y `GET /api/lugares/:id` (404 si no existe, 400 si el id no es válido). Nueva tabla `lugares` con los mismos campos que la clase `Lugar` y los 15 lugares de la app. **Probado** con curl y Swagger (`/api-docs`). | `backend/` (nuevo), `db/migrations/002_lugares_waya.sql`, `db/seeds/002_lugares_waya.sql` | `9c7ec88` |
| 20:50 | **Paso 9b (Retrofit):** la app pide los lugares al backend. Nuevos `WayaApi` y `ClienteApi`, y `LugarRepositoryRemoto`, que usan los 4 ViewModel; las pantallas no cambiaron. **Problema encontrado:** Android 17 bloquea a las apps la red local (`10.0.2.2`). Se usa `localhost:3000` + `adb reverse tcp:3000 tcp:3000`. **Probado en el emulador:** "15 lugares para descubrir", la lista y el detalle de un negocio llegan del backend; sin backend se ve el estado Error con "Reintentar". | `data/remote/` (nuevo), `data/repository/LugarRepository.kt`, 4 ViewModel, `AndroidManifest.xml`, `res/xml/network_security_config.xml` (nuevo), `app/build.gradle.kts`, `gradle/libs.versions.toml`, `backend/README.md`, `docs/ARQUITECTURA.md` | `7ebd619` |

**Siguiente paso (por confirmar):** API key de Google Maps, informe (prototipos y manual de usuario) y guía de preguntas para la exposición del 15/12.

---

## Sesión 5: 13/12/2026 (noche, después de que se apagó la laptop)

El grupo pidió avanzar con todo lo que faltaba del PDF antes de la exposición del 15/12, sin ir
paso por paso.

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 20:20 | La laptop se apagó. Al volver, todo seguía en su lugar y en GitHub. Se encendieron de nuevo el backend y el emulador y se ejecutó `adb reverse`. La app volvió a mostrar "15 lugares para descubrir". Sin cambios de código. | — | — |
| 20:47 | **Paso 10a, backend (RF-01, RF-07 a RF-14):** **login y registro** con contraseña cifrada (**bcrypt**) y sesión con **JWT** (RNF-04). También favoritos, itinerarios (crear, editar, borrar, agregar y quitar lugares, cambiar el orden), reseñas con **promedio**, recomendaciones por reglas, edición de un negocio por su responsable y gestión de usuarios y roles por el administrador. Nadie puede tocar lo de otra persona (403, CA-07). Hay nueva migración 003 y **3 usuarios demo** (contraseña `Demo1234`). Todo está documentado en Swagger. **Probado:** `npm test`, 8 pruebas de la API correctas. | `backend/src/` (middlewares, utils, 6 controllers y 6 routes nuevos), `backend/pruebas/api.test.js`, `db/migrations/003_usuarios_waya.sql`, `db/seeds/003_usuarios_demo.sql`, `backend/README.md` | `9bf3a63` |
| 21:06 | **Paso 10b, app (RF-01, RF-05 a RF-12):** **Perfil** con iniciar sesión, crear cuenta, favoritos y cerrar sesión, y la sesión guardada en **DataStore**. **Itinerarios**: lista, crear, eliminar, cambiar el orden con ▲▼, quitar, editar y "Ver ruta en Google Maps". En la **ficha**: corazón de favorito, "Agregar a itinerario" y **reseñas** con estrellas y promedio. En el **Inicio**: "Recomendados para ti". En el **Mapa**: "Mostrar mi ubicación", que pide el permiso solo en ese momento y lo explica antes (RNF-05). Si se niega, el mapa sigue funcionando. Un interceptor de OkHttp agrega el token a cada petición. Se borró la pantalla "Próximamente". **Probado en el emulador:** login con error y sin error, favorito, itinerario con 2 lugares, cambio de orden que sigue igual tras cerrar y abrir la app, reseña que cambia el promedio de 4.5 a 4.3, permiso negado y cerrar sesión. Además, 14 pruebas unitarias correctas (7 nuevas en `ValidacionesTest`). | `data/` (modelos, `SesionLocal`, `Errores`, 4 repositorios nuevos), `WayaAplicacion.kt`, `ui/perfil/`, `ui/itinerarios/`, `ui/comun/Validaciones.kt`, `ui/detalle/`, `ui/mapa/MapaScreen.kt`, `ui/bienvenida/`, `ui/navegacion/`, `AndroidManifest.xml` | `6d93670` |
| 21:10 | **Documentos:** README principal con los pasos para levantar todo (CA-10). **Manual de usuario** con 12 capturas del emulador. **Guía para la exposición:** guion de la demo, preguntas técnicas con respuesta y cambios en vivo para practicar. `ARQUITECTURA.md` actualizada. | `README.md`, `docs/MANUAL_DE_USUARIO.md`, `docs/manual/*.jpg`, `docs/GUIA_EXPOSICION.md`, `docs/ARQUITECTURA.md` | `a0f47c4` |

**Pendiente:**
- **Key de Google Maps** en `app/local.properties` (sin ella el mapa sale en gris).
- **Prototipo a mano** y **prototipo con software** para el informe; se pueden usar las capturas de `docs/manual/` como base.
- Como mejora: Hilt, ruta dibujada con Routes API y pantallas de administración dentro de la app (hoy se hacen desde Swagger).

**Práctica para la exposición:** ver `docs/GUIA_EXPOSICION.md`, sección 4.

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 21:20 | **Paso 11, Hilt (PDF §9):** inyección de dependencias como en los ejemplos del ingeniero. `@HiltAndroidApp` (WayaAplicacion), `@AndroidEntryPoint` (MainActivity), `@HiltViewModel` en los 7 ViewModel, `@Inject constructor` en los repositorios y el módulo `di/ModuloDatos.kt` (Retrofit, DataStore y `LugarRepository` → remoto). Las pantallas usan `hiltViewModel()`. Se quitó `Contenedor`. Hilt 2.61 + KSP 2.3.15. Además, el botón "Mostrar mi ubicación" se movió arriba a la derecha para no tapar el zoom. **Probado:** compila, 14 pruebas unitarias correctas; en el emulador funcionan login, perfil con favoritos, detalle con reseñas, itinerario, mapa y lista. | `WayaAplicacion.kt`, `MainActivity.kt`, `di/ModuloDatos.kt` (nuevo), `data/repository/*`, 7 ViewModel, 7 Screen, `build.gradle.kts`, `libs.versions.toml`, `docs/ARQUITECTURA.md`, `docs/GUIA_EXPOSICION.md` | `6b98276` |
| 22:30 | **Informe:** prototipo con software (wireframe de las 8 pantallas + flujo de navegación, PNG y PDF), plantilla imprimible para el prototipo a mano y guía paso a paso para crear la key de Google Maps (con el paquete `com.waya.app` y la huella SHA-1). | `docs/prototipo/` (nuevo), `docs/GOOGLE_MAPS_KEY.md` (nuevo) | `35aec84` |
| 22:45 | **Informe en Word** de 23 páginas, con índice y las secciones del PDF del ingeniero: presentación, problema, objetivos, actores, RF y RNF con su estado, arquitectura MVVM, modelo de datos, API con captura de Swagger, prototipos, manual con capturas, pruebas, criterios de aceptación, limitaciones, contribuciones y conclusiones. Falta pegar las fotos del prototipo a mano en la sección 9 y revisar los aportes de cada integrante en la sección 13. Además, se reinició el backend para que Swagger muestre las 18 rutas. | `docs/informe/Waya_Informe_Grupo07.docx`, `.pdf`, `swagger.png` | `fc9abfe` |
| 00:05 | **Paso 12a, backend:** paginación opcional en `GET /lugares?pagina=&limite=` (RNF-03); nombre y categoría de un lugar solo los cambia el administrador (RF-14, catálogo); `PUT /auth/password` para cambiar la contraseña y `PUT /admin/usuarios/:id/password` para una contraseña temporal (RF-01, recuperación por el administrador); `GET /auth/negocios` con los negocios que el usuario puede editar (RF-13). Documentado en Swagger (21 rutas). **Probado:** `npm test` con 11 pruebas correctas (3 nuevas). | `lugares.controller.js`, `auth.controller.js`, `admin.controller.js`, `auth.routes.js`, `admin.routes.js`, `openapi.yaml`, `pruebas/api.test.js` | `2cf0c42` |
| 00:30 | **Paso 12b, app:** el **responsable** ve "Mis negocios" en Perfil y "Editar datos del lugar" solo en su negocio (RF-13). El **administrador** tiene la pantalla "Administrar usuarios" (cambiar rol y contraseña temporal), edita cualquier lugar, incluidos nombre y categoría, y oculta o vuelve a publicar reseñas (RF-14, CA-08). Además, "Cambiar contraseña" en Perfil y **distancia al lugar** en la ficha ("A 19.1 km de ti"), calculada en el teléfono y solo con permiso (RNF-05). Nuevos `GestionRepository`, `ui/admin/`, `Distancia.kt` y diálogos. **Probado en el emulador:** editar el horario como responsable, sin botón en un lugar ajeno, cambio de rol guardado en la base de datos, reseña oculta que cambia el promedio de 4.3 a 4.5 y distancia. Los datos de demostración se dejaron como estaban. 19 pruebas unitarias correctas (5 nuevas). | `data/model/Gestion.kt`, `WayaApi.kt`, `GestionRepository.kt`, `ui/admin/*`, `ui/detalle/*`, `ui/perfil/*`, `ui/comun/*`, `ui/navegacion/*`, `DistanciaYGestionTest.kt`, `docs/manual/13..18*.jpg` | `6957465` |
| 00:40 | **Documentos actualizados para el Paso 12:** manual (cambiar contraseña, responsable, administrador y distancia), guía de exposición (demo del responsable y el administrador en la app, nuevas preguntas y cambios en vivo), arquitectura, endpoints del backend e **informe** regenerado (24 páginas, nueva captura de Swagger). | `docs/MANUAL_DE_USUARIO.md`, `docs/GUIA_EXPOSICION.md`, `docs/ARQUITECTURA.md`, `backend/README.md`, `docs/informe/*` | `e72252b` |
| 00:57 | **Revisión del grupo de WhatsApp del curso:** el Ing. Aceituno mandó el ejemplo `Sample_Maps_Routes` (mapa + ruta óptima con las librerías de Google) y la configuración de la key (Maps SDK for Android + Routes API, en `local.properties` como `MAPS_API_KEY`). **Paso 13, ruta óptima en el mapa:** misma estructura que el ejemplo (DTO, Retrofit, repositorio, ViewModel y pantalla). En el itinerario, "Ruta óptima en el mapa" pide a Google el mejor recorrido, lo dibuja con una línea azul y muestra distancia y tiempo; "Usar este orden" guarda el orden propuesto (RF-08). La app envía su paquete y su SHA-1 para que funcione con una key restringida. Sin key avisa y ofrece "Ver en Google Maps". **Probado en el emulador:** aviso sin key y, con una key falsa, la petición llega a Google y la app muestra "Google rechazó la key". 23 pruebas unitarias correctas (4 nuevas). | `data/model/Ruta.kt`, `data/remote/RoutesApi.kt`, `ClienteRoutes.kt`, `RutaRepository.kt`, `ui/itinerarios/RutaItinerario*.kt`, `ItinerarioDetalleScreen.kt`, `di/ModuloDatos.kt`, navegación, `libs.versions.toml`, `RutaOptimaTest.kt`, `docs/GOOGLE_MAPS_KEY.md` | `9e30c81` |
| 00:57 | **Documentos de la ruta óptima:** arquitectura, manual, guía de exposición (paso 6b y preguntas) e informe regenerado. | `docs/ARQUITECTURA.md`, `docs/MANUAL_DE_USUARIO.md`, `docs/GUIA_EXPOSICION.md`, `docs/informe/*` | `0774ab4` |
| 01:23 | **Paso 14, mapa y ruta sin key (3 niveles):** sin key de Google la app usa **OpenStreetMap** (osmdroid) en la pestaña Mapa y en la ruta: puntos rojos, tarjeta con "Ver ficha", "mi ubicación" con permiso y "Centrar en mí". La ruta óptima prueba en orden: 1) Google Routes API (con key), 2) **OSRM** de OpenStreetMap (gratis, sin key), 3) **cálculo en el teléfono** sin internet (mejor orden por distancia y línea punteada). La pantalla dice quién la calculó. A OSRM solo se envían coordenadas de lugares. **Probado en el emulador:** mapa de OpenStreetMap, tarjeta y ficha, permiso "solo esta vez" y centrado; ruta por calles con OSRM (33.6 km, 43 min); itinerario de 5 lugares reordenado y "Usar este orden" guardado; sin wifi ni datos, línea punteada calculada en el teléfono con el mapa ya guardado. Se borró el itinerario de prueba, se restauró la red y se quitó el permiso. 25 pruebas unitarias correctas (2 nuevas). | `ui/comun/MapaOsm.kt` (nuevo), `data/remote/OsrmApi.kt` (nuevo), `RutaRepository.kt`, `RutaItinerario*.kt`, `ui/mapa/MapaScreen.kt`, `di/ModuloDatos.kt`, `libs.versions.toml`, `build.gradle.kts`, `RutaOptimaTest.kt` | `9ce3e58` |
| 01:23 | **Documentos del Paso 14:** README, manual (3 capturas nuevas), guía de exposición (pasos 6b y 6c, preguntas de los 3 niveles), arquitectura, guía de la key e informe regenerado. | `README.md`, `docs/*.md`, `docs/manual/19..21*.jpg`, `docs/informe/*` | `e01db2e` |

**Pendiente:**
- **Key de Google Maps** (el ingeniero la espera, con Maps SDK for Android y Routes API): el proyecto "Waya ExplorePuno" ya existe en Google Cloud, pero falta activar la facturación (Google pide un prepago); queda para que el equipo lo revise. Sin la key la app usa OpenStreetMap y OSRM, así que todo funciona igual.
- **Prototipo a mano:** dibujarlo con la plantilla de `docs/prototipo/` y pegar las fotos en la sección 9 del informe.
- Revisar los aportes de cada integrante (sección 13 del informe) y practicar con `docs/GUIA_EXPOSICION.md`.


---

## Sesión 6: 14/12/2026 (un día antes de la exposición)

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 08:32 | **Detalle de redacción en las reseñas (RF-11):** con una sola reseña la ficha decía "1 reseñas"; ahora dice "1 reseña" y, con más, "N reseñas". **Probado:** compila y las 25 pruebas unitarias son correctas. | `ui/detalle/SeccionResenas.kt` | `402158b` |

**Pendiente:**
- **Prototipo a mano:** dibujarlo con la plantilla de `docs/prototipo/` y pegar las fotos en la sección 9 del informe.
- Revisar los aportes de cada integrante (sección 13 del informe).
- Key de Google Maps (opcional: sin ella la app usa OpenStreetMap y OSRM).
- Practicar con `docs/GUIA_EXPOSICION.md`.

---

## Sesión 7: 15/12/2026 (día de la exposición, práctica de cambios en vivo)

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 00:01 | **Mensaje de error más claro (RF-15, estado Error):** "No se pudieron cargar los lugares" → "Sin conexión con el servidor. Intenta de nuevo". El mismo texto estaba en **3 ViewModels** (Inicio, Lista y Mapa), porque cada pantalla tiene su propio estado; se encontró con Ctrl + Shift + F. **Probado en el emulador:** sin servidor sale el mensaje nuevo con "Reintentar"; al volver a conectar, Reintentar carga los 15 lugares (Error → Cargando → Éxito). 25 pruebas unitarias correctas. | `ui/bienvenida/BienvenidaViewModel.kt`, `BienvenidaScreen.kt` (vista previa), `ui/lugares/LugaresViewModel.kt`, `ui/mapa/MapaViewModel.kt`, `docs/MANUAL_DE_USUARIO.md` | `ce82572` |
| 00:06 | **Informe de entrega (lo que pidió el ingeniero por WhatsApp):** PDF nuevo y corto, solo con los 4 puntos: 1) prototipo a mano (con los recuadros para las fotos), 2) prototipo con software, 3) enlace al código fuente en GitHub con código QR, carpetas y pasos para ejecutarlo, 4) manual de usuario con capturas. Se hace desde un HTML y se convierte a PDF con Edge. El informe largo de 24 páginas se queda igual. | `docs/informe/entrega.html`, `docs/informe/Waya_Informe_Entrega_Grupo07.pdf`, `docs/informe/qr_repo.png` | `eaac3cd` |

---

## Sesión 8: 16/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 22:22 | **Ya no hace falta escribir `adb reverse` a mano:** al darle Run en Android Studio, la app decía "Sin conexión con el servidor". Android Studio reinicia adb o el emulador, y eso borra la redirección `localhost:3000` → computadora. Ahora una tarea de Gradle (`adbReverse`, que corre antes de `preBuild`) ejecuta `adb reverse tcp:3000 tcp:3000` en cada compilación; si no hay dispositivo, el error se ignora. **Probado:** se borró la redirección y, al compilar, volvió sola, también cuando Gradle reutiliza la caché. | `app/app/build.gradle.kts` | `cc70367` |
| 22:57 | **Waya publicada en internet.** Backend y base PostgreSQL en **Render** con un Blueprint (`render.yaml`, plan gratis): https://waya-api-emi6.onrender.com (Swagger en `/api-docs`). `config/db.js` acepta `DATABASE_URL` (Render) además del `.env` local. `scripts/iniciar-bd.js` (`npm run iniciar-bd`) crea las tablas y carga los datos demo la primera vez, en el mismo orden que el README; si ya existen, no hace nada. En la app, la versión **release** usa Render y la **debug** (Run en Android Studio) sigue con `localhost`. El APK release se descarga en **https://waya-app-grupo07.netlify.app**. **Probado:** el script en un esquema vacío (24 tablas, 15 lugares, 3 usuarios; la 2.ª vez no duplica nada), las 11 pruebas del backend, en Render el login y los 15 lugares, y el APK release en el emulador sin `adb reverse`. | `render.yaml`, `backend/src/config/db.js`, `backend/scripts/iniciar-bd.js`, `backend/package.json`, `app/app/build.gradle.kts` | `d394ad7`, `72a786d` |

**Pendiente:**
- El backend tiene que estar encendido (`npm start` en `backend/`).
- Si el emulador se queda en negro o se cuelga, ábrelo con gráficos por software (Device Manager → Edit → Graphics: Software).
- Render gratis: el servidor se duerme tras 15 min sin uso; la primera petición tarda ~1 min. La base gratis de Render vence a los 30 días (renovarla o pasar a Neon).


---

## Sesión 9: 17/12/2026

| Hora | Qué se hizo | Archivos | Commit |
|---|---|---|---|
| 05:37 | **Waya se puede usar desde el navegador.** La APK release se subió a **Appetize.io** (emulador Android en la web): https://appetize.io/app/b_ftdxddg3t7sqhegtrvwhnbfo3y. En https://waya-app-grupo07.netlify.app se agregó el botón "Probar Waya en el navegador" junto al de descarga. **Probado:** en Chrome abre un Pixel 7 con Waya, que carga los lugares desde Render. Plan gratis de Appetize: 30 minutos de uso al mes; para meter el celular dentro de la página (embed) hace falta un plan de pago. | Página de Netlify (fuera del repo) | — |