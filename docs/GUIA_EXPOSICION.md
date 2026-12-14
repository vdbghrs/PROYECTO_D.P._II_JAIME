# Guía para la exposición (Grupo 07 · 15/12/2026)

## 0. Antes de entrar (checklist)

1. PostgreSQL encendido (servicio `postgresql-16`).
2. Backend: `cd backend` → `npm start`. Abrir `http://localhost:3000/api-docs` en el navegador.
3. Emulador encendido → `adb reverse tcp:3000 tcp:3000`.
4. Android Studio abierto en `app/`, con la app instalada (▶️ Run).
5. (Si ya tienen la key) `MAPS_API_KEY` en `app/local.properties` para usar Google. Sin key la app
   usa OpenStreetMap. **Con internet, abrir antes el Mapa y una ruta** para que las calles de Puno
   queden guardadas por si falla la red en el aula.
6. Tener a mano: `turista@waya.pe`, `negocio@waya.pe`, `admin@waya.pe` (contraseña `Demo1234`).

## 1. Guion de la demo (unos 5 minutos)

| # | Qué mostrar | Requisito del PDF |
|---|---|---|
| 1 | Inicio: "15 lugares", recomendados | RF-02, RF-12 |
| 2 | Explorar → buscar "amantani" sin tilde → filtro "Negocio" → Limpiar | RF-04, CA-02 |
| 3 | Abrir un negocio: dirección, horario, teléfono, "Dato de referencia" | RF-03, CA-01 |
| 4 | Perfil → login con contraseña mala (mensaje rojo) → login bien | RF-01 |
| 5 | Abrir Uros → ♥ favorito → Perfil muestra el favorito | RF-09, CA-05 |
| 6 | Itinerarios → Nuevo → agregar 2 lugares desde la ficha → ▲▼ cambiar orden → cerrar la app y volver a abrir: el orden sigue | RF-07, RF-08, CA-04 |
| 6b | Itinerario con 3 o más lugares en mal orden → **Ruta óptima en el mapa**: línea azul por las calles, distancia, tiempo y quién la calculó → **Usar este orden** | RF-08, módulo 4 |
| 6c | (Si preguntan por fallas) apagar el wifi del teléfono → **Ruta óptima**: línea punteada calculada en el teléfono. La app nunca se queda sin respuesta | RNF-06 |
| 7 | Reseña de 5★ → cambia el promedio; reseña sin estrellas → mensaje de error | RF-10, RF-11, CA-06 |
| 8 | Mapa → Mostrar mi ubicación → explicar → "No permitir" → aviso, el mapa sigue | RF-05, RF-06, CA-03 |
| 9 | Apagar el backend (Ctrl+C) → Reintentar → error sin cerrarse → encender → Reintentar | RF-15, CA-09 |
| 10 | Perfil → login `negocio@waya.pe` → **Mis negocios** → Editar horario → Guardar. Abrir Uros: **no** sale "Editar" | RF-13, CA-07 |
| 11 | Login `admin@waya.pe` → **Administrar usuarios** (cambiar rol) → abrir Uros → **Ocultar reseña**: el promedio cambia | RF-14, CA-08 |
| 12 | Swagger (`/api-docs`): con el token del turista, `PUT /lugares/6` → **403** (el servidor decide, no la app) | CA-07 |

## 2. Arquitectura en una frase

> "La app usa **MVVM**: la **pantalla** (Compose) solo dibuja el estado; el **ViewModel** guarda el
> estado y pide datos al **repositorio**; el repositorio llama al **backend** con **Retrofit**; el
> backend (Node + Express) valida el **token JWT** y consulta **PostgreSQL**."

```
Screen ──► ViewModel ──► Repository ──► Retrofit ──HTTP──► Express (routes → controllers) ──► PostgreSQL
  ▲            │ StateFlow<UiState>
  └────────────┘
```

## 3. Preguntas técnicas probables y respuestas

### App (Kotlin / Compose)

**¿Qué es MVVM y dónde se ve en el código?**
Separa pantalla, estado y datos. Ejemplo: `ui/perfil/PerfilScreen.kt` (dibuja),
`ui/perfil/PerfilViewModel.kt` (estado y lógica), `data/repository/SesionRepository.kt` (datos).

