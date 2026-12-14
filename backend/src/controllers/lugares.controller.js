const pool = require('../config/db');
const { idValido, textoValido } = require('../utils/validar');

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

// GET /api/lugares                     → todos los lugares (lo que usa la app)
// GET /api/lugares?pagina=1&limite=10   → una página (RNF-03: listas paginadas)
//     responde { pagina, limite, total, lugares: [...] }
async function listar(req, res) {
  try {
    const { pagina, limite } = req.query;
    if (pagina === undefined && limite === undefined) {
      const { rows } = await pool.query(`SELECT ${COLUMNAS} FROM lugares ORDER BY id`);
      return res.json(rows);
    }
    const p = idValido(pagina === undefined ? 1 : pagina);
    const l = idValido(limite === undefined ? 10 : limite);
    if (!p || !l || l > 50) {
      return res.status(400).json({ error: 'pagina debe ser >= 1 y limite entre 1 y 50' });
    }
    const { rows: [{ total }] } = await pool.query('SELECT COUNT(*)::int AS total FROM lugares');
    const { rows } = await pool.query(
      `SELECT ${COLUMNAS} FROM lugares ORDER BY id LIMIT $1 OFFSET $2`,
      [l, (p - 1) * l]
    );
    res.json({ pagina: p, limite: l, total, lugares: rows });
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

// PUT /api/lugares/:id  (RF-13, RF-14)
// Actualiza los datos de un lugar. Puede hacerlo el administrador, o el responsable
// solo si ese negocio está asignado a él (tabla lugar_responsables).
// Se cambian solo los campos que se envían.
// El administrador, además, mantiene el catálogo: puede cambiar nombre y categoría.
const CAMPOS_EDITABLES = ['descripcion', 'direccion', 'horario', 'telefono', 'recomendaciones'];
const CAMPOS_SOLO_ADMIN = ['nombre', 'categoria'];

async function actualizar(req, res) {
  const id = idValido(req.params.id);
  if (!id) return res.status(400).json({ error: 'El id debe ser un número entero positivo' });

  const esAdmin = req.usuario.rol === 'administrator';
  const pedidosAdmin = CAMPOS_SOLO_ADMIN.filter((campo) => req.body && req.body[campo] !== undefined);
  if (pedidosAdmin.length > 0 && !esAdmin) {
    return res.status(403).json({ error: 'Solo el administrador cambia el nombre o la categoría' });
  }
  const cambios = [...CAMPOS_EDITABLES, ...CAMPOS_SOLO_ADMIN]
    .filter((campo) => req.body && req.body[campo] !== undefined);
  if (cambios.length === 0) {
    return res.status(400).json({ error: `Envía al menos uno de: ${CAMPOS_EDITABLES.join(', ')}` });
  }
  for (const campo of cambios) {
    if (!textoValido(req.body[campo], 1, 1000)) {
      return res.status(400).json({ error: `El campo ${campo} no puede estar vacío` });
    }
  }

  try {
    if (!esAdmin) {
      const { rowCount } = await pool.query(
        'SELECT 1 FROM lugar_responsables WHERE user_id = $1 AND lugar_id = $2',
        [req.usuario.id, id]
      );
      if (rowCount === 0) {
        return res.status(403).json({ error: 'Solo puedes editar los negocios que tienes asignados' });
      }
    }

    // Arma "descripcion = $1, horario = $2, ..." con parámetros (sin pegar texto en el SQL)
    const set = cambios.map((campo, i) => `${campo} = $${i + 1}`).join(', ');
    const valores = cambios.map((campo) => req.body[campo].trim());
    const { rows } = await pool.query(
      `UPDATE lugares SET ${set}, ultima_actualizacion = CURRENT_DATE
       WHERE id = $${cambios.length + 1} RETURNING ${COLUMNAS}`,
      [...valores, id]
    );
    if (rows.length === 0) return res.status(404).json({ error: 'Lugar no encontrado' });
    res.json(rows[0]);
  } catch (err) {
    console.error('Error en actualizar lugar:', err);
    res.status(500).json({ error: 'No se pudo actualizar el lugar' });
  }
}

module.exports = { listar, obtener, actualizar, COLUMNAS };
