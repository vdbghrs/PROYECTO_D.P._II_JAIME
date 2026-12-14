const pool = require('../config/db');
const { idValido, textoValido } = require('../utils/validar');

// RF-10: el usuario registra, edita y elimina su reseña.
//        Regla: una reseña por usuario y lugar, puntuación de 1 a 5 y comentario de 3 a 500 letras.
// RF-11: el backend calcula el promedio (solo reseñas publicadas).
// CA-08: el administrador puede ocultar (moderar) una reseña.

// Arma el resumen de reseñas de un lugar: promedio, total y la lista.
async function resumen(lugarId, usuario) {
  const userId = usuario ? usuario.id : null;
  const esAdmin = usuario && usuario.rol === 'administrator';

  const { rows: [totales] } = await pool.query(
    `SELECT ROUND(AVG(puntuacion)::numeric, 1)::float8 AS promedio, COUNT(*)::int AS total
     FROM resenas WHERE lugar_id = $1 AND estado = 'publicada'`,
    [lugarId]
  );

  // El público ve las publicadas; cada uno ve también la suya; el admin ve todas.
  const { rows: resenas } = await pool.query(
    `SELECT r.id, r.puntuacion, r.comentario, r.estado,
            u.display_name AS autor,
            to_char(r.actualizado_en, 'DD/MM/YYYY') AS fecha,
            (r.user_id = $2) AS "esMia"
     FROM resenas r JOIN users u ON u.id = r.user_id
     WHERE r.lugar_id = $1 AND (r.estado = 'publicada' OR r.user_id = $2 OR $3)
     ORDER BY r.actualizado_en DESC`,
    [lugarId, userId, Boolean(esAdmin)]
  );

  return { promedio: totales.promedio, total: totales.total, resenas };
}

// GET /api/lugares/:id/resenas
async function listar(req, res) {
  const lugarId = idValido(req.params.id);
  if (!lugarId) return res.status(400).json({ error: 'Id de lugar inválido' });
  try {
    res.json(await resumen(lugarId, req.usuario));
  } catch (err) {
    console.error('Error en listar reseñas:', err);
    res.status(500).json({ error: 'No se pudieron obtener las reseñas' });
  }
}

// POST /api/lugares/:id/resenas  { puntuacion, comentario }
// Si el usuario ya tenía reseña en ese lugar, se edita (la regla es una por persona).
async function guardar(req, res) {
  const lugarId = idValido(req.params.id);
  if (!lugarId) return res.status(400).json({ error: 'Id de lugar inválido' });

  const { puntuacion, comentario } = req.body || {};
  if (!Number.isInteger(puntuacion) || puntuacion < 1 || puntuacion > 5) {
    return res.status(400).json({ error: 'La puntuación debe ser de 1 a 5 estrellas' });
  }
  if (!textoValido(comentario, 3, 500)) {
    return res.status(400).json({ error: 'El comentario debe tener entre 3 y 500 caracteres' });
  }

  try {
    await pool.query(
      `INSERT INTO resenas (user_id, lugar_id, puntuacion, comentario)
       VALUES ($1, $2, $3, $4)
       ON CONFLICT (user_id, lugar_id)
       DO UPDATE SET puntuacion = EXCLUDED.puntuacion,
                     comentario = EXCLUDED.comentario,
                     actualizado_en = now()`,
      [req.usuario.id, lugarId, puntuacion, comentario.trim()]
    );
    res.status(201).json(await resumen(lugarId, req.usuario));
  } catch (err) {
    if (err.code === '23503') return res.status(404).json({ error: 'Lugar no encontrado' });
    console.error('Error en guardar reseña:', err);
    res.status(500).json({ error: 'No se pudo guardar la reseña' });
  }
}

// DELETE /api/resenas/:id  → el autor (o el administrador) la elimina
async function eliminar(req, res) {
  const id = idValido(req.params.id);
  if (!id) return res.status(400).json({ error: 'Id inválido' });
  try {
    const { rows } = await pool.query('SELECT user_id FROM resenas WHERE id = $1', [id]);
    if (rows.length === 0) return res.status(404).json({ error: 'Reseña no encontrada' });
    if (rows[0].user_id !== req.usuario.id && req.usuario.rol !== 'administrator') {
      return res.status(403).json({ error: 'Solo puedes eliminar tus propias reseñas' });
    }
    await pool.query('DELETE FROM resenas WHERE id = $1', [id]);
    res.status(204).end();
  } catch (err) {
    console.error('Error en eliminar reseña:', err);
    res.status(500).json({ error: 'No se pudo eliminar la reseña' });
  }
}

// PATCH /api/resenas/:id/estado  { estado: 'publicada' | 'oculta' }  (solo administrador)
async function moderar(req, res) {
  const id = idValido(req.params.id);
  const estado = req.body && req.body.estado;
  if (!id) return res.status(400).json({ error: 'Id inválido' });
  if (!['publicada', 'oculta'].includes(estado)) {
    return res.status(400).json({ error: "El estado debe ser 'publicada' u 'oculta'" });
  }
  try {
    const { rows } = await pool.query(
      'UPDATE resenas SET estado = $1 WHERE id = $2 RETURNING id, estado',
      [estado, id]
    );
    if (rows.length === 0) return res.status(404).json({ error: 'Reseña no encontrada' });
    res.json(rows[0]);
  } catch (err) {
    console.error('Error en moderar reseña:', err);
    res.status(500).json({ error: 'No se pudo moderar la reseña' });
  }
}

module.exports = { listar, guardar, eliminar, moderar };
