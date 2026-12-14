# Arquitectura de Waya

Basada en la sección 9 del enunciado (*ProyectoFinal.pdf*, "Arquitectura y tecnologías").

## Vista general

```
 [App Android]  ──HTTP/REST──►  [Backend propio (API)]  ──►  [Base de datos]
  Kotlin + Compose               Node.js + Express             PostgreSQL 16 (db/)
  Retrofit + OkHttp              backend/ (Swagger)            lugares, users, roles,
  DataStore (sesión)             JWT + bcrypt                  favoritos, itinerarios,
                                                               itinerario_lugares, resenas
```

El PDF exige que la persistencia de negocio esté en el servidor: no se acepta un CRUD local sin
comunicación cliente-servidor. Desde el Paso 9 la app pide los lugares al **backend propio**
(`backend/`, como el ejemplo MiBolsillo-API del ingeniero) con **Retrofit**. Solo cambió la
implementación del repositorio (`LugarRepositoryRemoto`); las pantallas no se tocaron.
Cómo correrlo: `backend/README.md`.

## Capas de la app (MVVM)

```
 UI (Compose)          ViewModel                 Repositorio              Fuente de datos
 BienvenidaScreen ──►  BienvenidaViewModel  ──►  LugarRepository   ──►   Retrofit (WayaApi) → backend
   dibuja el estado      guarda el estado         única puerta a          lugaresDePrueba (vistas previas)
                         (UiState)                los datos
```

| Capa | Qué hace | Regla |
|---|---|---|
| **UI** (`ui/<pantalla>/...Screen.kt`) | Dibuja la pantalla según el estado. | No pide datos directamente; solo lee `uiState` y avisa eventos (por ejemplo, "Reintentar"). |
| **ViewModel** (`ui/<pantalla>/...ViewModel.kt`) | Pide datos al repositorio y expone el estado como `StateFlow`. | No conoce Compose ni de dónde vienen los datos. |
| **Repositorio** (`data/repository/`) | Entrega los datos a los ViewModel. | Es una *interface*: `LugarRepositoryRemoto` (backend, la que usa la app) y `LugarRepositoryPrueba` (datos locales). |
| **Remoto** (`data/remote/`) | `WayaApi` (endpoints), `ClienteApi` (Retrofit + token) y `Errores.kt` (mensajes). | La dirección está en `API_URL` (`app/build.gradle.kts`). |
| **Modelo** (`data/model/`) | Clases de datos (`Lugar`, `Usuario`, `Itinerario`, `Resena`). | Solo datos, sin lógica de pantalla. |
| **Fuente local** (`data/local/`) | `SesionLocal` (DataStore) y datos de prueba marcados como tales. | La sesión es lo único que se guarda en el teléfono. |

### Inyección de dependencias con Hilt (PDF §9)

Nadie crea sus dependencias con `new`/`()`: **Hilt** las crea y las entrega.

| Pieza | Qué hace |
|---|---|
| `WayaAplicacion` con `@HiltAndroidApp` | Enciende Hilt al abrir la app y restaura la sesión |
| `MainActivity` con `@AndroidEntryPoint` | Permite entregar ViewModel a sus pantallas |
| `di/ModuloDatos.kt` (`@Module`) | Dice cómo crear `WayaApi` (Retrofit) y `SesionLocal` (DataStore), y que `LugarRepository` es `LugarRepositoryRemoto` |
| Repositorios con `@Inject constructor` | Hilt sabe crearlos solo; `SesionRepository` es `@Singleton` (una sesión para toda la app) |
| ViewModel con `@HiltViewModel` + `@Inject constructor` | Reciben sus repositorios ya creados |
| Pantallas con `viewModel: X = hiltViewModel()` | Piden el ViewModel a Hilt |

Para probar sin backend bastaría con cambiar en `ModuloRepositorios` `LugarRepositoryRemoto` por
`LugarRepositoryPrueba`; ninguna pantalla ni ViewModel cambia.

## Sesión y seguridad (RF-01, RNF-04)

```
Perfil → PerfilViewModel → SesionRepository → POST /api/auth/login → { token, usuario }
                                  │
                                  ├─ SesionLocal (DataStore): guarda token y datos → sigue con sesión al reabrir
                                  └─ ClienteApi.token: el interceptor agrega "Authorization: Bearer <token>"
```

