# Arquitectura de Waya

Basada en la sección 9 del enunciado (*ProyectoFinal.pdf*, "Arquitectura y tecnologías").

## Vista general

```
 [App Android]  ──HTTP/REST──►  [Backend propio (API)]  ──►  [Base de datos]
  Kotlin + Compose               Node.js + Express             PostgreSQL 16 (db/)
  Retrofit                       backend/ (Swagger)            tabla lugares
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
| **Remoto** (`data/remote/`) | `WayaApi` (endpoints) y `ClienteApi` (Retrofit). | La dirección está en `API_URL` (`app/build.gradle.kts`). |
| **Modelo** (`data/model/`) | Clases de datos (`Lugar`). | Solo datos, sin lógica de pantalla. |
| **Fuente local** (`data/local/`) | Datos de prueba, marcados como tales (PDF, sección 2). | Se reemplaza por el backend. |

## Estados de pantalla (RF-15)

Cada pantalla tiene un `UiState` con los cuatro estados que pide el PDF:
`Cargando`, `Vacio`, `Exito` y `Error` (este último con botón **Reintentar**, CA-09).

## Estructura de carpetas

```
com.waya.app
├── MainActivity.kt              ← solo aplica el tema y abre WayaApp
├── data
│   ├── model/Lugar.kt
│   ├── local/LugaresDePrueba.kt
│   ├── remote/
│   │   ├── WayaApi.kt           ← endpoints del backend (GET lugares, GET lugares/{id})
│   │   └── ClienteApi.kt        ← crea Retrofit con la dirección API_URL
│   └── repository/LugarRepository.kt
└── ui
    ├── navegacion/
    │   ├── Rutas.kt             ← dirección de cada pantalla y las 4 pestañas
    │   └── WayaApp.kt           ← barra inferior + NavHost (qué pantalla va en cada ruta)
    ├── bienvenida/
    │   ├── BienvenidaScreen.kt
    │   └── BienvenidaViewModel.kt
    ├── lugares/
    │   ├── LugaresScreen.kt     ← buscador, filtros y lista en tarjetas (RF-02, RF-04)
    │   ├── LugaresViewModel.kt  ← guarda los filtros elegidos y calcula la lista
    │   └── FiltrosLugares.kt    ← reglas de búsqueda y filtro (RF-04)
    ├── detalle/
    │   ├── DetalleScreen.kt     ← ficha completa de un lugar (RF-02, RF-03)
    │   └── DetalleViewModel.kt
    ├── mapa/
    │   ├── MapaScreen.kt        ← mapa de Google con un marcador por lugar (RF-05)
    │   └── MapaViewModel.kt     ← pide los lugares al repositorio (MapaUiState)
    ├── proximamente/
    │   └── ProximamenteScreen.kt ← pantalla temporal de Itinerarios y Perfil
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

## Mapa (RF-05), igual que el ejemplo del ingeniero

Basado en el ejemplo `github.com/mighel15/Sample_Maps_Routes` que mandó el Ing. Aceituno (13/12/2026).

- Librerías: `maps-compose` y `play-services-maps`. El ejemplo usa Kotlin 2.4.20 y Java 17, y Waya también.
- La **key de Google Maps** va en `app/local.properties` como `MAPS_API_KEY=tu_key`. Ese archivo
  **no se sube a GitHub**. El plugin `secrets-gradle-plugin` la lee y la pone en el `AndroidManifest.xml`.
- Si alguien no tiene key, se usa `app/local.defaults.properties` (`DEFAULT_API_KEY`): la app
  compila igual, pero el mapa sale en gris.
- La key se crea en Google Cloud con **Maps SDK for Android** y **Routes API** activadas.
- `Mapa → toca un marcador → toca su nombre → Detalle`.

## Navegación (RNF-01: navegación consistente)

Se usa **Navigation Compose**. Cada pantalla tiene una ruta (`Rutas.kt`) y `WayaApp.kt` decide
qué pantalla se dibuja en cada ruta. La barra inferior tiene 4 pestañas:

| Pestaña | Contenido | Módulo del PDF |
|---|---|---|
| Inicio | Bienvenida → Lista de lugares → Detalle | Módulos 2 y 3 (RF-02, RF-03) |
| Mapa | Mapa de Google con los lugares → Detalle | Módulo 4 (RF-05) |
| Itinerarios | Próximamente | Módulo 5 (RF-07, RF-08) |
| Perfil | Próximamente | Módulo 1 |

Al cambiar de pestaña se guarda en qué pantalla quedó cada una, y el botón atrás del celular
retrocede: detalle → lista → bienvenida.

## Tecnologías del PDF y su estado

| Tecnología (PDF §9) | Uso | Estado |
|---|---|---|
| Kotlin + Jetpack Compose | UI declarativa y navegación (Navigation Compose) | ✅ |
| MVVM | ViewModel + UiState + repositorio | ✅ desde la bienvenida |
| Hilt | Inyección de dependencias | ⏳ Por ahora el ViewModel crea `LugarRepositoryPrueba` como valor por defecto; Hilt lo reemplazará. |
| Retrofit + OkHttp | Cliente del backend | ✅ `data/remote/` (Gson para el JSON) |
| DataStore | Preferencias y sesión no sensible | ⏳ |
| GPS / Location Services y mapas | Mapa con los lugares (Maps Compose) | ✅ mapa · ⏳ ubicación del usuario y ruta óptima (Routes API) |
| Backend propio + OpenAPI | API REST con autenticación y roles | ✅ `backend/` con `/api/lugares` y Swagger · ⏳ autenticación y roles |
| Base de datos | PostgreSQL con migraciones y datos de demostración | ✅ `db/` (002: tabla `lugares` con los 15 lugares) |

## Pendiente respecto al PDF

- **Modelo de datos:** `Lugar` ya distingue **atractivo** y **negocio** (`TipoLugar`) y tiene
  recomendaciones, dirección, horario, teléfono, fecha de última actualización y la marca de
  "dato de referencia" (decisiones tomadas a partir de la investigación de la problemática).
  Faltan las **imágenes de cada lugar**, que se añadirán al conectar el backend y la base de datos
  de `db/`. Por ahora la única imagen es el fondo de la bienvenida (`fondo_puno.jpg`).
