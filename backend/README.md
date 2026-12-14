# Waya: backend (Node.js + Express + PostgreSQL)

API REST de la app Waya. Sigue la misma estructura que el ejemplo del Ing. Aceituno
(`github.com/mighel15/MiBolsillo-API`), pero con PostgreSQL en vez de MySQL.

## Estructura

```
src/
  server.js                        punto de entrada (Express + Swagger)
  config/db.js                     pool de conexiones a PostgreSQL
  routes/lugares.routes.js         define los endpoints
  controllers/lugares.controller.js  lógica de cada endpoint (consultas SQL)
  docs/openapi.yaml                documentación OpenAPI (Swagger)
```

La base de datos está en `../db/` (migraciones y datos).

## 1. Base de datos (una sola vez)

Requiere PostgreSQL 16. En la carpeta raíz del repositorio:

```bash
psql -U postgres -h localhost -c "CREATE ROLE explorepuno LOGIN PASSWORD 'local_demo_only';"
psql -U postgres -h localhost -c "CREATE DATABASE explorepuno OWNER explorepuno;"
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/001_initial_schema.sql
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/002_lugares_waya.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/001_demo_data.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/002_lugares_waya.sql
```

En Windows, `psql` está en `C:\Program Files\PostgreSQL\16\bin\`.

## 2. Backend

```bash
cd backend
npm install
cp .env.example .env     # datos de conexión a PostgreSQL
npm start                # o "npm run dev" para que se reinicie al guardar
```

Queda en `http://localhost:3000`. Documentación interactiva (Swagger): `http://localhost:3000/api-docs`

## 3. Conectar la app (emulador o celular por USB)

Android 17 no deja que las apps entren a la red local (`10.0.2.2`), así que la app usa
`localhost:3000` y se conecta a la computadora con:

```bash
adb reverse tcp:3000 tcp:3000
```

Hay que repetirlo **cada vez que se abre el emulador** (o se conecta el celular), antes de abrir la app.
Si se olvida, la app muestra "No se pudieron cargar los lugares" con el botón **Reintentar**.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/health` | Comprueba que el servidor responde |
| GET | `/api/lugares` | Lista los 15 lugares |
| GET | `/api/lugares/:id` | Un lugar (404 si no existe, 400 si el id no es válido) |
