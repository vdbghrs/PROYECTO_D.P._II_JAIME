-- Paso 9a: tabla "lugares" con los mismos campos que la clase Lugar de la app.
-- Así el backend entrega exactamente lo que la app ya sabe mostrar.
-- (Las tablas attractions y businesses del esquema inicial quedan para más adelante:
--  administración de fichas, itinerarios y reseñas.)

CREATE TABLE lugares (
    id                    integer PRIMARY KEY,
    nombre                text NOT NULL,
    tipo                  text NOT NULL,          -- 'ATRACTIVO' o 'NEGOCIO'
    descripcion           text NOT NULL,
    categoria             text NOT NULL,
    distrito              text NOT NULL,
    latitud               numeric(9,6) NOT NULL,
    longitud              numeric(9,6) NOT NULL,
    calificacion          numeric(2,1) NOT NULL,
    recomendaciones       text,                   -- solo atractivos
    direccion             text,                   -- solo negocios
    horario               text,                   -- solo negocios
    telefono              text,                   -- solo negocios
    ultima_actualizacion  date NOT NULL,
    es_dato_de_referencia boolean NOT NULL DEFAULT true,
    CONSTRAINT lugares_tipo_valido CHECK (tipo IN ('ATRACTIVO', 'NEGOCIO')),
    CONSTRAINT lugares_nombre_no_vacio CHECK (length(trim(nombre)) > 0),
    CONSTRAINT lugares_latitud_rango CHECK (latitud BETWEEN -90 AND 90),
    CONSTRAINT lugares_longitud_rango CHECK (longitud BETWEEN -180 AND 180),
    CONSTRAINT lugares_calificacion_rango CHECK (calificacion BETWEEN 0 AND 5)
);

CREATE INDEX lugares_tipo_idx ON lugares (tipo);
CREATE INDEX lugares_categoria_idx ON lugares (categoria);