**¿Qué es un `UiState` y por qué es `sealed`?**
Representa en qué situación está la pantalla: `Cargando`, `Vacio`, `Exito` o `Error` (RF-15).
`sealed` obliga a que el `when` cubra todos los casos; si falta uno, no compila.
Ver `ui/itinerarios/ItinerariosViewModel.kt`.

**¿Qué es `StateFlow` y `collectAsStateWithLifecycle`?**
`StateFlow` es un valor que avisa cuando cambia. La pantalla lo "escucha" con
`collectAsStateWithLifecycle()` y se vuelve a dibujar sola. Solo escucha mientras la pantalla está visible.

**¿Qué es `viewModelScope.launch`?**
Lanza una corrutina (tarea en segundo plano) para llamar al backend sin congelar la pantalla.
Se cancela sola si se cierra la pantalla.

**¿Por qué las funciones de `WayaApi` son `suspend`?**
Porque esperan la respuesta de la red. `suspend` deja esperar sin bloquear el hilo principal.

**¿Cómo llega el token a cada petición?**
En `data/remote/ClienteApi.kt` hay un **interceptor** de OkHttp que agrega
`Authorization: Bearer <token>` a todas las peticiones si hay sesión. Así ninguna pantalla tiene
que acordarse de mandarlo.

**¿Dónde se guarda la sesión y por qué no se pierde al cerrar la app?**
En **DataStore** (`data/local/SesionLocal.kt`), un archivo pequeño dentro del teléfono. Al abrir la
app, `WayaAplicacion` lo lee y restaura la sesión (`SesionRepository.restaurar()`).

**¿Cómo calculan la ruta óptima?**
Igual que el ejemplo del ingeniero: `RutaRepository` llama a la **Routes API**
(`directions/v2:computeRoutes`) con salida, llegada y paradas, y `optimizeWaypointOrder = true`.
Google devuelve la línea codificada, que `PolyUtil.decode()` convierte en puntos, y se dibuja con
`Polyline`. También devuelve el nuevo orden de las paradas, y "Usar este orden" lo guarda en el
itinerario. La key se lee de `local.properties` (`MAPS_API_KEY`) y nunca se sube a GitHub.

**¿Qué pasa si no hay key o falla Google? (3 niveles)**
El PDF dice "SDK o proveedor de mapas elegido por el equipo; documentar clave, límites y
alternativa de demostración". `RutaRepository` prueba en orden:
1. **Google Routes API** si hay key (como el ejemplo del ingeniero).
2. **OSRM** (OpenStreetMap): gratis y sin key; servidor público para uso ligero.
3. **En el teléfono**, sin internet: prueba todos los órdenes de las paradas (`ordenOptimoLocal`) con
   la fórmula de Haversine y dibuja líneas rectas punteadas.
El mapa también: Google con key, **OpenStreetMap (osmdroid)** sin key (`ui/comun/MapaOsm.kt`).
Debajo de la ruta se muestra quién la calculó. Así la demo nunca falla (RNF-06).

**¿Se envía la ubicación del usuario a OSRM?**
No. Solo se envían las coordenadas de los lugares turísticos del itinerario (RNF-05).

**¿Qué es Hilt y cómo lo usan?**
Inyección de dependencias: Hilt crea los objetos y se los entrega a quien los necesita.
`@HiltAndroidApp` en `WayaAplicacion`, `@AndroidEntryPoint` en `MainActivity`, `@HiltViewModel` +
`@Inject constructor(...)` en cada ViewModel, y `hiltViewModel()` en cada pantalla.
`di/ModuloDatos.kt` le enseña a crear Retrofit (`WayaApi`) y DataStore (`SesionLocal`), y que
`LugarRepository` es la versión remota. `SesionRepository` es `@Singleton`: una sola sesión.

**¿Para qué sirve eso?**
Las pantallas y ViewModel no dependen de cómo se crean los datos. Para usar datos de prueba sin
backend se cambia una sola línea en `ModuloRepositorios` (`@Binds`).

