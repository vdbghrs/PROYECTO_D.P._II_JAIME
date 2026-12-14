# PROYECTO_D.P._II_JAIME
APP MOVIL DE EL CURSO DE DESARROLLO DE PLATAFORMAS 2

LUGARES TURISTICOS EXPLORADOS Y VISUALIZADOS EN PUNO

**Waya** (ExplorePuno) es una app Android para descubrir atractivos y negocios turísticos de Puno:
lista con búsqueda y filtros, mapa, favoritos, itinerarios ordenados, reseñas y recomendaciones.
Grupo 07 · Desarrollo de Plataformas II · UNA Puno.

| Parte | Carpeta | Tecnología |
|---|---|---|
| App Android | `app/` | Kotlin, Jetpack Compose, MVVM, Retrofit, DataStore, Google Maps |
| Backend (API REST) | `backend/` | Node.js, Express, JWT, bcrypt, Swagger |
| Base de datos | `db/` | PostgreSQL 16 (migraciones y datos de demostración) |

Documentos: [Arquitectura](docs/ARQUITECTURA.md) · [Manual de usuario](docs/MANUAL_DE_USUARIO.md) ·
[Bitácora](docs/BITACORA.md) · [Backend y endpoints](backend/README.md)

## Cómo ejecutar todo (paso a paso)

Requisitos: **PostgreSQL 16**, **Node.js 20 o más**, **Android Studio** con un emulador
(se probó en un Pixel 8 con Android 17; la app pide Android 7.0 o más, `minSdk 24`).

**1. Base de datos** (una sola vez). Con PostgreSQL instalado (en Windows `psql` está en
`C:\Program Files\PostgreSQL\16\bin\`), desde la raíz del repositorio:

```bash
psql -U postgres -h localhost -c "CREATE ROLE explorepuno LOGIN PASSWORD 'local_demo_only';"
psql -U postgres -h localhost -c "CREATE DATABASE explorepuno OWNER explorepuno;"
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/001_initial_schema.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/001_demo_data.sql
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/002_lugares_waya.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/002_lugares_waya.sql
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/003_usuarios_waya.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/003_usuarios_demo.sql
```

(Con Docker también se puede: ver "Base de datos local" más abajo.)

**2. Backend**

```bash
cd backend
npm install
cp .env.example .env      # y cambiar JWT_SECRET por un texto largo propio
npm start                 # http://localhost:3000  ·  Swagger: http://localhost:3000/api-docs
npm test                  # (en otra terminal) 8 pruebas de la API
```

**3. App**

1. Abrir la carpeta `app/` en Android Studio.
2. (Opcional) en `app/local.properties` agregar `MAPS_API_KEY=tu_key` para usar Google Maps.
   La key se crea en Google Cloud con *Maps SDK for Android* y *Routes API*. **Sin key la app usa
   OpenStreetMap** (mapa y ruta gratis, sin key), así que todo funciona igual.
3. Encender el emulador y, **cada vez que se enciende**, ejecutar:
   `adb reverse tcp:3000 tcp:3000` (conecta `localhost:3000` del emulador con la computadora).
4. Botón ▶️ Run.

**Usuarios de prueba** (contraseña `Demo1234`): `turista@waya.pe` (usuario),
`negocio@waya.pe` (responsable del "Demo: Restaurante Altiplano"), `admin@waya.pe` (administrador).

Pruebas de la app: en Android Studio, clic derecho en `app/src/test` → *Run tests*
(o `gradlew testDebugUnitTest`).

## ExplorePuno: base de datos local

El esquema usa PostgreSQL 16 y se puede levantar también con Docker Compose. PostgreSQL ofrece claves foráneas, restricciones e índices para las relaciones del catálogo turístico; Compose permite ejecutar la base local sin instalar un servidor ni acoplarla a una futura aplicación Android.

### Requisitos

- Docker Desktop con Docker Compose v2 (solo si se usa Docker; si no, ver "Cómo ejecutar todo").

### Crear e iniciar

Desde la raíz del repositorio:

```powershell
docker compose up -d db
```

La base queda disponible en `localhost:5432`, con base y usuario `explorepuno`. La contraseña `local_demo_only` es únicamente una credencial local de demostración, no es una clave de producción ni debe reutilizarse fuera del entorno local.

### Aplicar el esquema y poblar datos de prueba

```powershell
Get-Content -Raw db/migrations/001_initial_schema.sql | docker compose exec -T db psql -U explorepuno -d explorepuno
Get-Content -Raw db/seeds/001_demo_data.sql | docker compose exec -T db psql -U explorepuno -d explorepuno
```

Las migraciones SQL versionadas viven en `db/migrations/`; cada archivo registra su versión en `schema_migrations`. Las semillas están separadas en `db/seeds/` y se pueden volver a aplicar sin duplicar los registros de demostración. Los datos de muestra llevan el prefijo `Demo:` o `demo-` y no deben tratarse como información verificada. Esta primera migración se aplica una sola vez a una base nueva.

### Conexión y ciclo local

```text
Host: localhost
Puerto: 5432
Base: explorepuno
Usuario: explorepuno
Contraseña local de demostración: local_demo_only
```

Para detener el contenedor y conservar la base: `docker compose stop db`. Para iniciarlo de nuevo: `docker compose start db`. Para eliminar también el volumen y todos los datos locales: `docker compose down -v`.

### Modelo y límites

- `users`, `user_profiles`, `roles`, `permissions`, `role_permissions` y `user_roles` separan identidad, perfil y autorización. El visitante es acceso público sin cuenta persistida; `registered_user`, `business_manager` y `administrator` son roles de usuarios registrados.
- `attractions`, `businesses` y `categories`, con tablas puente para clasificación. Los responsables se asignan por `business_managers`.
- `itineraries` e `itinerary_stops` guardan fecha, orden único y exactamente un destino (atractivo o negocio) por parada.
- `favorites`, `reviews` y `content_reports` soportan destinos de ambos tipos con restricciones que exigen un único destino. Las reseñas permiten una por usuario y destino y tienen estado de moderación.
- Se incluyen rangos de coordenadas para fichas de lugares. No existe campo para ubicación personal de usuarios.

- La app usa la tabla `lugares` (migración 002) y, desde la migración 003, `favoritos`, `itinerarios`, `itinerario_lugares`, `resenas` y `lugar_responsables`, junto con `users` y `roles` de este esquema.

El SQL está en `db/` y la lógica del servidor en `backend/` (capa separada, como pide el PDF).

NOTA: EDITADO POR JAIME, MELVIN Y VANESA 