- El backend guarda las contraseñas con **bcrypt** y firma el token con **JWT** (`JWT_SECRET` en `.env`).
- Las rutas de favoritos, itinerarios y reseñas exigen el token (401 si falta).
- El dueño siempre sale del token: nadie puede tocar el itinerario o la reseña de otro (403, CA-07).
- Roles: `registered_user`, `business_manager` (edita solo su negocio, RF-13) y `administrator`
  (modera reseñas y gestiona usuarios, RF-14, CA-08). Usuarios demo en `backend/README.md`.

## Estados de pantalla (RF-15)

Cada pantalla tiene un `UiState` con los cuatro estados que pide el PDF:
`Cargando`, `Vacio`, `Exito` y `Error` (este último con botón **Reintentar**, CA-09).

## Estructura de carpetas

```
com.waya.app
├── MainActivity.kt              ← solo aplica el tema y abre WayaApp
├── WayaAplicacion.kt            ← @HiltAndroidApp: enciende Hilt y restaura la sesión
├── di/ModuloDatos.kt            ← módulo de Hilt: cómo crear Retrofit, DataStore y el repositorio
├── data
│   ├── model/                   ← Lugar, Usuario, Itinerario, Resena, Gestion (negocios y admin)
│   ├── local/
│   │   ├── LugaresDePrueba.kt
│   │   └── SesionLocal.kt       ← DataStore: guarda el token y el usuario
│   ├── remote/
│   │   ├── WayaApi.kt           ← todos los endpoints del backend
│   │   ├── RoutesApi.kt + ClienteRoutes.kt ← Routes API de Google (otro Retrofit)
│   │   ├── OsrmApi.kt           ← ruta con OpenStreetMap (OSRM), sin key
│   │   ├── ClienteApi.kt        ← Retrofit + interceptor que agrega el token
│   │   └── Errores.kt           ← convierte errores de red en mensajes claros
│   └── repository/
│       ├── LugarRepository.kt   ← lugares y recomendaciones (RF-02, RF-12)
│       ├── SesionRepository.kt  ← login, registro, cerrar sesión (RF-01)
│       ├── FavoritoRepository.kt   (RF-09)
│       ├── ItinerarioRepository.kt (RF-07, RF-08)
│       ├── ResenaRepository.kt     (RF-10, RF-11)
│       ├── RutaRepository.kt       ← ruta óptima con la Routes API de Google
│       └── GestionRepository.kt    ← responsable, administrador y cambio de contraseña (RF-01, RF-13, RF-14)
└── ui
    ├── navegacion/
    │   ├── Rutas.kt             ← dirección de cada pantalla y las 4 pestañas
    │   └── WayaApp.kt           ← barra inferior + NavHost (qué pantalla va en cada ruta)
    ├── comun/
    │   ├── Validaciones.kt      ← validaciones de formularios (RNF-09)
    │   ├── MapaOsm.kt           ← mapa de OpenStreetMap (osmdroid) cuando no hay key de Google
    │   └── Distancia.kt         ← distancia al lugar (Haversine) con la ubicación del teléfono
    ├── bienvenida/
    │   ├── BienvenidaScreen.kt  ← incluye "Recomendados para ti" (RF-12)
    │   └── BienvenidaViewModel.kt
    ├── lugares/
    │   ├── LugaresScreen.kt     ← buscador, filtros y lista en tarjetas (RF-02, RF-04)
    │   ├── LugaresViewModel.kt  ← guarda los filtros elegidos y calcula la lista
    │   └── FiltrosLugares.kt    ← reglas de búsqueda y filtro (RF-04)
    ├── detalle/
    │   ├── DetalleScreen.kt     ← ficha, favorito ♥ y "Agregar a itinerario" (RF-02, RF-03, RF-08, RF-09)
    │   ├── SeccionResenas.kt    ← promedio, formulario y lista; el admin oculta/publica (RF-10, RF-11, RF-14)
    │   ├── DialogoEditarLugar.kt ← el responsable o el admin edita los datos (RF-13, RF-14)
    │   └── DetalleViewModel.kt
    ├── mapa/
    │   ├── MapaScreen.kt        ← marcadores y "Mostrar mi ubicación" con permiso (RF-05, RF-06)
    │   └── MapaViewModel.kt     ← pide los lugares al repositorio (MapaUiState)
    ├── itinerarios/
    │   ├── ItinerariosScreen.kt          ← lista, crear y eliminar (RF-07)
    │   ├── ItinerariosViewModel.kt
    │   ├── DialogoItinerario.kt          ← formulario de título y fecha
    │   ├── ItinerarioDetalleScreen.kt    ← orden ▲▼, quitar, editar y "Ver ruta" (RF-08)
    │   ├── ItinerarioDetalleViewModel.kt ← incluye moverEnLista() y enlaceRuta()
    │   ├── RutaItinerarioScreen.kt       ← mapa con la ruta óptima dibujada (Routes API)
    │   └── RutaItinerarioViewModel.kt
    ├── perfil/
    │   ├── PerfilScreen.kt      ← sesión, favoritos, mis negocios, administrar, cambiar contraseña
    │   ├── DialogoCambiarPassword.kt
    │   └── PerfilViewModel.kt
    ├── admin/
    │   ├── AdminUsuariosScreen.kt    ← usuarios, roles y contraseña temporal (RF-14)
    │   └── AdminUsuariosViewModel.kt
    └── theme/                   ← colores, letras y estilos comunes
        ├── FormaGlobo.kt        ← forma de globo y BotonGlobo ("Volver a la lista")
        └── FondoFoto.kt         ← fondo con foto de los Uros (bienvenida)

res/drawable-nodpi/fondo_puno.jpg ← foto de los Uros: W. Bulach, Wikimedia Commons, CC BY-SA 4.0
```

