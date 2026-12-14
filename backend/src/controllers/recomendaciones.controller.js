const pool = require('../config/db');
const { COLUMNAS } = require('./lugares.controller');

// RF-12: recomendaciones con reglas documentadas.
//
//   Regla 1 (usuario con favoritos): lugares de las MISMAS CATEGORÍAS que sus favoritos,
//            que todavía no estén en sus favoritos.
//   Regla 2 (visitante o sin favoritos): los lugares MEJOR VALORADOS.
//
//   En ambos casos se ordena por la valoración: el promedio de reseñas si las tiene,
//   y si no, la calificación de referencia del lugar. Se devuelven 5 como máximo.

const VALORACION = `COALESCE(
  (SELECT AVG(puntuacion) FROM resenas r WHERE r.lugar_id = lugares.id AND r.estado = 'publicada'),
  calificacion)`;

// GET /api/recomendaciones  (token opcional)
async function listar(req, res) {
  try {
    if (req.usuario) {
      const { rows } = await pool.query(
        `SELECT ${COLUMNAS}, 'Porque te gusta: ' || categoria AS motivo
         FROM lugares
         WHERE categoria IN (SELECT l.categoria FROM favoritos f
                             JOIN lugares l ON l.id = f.lugar_id WHERE f.user_id = $1)
           AND id NOT IN (SELECT lugar_id FROM favoritos WHERE user_id = $1)
         ORDER BY ${VALORACION} DESC, nombre
         LIMIT 5`,
        [req.usuario.id]
      );
      if (rows.length > 0) return res.json(rows);
    }

    const { rows } = await pool.query(
      `SELECT ${COLUMNAS}, 'Mejor valorado' AS motivo
       FROM lugares
       ORDER BY ${VALORACION} DESC, nombre
       LIMIT 5`
    );
    res.json(rows);
  } catch (err) {
    console.error('Error en recomendaciones:', err);
    res.status(500).json({ error: 'No se pudieron obtener las recomendaciones' });
  }
}

module.exports = { listar };
