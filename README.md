# PROYECTO_D.P._II_JAIME
APP MOVIL DE EL CURSO DE DESARROLLO DE PLATAFORMAS 2

LUGARES TURISTICOS EXPLORADOS Y VISUALIZADOS EN PUNO

## ExplorePuno: base de datos local

El repositorio actualmente contiene la documentación inicial del curso, sin backend ni motor de base de datos configurado. El esquema inicial usa PostgreSQL 16 y Docker Compose. PostgreSQL ofrece claves foráneas, restricciones e índices para las relaciones del catálogo turístico; Compose permite ejecutar la base local sin instalar un servidor ni acoplarla a una futura aplicación Android.

### Requisitos

- Docker Desktop con Docker Compose v2.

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

El SQL de acceso a datos está en `db/`; la lógica de backend aún no existe y debe añadirse en una capa separada cuando se defina esa parte del proyecto. El archivo `ProyectoFinal.pdf` no está presente en el repositorio revisado, así que este esquema se limita a los requisitos proporcionados en la solicitud.

NOTA: EDITADO POR JAIME, MELVIN Y VANESA 