## Búsqueda y filtros (RF-04, CA-02)

`Pantalla (escribe o toca un chip) → ViewModel (actualiza FiltrosLugares) → filtrarLugares() → Exito → Pantalla`

- El texto se busca en nombre, descripción, categoría y distrito, sin importar tildes ni mayúsculas.
- Un lugar aparece solo si cumple **todos** los filtros: texto, tipo y categoría.
- Al cambiar el tipo se quita la categoría elegida, porque cada tipo tiene las suyas.
- Por ahora se filtra en el celular sobre la lista ya cargada.
- Pruebas: `app/app/src/test/java/com/waya/app/FiltrosLugaresTest.kt`.

## Ubicación del usuario (RF-05, RF-06, RNF-05, CA-03)

- El permiso **no** se pide al abrir la app. Se pide cuando el usuario toca **"Mostrar mi ubicación"**
  en el Mapa, y antes se le explica para qué sirve.
- Si lo concede: punto azul y botón de Google para centrar el mapa en su posición.
- Si lo niega: aviso con cómo activarlo después; el mapa sigue funcionando.
- La app **no guarda ni envía** la ubicación del usuario.

## Ruta de un itinerario

**Ruta óptima en el mapa (Routes API)**, igual que el ejemplo del ingeniero (`Sample_Maps_Routes`):

1. `RutaItinerarioViewModel` pide a `RutaRepository` la ruta de los lugares del itinerario.
2. `RutaRepository` llama a `POST https://routes.googleapis.com/directions/v2:computeRoutes`
   (`RoutesApi.kt`) con el primer lugar como salida, el último como llegada y los del medio como
   paradas, con `optimizeWaypointOrder = true`: Google elige el orden que recorre menos.
3. Google devuelve la línea codificada (`encodedPolyline`), la distancia, el tiempo y el nuevo orden
   de las paradas. `PolyUtil.decode()` (android-maps-utils) convierte la línea en puntos y
   `RutaItinerarioScreen` la dibuja con `Polyline` sobre el `GoogleMap`.
4. **"Usar este orden"** guarda en el itinerario el orden que propuso Google (RF-08).

- La key es la misma `MAPS_API_KEY`; Hilt la entrega con `@Named("mapsKey")` desde `BuildConfig`.
- `ClienteRoutes.kt` envía `X-Android-Package` y `X-Android-Cert` (SHA-1), para que funcione con
  una key restringida a la app.
- **Tres niveles** para que nunca falle (`RutaRepository.rutaOptima()`):
  1. Google Routes API, si hay key.
  2. **OSRM** (`OsrmApi.kt`, servicio `trip` de OpenStreetMap): gratis, sin key; devuelve la línea
     en el mismo formato que Google, la distancia, el tiempo y el orden (`waypoint_index`).
  3. **En el teléfono** (sin internet): `ordenOptimoLocal()` prueba todos los órdenes de las paradas
     del medio (hasta 8) con Haversine y se queda con el más corto; se dibuja con línea punteada.
  La pantalla muestra quién calculó la ruta (`FuenteRuta`).
- "Ver en Google Maps" (`enlaceRuta()`) sigue como alternativa extra.
- `textoDuracion()`, `ordenarSegunGoogle()`, `ordenarSegunOsrm()`, `ordenOptimoLocal()` y
  `keyConfigurada()` se prueban en `RutaOptimaTest`.

