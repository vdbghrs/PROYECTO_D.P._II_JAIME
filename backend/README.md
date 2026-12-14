# Waya: backend (Node.js + Express + PostgreSQL)

API REST de la app Waya. Sigue la misma estructura que el ejemplo del Ing. Aceituno
(`github.com/mighel15/MiBolsillo-API`), pero con PostgreSQL en vez de MySQL.

## Estructura

```
src/
  server.js                        punto de entrada (Express + Swagger)
  config/db.js                     pool de conexiones a PostgreSQL
  middlewares/auth.js              revisa el token (sesión) y el rol
  utils/validar.js                 validaciones de datos (RNF-09)
  routes/*.routes.js               definen los endpoints de cada módulo
  controllers/*.controller.js      lógica de cada endpoint (consultas SQL)
    lugares          RF-02, RF-03, RF-13
    auth             RF-01 (registro, login, perfil)
    favoritos        RF-09
    itinerarios      RF-07, RF-08
    resenas          RF-10, RF-11 (promedio) y moderación (CA-08)
    recomendaciones  RF-12
    admin            RF-14 (usuarios y roles)
  docs/openapi.yaml                documentación OpenAPI (Swagger)
pruebas/api.test.js                pruebas de la API (npm test)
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
psql -U explorepuno -h localhost -d explorepuno -f db/migrations/003_usuarios_waya.sql
psql -U explorepuno -h localhost -d explorepuno -f db/seeds/003_usuarios_demo.sql
```

Usuarios de demostración (contraseña **Demo1234**):

| Correo | Rol |
|---|---|
| `turista@waya.pe` | Usuario registrado |
| `negocio@waya.pe` | Responsable del "Demo: Restaurante Altiplano" |
| `admin@waya.pe` | Administrador |

En Windows, `psql` está en `C:\Program Files\PostgreSQL\16\bin\`.

## 2. Backend

```bash
cd backend
npm install
cp .env.example .env     # datos de conexión a PostgreSQL y JWT_SECRET
npm start                # o "npm run dev" para que se reinicie al guardar
```

En `.env` hay que poner un `JWT_SECRET` propio (la clave que firma los tokens de sesión).
Sin él, el servidor no arranca.

Pruebas (con el servidor encendido, en otra terminal):

```bash
npm test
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
| GET | `/api/lugares` | Lista los 15 lugares. Con `?pagina=1&limite=5` devuelve una página: `{ pagina, limite, total, lugares }` |
| GET | `/api/lugares/:id` | Un lugar (404 si no existe, 400 si el id no es válido) |
| PUT | `/api/lugares/:id` | 🔒 Editar un lugar (su responsable o el administrador; nombre y categoría solo el administrador) |
| GET | `/api/lugares/:id/resenas` | Promedio y reseñas del lugar |
| POST | `/api/lugares/:id/resenas` | 🔒 Crear o editar mi reseña (1 a 5 estrellas) |
| DELETE | `/api/resenas/:id` | 🔒 Eliminar mi reseña (o el administrador) |
| PATCH | `/api/resenas/:id/estado` | 🔒 Administrador: ocultar o publicar una reseña |
| POST | `/api/auth/registro` | Crear cuenta |
| POST | `/api/auth/login` | Iniciar sesión (devuelve el token) |
| GET | `/api/auth/perfil` | 🔒 Mis datos |
| PUT | `/api/auth/password` | 🔒 Cambiar mi contraseña (pide la actual) |
| GET | `/api/auth/negocios` | 🔒 Negocios que puedo editar |
| GET | `/api/favoritos` | 🔒 Mis favoritos |
| POST / DELETE | `/api/favoritos/:lugarId` | 🔒 Guardar / quitar favorito |
| GET / POST | `/api/itinerarios` | 🔒 Mis itinerarios / crear uno |
| GET / PUT / DELETE | `/api/itinerarios/:id` | 🔒 Ver / editar / eliminar |
| POST | `/api/itinerarios/:id/lugares` | 🔒 Agregar un lugar al final |
| DELETE | `/api/itinerarios/:id/lugares/:lugarId` | 🔒 Quitar un lugar |
| PUT | `/api/itinerarios/:id/orden` | 🔒 Cambiar el orden |
| GET | `/api/recomendaciones` | Recomendados (con sesión usa mis favoritos) |
| GET | `/api/admin/usuarios` | 🔒 Administrador: usuarios y roles |
| PUT | `/api/admin/usuarios/:id/rol` | 🔒 Administrador: cambiar rol |
| PUT | `/api/admin/usuarios/:id/password` | 🔒 Administrador: contraseña temporal (recuperación) |

🔒 = necesita la cabecera `Authorization: Bearer <token>`. Si falta o no es válido: **401**.
Si el usuario no tiene permiso (por ejemplo, tocar el itinerario de otra persona): **403** (CA-07).

## Seguridad (RNF-04)

- Las contraseñas se guardan con **bcrypt** (hash), nunca en texto claro.
- La sesión usa **JWT** firmado con `JWT_SECRET` (dura 7 días). El secreto está en `.env`, que no se sube a GitHub.
- El dueño de un itinerario, favorito o reseña siempre sale del token, no de lo que envía la app.
- Todas las consultas SQL usan parámetros (`$1`, `$2`), así no hay inyección SQL.
