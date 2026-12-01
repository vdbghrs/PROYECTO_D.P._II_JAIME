# Arquitectura de Waya

Basada en la sección 9 del enunciado (*ProyectoFinal.pdf*, "Arquitectura y tecnologías").

## Vista general

```
 [App Android]  ──HTTP/REST──►  [Backend propio (API)]  ──►  [Base de datos]
  Kotlin + Compose                 (pendiente)                 PostgreSQL (db/)
```

El PDF exige que la persistencia de negocio esté en el servidor: no se acepta un CRUD local sin
comunicación cliente-servidor. Por ahora la app usa **datos de prueba** a través del repositorio;
cuando exista el backend solo se cambiará la implementación del repositorio.

## Capas de la app (MVVM)

```
 UI (Compose)          ViewModel                 Repositorio              Fuente de datos
 BienvenidaScreen ──►  BienvenidaViewModel  ──►  LugarRepository   ──►   lugaresDePrueba (hoy)
   dibuja el estado      guarda el estado         única puerta a          Retrofit + backend (después)
                         (UiState)                los datos
```

| Capa | Qué hace | Regla |
|---|---|---|
| **UI** (`ui/<pantalla>/...Screen.kt`) | Dibuja la pantalla según el estado. | No pide datos directamente; solo lee `uiState` y avisa eventos (por ejemplo, "Reintentar"). |
| **ViewModel** (`ui/<pantalla>/...ViewModel.kt`) | Pide datos al repositorio y expone el estado como `StateFlow`. | No conoce Compose ni de dónde vienen los datos. |
| **Repositorio** (`data/repository/`) | Entrega los datos a los ViewModel. | Es una *interface*: hoy `LugarRepositoryPrueba`, luego una versión con Retrofit. |
| **Modelo** (`data/model/`) | Clases de datos (`Lugar`). | Solo datos, sin lógica de pantalla. |
| **Fuente local** (`data/local/`) | Datos de prueba, marcados como tales (PDF, sección 2). | Se reemplaza por el backend. |

## Estados de pantalla (RF-15)

Cada pantalla tiene un `UiState` con los cuatro estados que pide el PDF:
`Cargando`, `Vacio`, `Exito` y `Error` (este último con botón **Reintentar**, CA-09).

## Estructura de carpetas

```
com.waya.app
├── MainActivity.kt              ← solo aplica el tema y abre la primera pantalla
├── data
│   ├── model/Lugar.kt
│   ├── local/LugaresDePrueba.kt
│   └── repository/LugarRepository.kt
└── ui
    ├── bienvenida/
    │   ├── BienvenidaScreen.kt
    │   └── BienvenidaViewModel.kt
    ├── lugares/
    │   ├── LugaresScreen.kt     ← lista de lugares en tarjetas (RF-02)
    │   └── LugaresViewModel.kt
    ├── detalle/
    │   ├── DetalleScreen.kt     ← ficha completa de un lugar (RF-02, RF-03)
    │   └── DetalleViewModel.kt
    └── theme/
```

## Tecnologías del PDF y su estado

| Tecnología (PDF §9) | Uso | Estado |
|---|---|---|
| Kotlin + Jetpack Compose | UI declarativa | ✅ |
| MVVM | ViewModel + UiState + repositorio | ✅ desde la bienvenida |
| Hilt | Inyección de dependencias | ⏳ Por ahora el ViewModel crea `LugarRepositoryPrueba` como valor por defecto; Hilt lo reemplazará. |
| Retrofit + OkHttp | Cliente del backend | ⏳ |
| DataStore | Preferencias y sesión no sensible | ⏳ |
| GPS / Location Services y mapas | Ubicación con permiso en contexto | ⏳ |
| Backend propio + OpenAPI | API REST con autenticación y roles | ⏳ |
| Base de datos | PostgreSQL con migraciones y datos de demostración | ✅ esquema en `db/` |

## Pendiente respecto al PDF

- **Modelo de datos:** `Lugar` ya distingue **atractivo** y **negocio** (`TipoLugar`) y tiene
  recomendaciones, dirección, horario, teléfono, fecha de última actualización y la marca de
  "dato de referencia" (decisiones tomadas a partir de la investigación de la problemática).
  Faltan **imágenes**, que se añadirán al conectar el backend y la base de datos de `db/`.