## Mapa (RF-05), igual que el ejemplo del ingeniero

Basado en el ejemplo `github.com/mighel15/Sample_Maps_Routes` que mandó el Ing. Aceituno (13/12/2026).

- Librerías: `maps-compose` y `play-services-maps`. El ejemplo usa Kotlin 2.4.20 y Java 17, y Waya también.
- La **key de Google Maps** va en `app/local.properties` como `MAPS_API_KEY=tu_key`. Ese archivo
  **no se sube a GitHub**. El plugin `secrets-gradle-plugin` la lee y la pone en el `AndroidManifest.xml`.
- Si alguien no tiene key, se usa `app/local.defaults.properties` (`DEFAULT_API_KEY`) y la app
  muestra **OpenStreetMap** con osmdroid (`ui/comun/MapaOsm.kt`, `usarGoogleMaps`): marcadores,
  "mi ubicación" con permiso y la ruta. Los mapas vistos quedan guardados para usarlos sin red.
- La key se crea en Google Cloud con **Maps SDK for Android** y **Routes API** activadas.
- `Mapa → toca un marcador → toca su nombre → Detalle`.

## Navegación (RNF-01: navegación consistente)

Se usa **Navigation Compose**. Cada pantalla tiene una ruta (`Rutas.kt`) y `WayaApp.kt` decide
qué pantalla se dibuja en cada ruta. La barra inferior tiene 4 pestañas:

| Pestaña | Contenido | Módulo del PDF |
|---|---|---|
| Inicio | Bienvenida → Lista de lugares → Detalle | Módulos 2 y 3 (RF-02, RF-03) |
| Mapa | Mapa de Google con los lugares → Detalle | Módulo 4 (RF-05) |
| Itinerarios | Mis itinerarios → Detalle del itinerario → Detalle del lugar | Módulo 5 (RF-07, RF-08) |
| Perfil | Iniciar sesión / Crear cuenta, o Mis favoritos + Cerrar sesión | Módulo 1 (RF-01, RF-09) |

Al cambiar de pestaña se guarda en qué pantalla quedó cada una, y el botón atrás del celular
retrocede: detalle → lista → bienvenida.

## Tecnologías del PDF y su estado

| Tecnología (PDF §9) | Uso | Estado |
|---|---|---|
| Kotlin + Jetpack Compose | UI declarativa y navegación (Navigation Compose) | ✅ |
| MVVM | ViewModel + UiState + repositorio | ✅ desde la bienvenida |
| Hilt | Inyección de dependencias | ✅ `@HiltAndroidApp`, `@HiltViewModel`, `di/ModuloDatos.kt` (Hilt 2.61 + KSP) |
| Retrofit + OkHttp | Cliente del backend | ✅ `data/remote/` (Gson para el JSON) |
| DataStore | Sesión (token y datos del usuario) | ✅ `data/local/SesionLocal.kt` |
| GPS / Location Services y mapas | Mapa con los lugares y la posición del usuario | ✅ mapa y "mi ubicación" con permiso · ✅ ruta óptima dibujada en la app (Routes API) · ✅ alternativa: abrir en Google Maps |
| Backend propio + OpenAPI | API REST con autenticación y roles | ✅ `backend/`: lugares, sesión (JWT), favoritos, itinerarios, reseñas, recomendaciones y admin, todo en Swagger |
| Base de datos | PostgreSQL con migraciones y datos de demostración | ✅ `db/` (002: `lugares`; 003: favoritos, itinerarios, reseñas, responsables y usuarios demo) |

## Pendiente respecto al PDF

- **Key de Google Maps**: Google exige activar la facturación (prepago). Mientras no esté, la app
  usa OpenStreetMap y OSRM, que no necesitan key.
- **Paginación en la app**: la API ya pagina (`?pagina=&limite=`); la app pide todo porque son 15.
- **Categorías como tabla propia**: hoy la categoría es un texto del lugar que el administrador edita.

- **Modelo de datos:** `Lugar` ya distingue **atractivo** y **negocio** (`TipoLugar`) y tiene
  recomendaciones, dirección, horario, teléfono, fecha de última actualización y la marca de
  "dato de referencia" (decisiones tomadas a partir de la investigación de la problemática).
  Faltan las **imágenes de cada lugar**, que se añadirán al conectar el backend y la base de datos
  de `db/`. Por ahora la única imagen es el fondo de la bienvenida (`fondo_puno.jpg`).