**¿Cómo funciona la navegación?**
Navigation Compose: cada pantalla tiene una ruta (`ui/navegacion/Rutas.kt`) y `WayaApp.kt` define
qué pantalla va en cada ruta. El detalle recibe el id en la ruta: `detalle/{lugarId}`.

**¿Cómo se pide el permiso de ubicación?**
En `ui/mapa/MapaScreen.kt`, con `rememberLauncherForActivityResult(RequestMultiplePermissions())`.
Solo se pide al tocar "Mostrar mi ubicación", después de explicar para qué (RNF-05).

**¿Cómo cambian el orden del itinerario?**
`moverEnLista()` (en `ItinerarioDetalleViewModel.kt`) arma la lista nueva y el ViewModel la manda
a `PUT /api/itinerarios/{id}/orden`. El backend guarda el orden 1, 2, 3... en `itinerario_lugares`.

**¿Dónde validan los formularios?**
En la app, `ui/comun/Validaciones.kt` (con pruebas en `ValidacionesTest.kt`), y otra vez en el
backend (`backend/src/utils/validar.js`). Nunca hay que confiar solo en la app (RNF-09).

### Backend y base de datos

**¿Cómo está organizado el backend?**
Como el ejemplo MiBolsillo-API del ingeniero: `routes/` (qué URL va a qué función),
`controllers/` (lógica y SQL), `middlewares/auth.js` (revisa el token y el rol), `docs/openapi.yaml` (Swagger).

**¿Cómo se guardan las contraseñas?**
Con **bcrypt** (`auth.controller.js`): se guarda un hash, nunca la contraseña. Al hacer login se
compara con `bcrypt.compare`.

**¿Qué es JWT?**
Un token firmado con `JWT_SECRET` que dice quién es el usuario y su rol. Si alguien lo modifica,
la firma ya no coincide y el backend responde **401**. Dura 7 días.

**¿Cómo evitan que alguien borre el itinerario de otro (CA-07)?**
El dueño sale del **token**, no de lo que manda la app. `verificarDueno()` en
`itinerarios.controller.js` compara `user_id` del itinerario con `req.usuario.id` → si no es suyo, **403**.

**¿Diferencia entre 401 y 403?**
401: no hay sesión o el token no es válido. 403: hay sesión, pero no tiene permiso para eso.

**¿Cómo evitan la inyección SQL?**
Con consultas con parámetros (`$1`, `$2`). El texto del usuario nunca se pega dentro del SQL.

**¿Cómo se calcula el promedio de reseñas (RF-11)?**
En el backend: `AVG(puntuacion)` solo de las reseñas `publicada` (`resenas.controller.js`).

**¿Cuál es la regla de reseñas (RF-10)?**
Una por usuario y lugar (`UNIQUE (user_id, lugar_id)`), de 1 a 5 estrellas y comentario de 3 a 500
letras. Si opina de nuevo se actualiza la suya (`ON CONFLICT ... DO UPDATE`).

**¿Cómo funcionan las recomendaciones (RF-12)?**
Reglas en `recomendaciones.controller.js`: con favoritos, lugares de las mismas categorías que aún
no son favoritos; si no, los mejor valorados. Ordena por promedio de reseñas o, si no tiene, por la
calificación de referencia.

**¿Qué roles hay?**
`registered_user`, `business_manager` (edita solo su negocio, tabla `lugar_responsables`) y
`administrator` (modera reseñas, cambia roles, restablece contraseñas y mantiene el catálogo:
nombre y categoría). `requerirRol()` en `middlewares/auth.js`.

**¿Cómo sabe la app si muestra el botón "Editar"?**
`DetalleViewModel` pide `GET /auth/negocios` y mira si el lugar está en la lista. Pero eso es
**solo para la interfaz**: si alguien manda el `PUT` igual, el backend revisa `lugar_responsables`
y responde **403**. El PDF lo dice: "ocultar botones no es control de acceso".

