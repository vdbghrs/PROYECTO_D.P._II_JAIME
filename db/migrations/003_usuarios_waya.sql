-- Paso 10: tablas para lo que hace el usuario con cuenta.
-- Usan la tabla "lugares" (id entero) y la tabla "users" del esquema inicial (id uuid).
--   favoritos            RF-09
--   itinerarios          RF-07
--   itinerario_lugares   RF-08 (lugares del itinerario y su orden)
--   resenas              RF-10, RF-11
--   lugar_responsables   RF-13 (qué usuario administra qué negocio)

BEGIN;

CREATE TABLE favoritos (
    user_id    uuid    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lugar_id   integer NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    creado_en  timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, lugar_id)          -- un lugar no se repite en los favoritos
);

CREATE TABLE itinerarios (
    id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id        uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    titulo         text NOT NULL,
    fecha          date,
    creado_en      timestamptz NOT NULL DEFAULT now(),
    actualizado_en timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT itinerarios_titulo_no_vacio CHECK (length(trim(titulo)) > 0)
);
CREATE INDEX itinerarios_user_idx ON itinerarios (user_id);

CREATE TABLE itinerario_lugares (
    itinerario_id integer NOT NULL REFERENCES itinerarios(id) ON DELETE CASCADE,
    lugar_id      integer NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    orden         integer NOT NULL,
    PRIMARY KEY (itinerario_id, lugar_id),   -- un lugar va una sola vez por itinerario
    CONSTRAINT itinerario_lugares_orden_positivo CHECK (orden > 0)
);

CREATE TABLE resenas (
    id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id        uuid    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lugar_id       integer NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    puntuacion     smallint NOT NULL,
    comentario     text NOT NULL,
    estado         text NOT NULL DEFAULT 'publicada',
    creado_en      timestamptz NOT NULL DEFAULT now(),
    actualizado_en timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT resenas_puntuacion_rango CHECK (puntuacion BETWEEN 1 AND 5),
    CONSTRAINT resenas_comentario_largo CHECK (length(trim(comentario)) BETWEEN 3 AND 500),
    CONSTRAINT resenas_estado_valido CHECK (estado IN ('publicada', 'oculta')),
    -- Regla: una reseña por usuario y lugar (si vuelve a opinar, se edita la suya)
    CONSTRAINT resenas_una_por_usuario UNIQUE (user_id, lugar_id)
);
CREATE INDEX resenas_lugar_idx ON resenas (lugar_id, estado);

CREATE TABLE lugar_responsables (
    user_id  uuid    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lugar_id integer NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, lugar_id)
);

INSERT INTO schema_migrations (version) VALUES ('003_usuarios_waya');

COMMIT;
