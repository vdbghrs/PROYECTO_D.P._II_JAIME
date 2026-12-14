const pool = require('../config/db');

// Columnas con los mismos nombres que la clase Lugar de la app (camelCase),
// para que Retrofit/Gson las convierta directo sin cambiar nada.
// ::float8 hace que los números lleguen como número y no como texto.
const COLUMNAS = `
  id,
  nombre,
  tipo,
  descripcion,
  categoria,
  distrito,
  latitud::float8        AS "latitud",
  longitud::float8       AS "longitud",
  calificacion::float8   AS "calificacion",
  recomendaciones,
  direccion,
  horario,
  telefono,
  to_char(ultima_actualizacion, 'DD/MM/YYYY') AS "ultimaActualizacion",
  es_dato_de_referencia  AS "esDatoDeReferencia"
`;

// GET /api/lugares  → todos los lugares
async function listar(req, res) {
  try {
    const { rows } = await pool.query(`SELECT ${COLUMNAS} FROM lugares ORDER BY id`);
    res.json(rows);
  } catch (err) {
    console.error('Error en listar lugares:', err);
    res.status(500).json({ error: 'No se pudieron obtener los lugares' });
  }
}

// GET /api/lugares/:id  → un lugar por su id
async function obtener(req, res) {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id <= 0) {
    return res.status(400).json({ error: 'El id debe ser un número entero positivo' });
  }

  try {
    // $1 = parámetro: evita inyección SQL (nunca se pega el texto en la consulta)
    const { rows } = await pool.query(`SELECT ${COLUMNAS} FROM lugares WHERE id = $1`, [id]);
    if (rows.length === 0) {
      return res.status(404).json({ error: 'Lugar no encontrado' });
    }
    res.json(rows[0]);
  } catch (err) {
    console.error('Error en obtener lugar:', err);
    res.status(500).json({ error: 'No se pudo obtener el lugar' });
  }
}

module.exports = { listar, obtener };