**¿Cómo funciona la recuperación de contraseña?**
"Flujo equivalente documentado" (PDF, módulo 1): el usuario la pide al administrador, que le pone
una temporal (`PUT /admin/usuarios/:id/password`), y luego el usuario la cambia en Perfil
(`PUT /auth/password`, que exige la contraseña actual). No se envían correos.

**¿Cómo calculan la distancia?**
`ui/comun/Distancia.kt`: fórmula de **Haversine** con la ubicación del teléfono y la del lugar. Solo
si ya hay permiso. Se calcula en el teléfono y **no se envía** al servidor (RNF-05). Probada en
`DistanciaYGestionTest`.

**¿Y la paginación (RNF-03)?**
`GET /api/lugares?pagina=1&limite=5` devuelve `{ pagina, limite, total, lugares }` con `LIMIT` y
`OFFSET`. Sin parámetros devuelve todos (la app usa eso porque son 15).

**¿Qué tablas nuevas hay?**
`db/migrations/003_usuarios_waya.sql`: `favoritos`, `itinerarios`, `itinerario_lugares`, `resenas`
y `lugar_responsables`. Usan `users` y `roles` del esquema inicial.

## 4. Cambios en vivo para practicar (el ingeniero podría pedir algo así)

1. **Cambiar el texto de un botón**: en `ui/perfil/PerfilScreen.kt`, `"Entrar"` → `"Ingresar"`. ▶️ Run.
2. **Mostrar la fecha del itinerario de otra forma**: en `ItinerariosScreen.kt`, cambiar
   `itinerario.fecha ?: "Sin fecha"` por `"Fecha: ${itinerario.fecha ?: "-"}"`.
3. **Cambiar la regla de la contraseña a 8 caracteres**: en `ui/comun/Validaciones.kt`
   (`password.length < 6`) **y** en `backend/src/controllers/auth.controller.js`. Explicar por qué
   se cambia en los dos lados (RNF-09).
4. **Recomendar 3 lugares en vez de 5**: `LIMIT 5` → `LIMIT 3` en `recomendaciones.controller.js`
   (en las dos consultas). Reiniciar el backend.
5. **Agregar un lugar nuevo**: un `INSERT` en la tabla `lugares` (copiar una fila de
   `db/seeds/002_lugares_waya.sql` con id 16). Reintentar en la app: "16 lugares".
6. **Agregar un campo a la ficha**: agregar `precioReferencial: String? = null` a `Lugar` y mostrarlo
   en `DetalleScreen.kt` con `Dato(...)`, igual que `horario`.
7. **Nuevo endpoint**: `GET /api/lugares/:id/favoritos/total` que cuente cuántos usuarios lo
   guardaron. Ruta en `lugares.routes.js` + función en un controller + documentarlo en `openapi.yaml`.
8. **Cambiar el ícono de una pestaña**: en `ui/navegacion/Rutas.kt`.
9. **Usar datos de prueba sin backend (Hilt)**: en `di/ModuloDatos.kt`, cambiar
   `remoto: LugarRepositoryRemoto` por `prueba: LugarRepositoryPrueba` y agregar `@Inject constructor()`
   a `LugarRepositoryPrueba`. La lista sale sin backend (favoritos e itinerarios siguen necesitándolo).

10. **Que el responsable también edite el nombre**: en `lugares.controller.js` mover `'nombre'` de
    `CAMPOS_SOLO_ADMIN` a `CAMPOS_EDITABLES`, y en `DialogoEditarLugar.kt` sacar el campo Nombre del
    `if (esAdmin)`.
11. **Cambiar el texto de la distancia**: en `ui/comun/Distancia.kt`, `"A ... de ti"` →
    `"Estás a ..."` (y ajustar `DistanciaYGestionTest`).

## 5. Reparto sugerido

| Integrante | Parte que explica |
|---|---|
| Elfer Jaime | Arquitectura MVVM, navegación, sesión (DataStore + token) |
| Vanesa May | Pantallas: lugares, búsqueda/filtros, detalle, reseñas, mapa y permiso |
| Marconi Melvin | Backend: rutas, JWT, bcrypt, roles, base de datos y Swagger |

Cada uno debería poder responder también lo básico de las otras partes.
