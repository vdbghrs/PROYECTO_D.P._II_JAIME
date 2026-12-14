const pool = require('../config/db');
const { COLUMNAS } = require('./lugares.controller');
const { idValido } = require('../utils/validar');

// RF-09: el usuario con sesión guarda y quita favoritos.
// Se guardan en la base de datos, así que siguen ahí al cerrar la app (CA-05).
// Siempre se usa req.usuario.id (del token), nunca un id enviado por la app (CA-07).

// GET /api/favoritos → lugares favoritos del usuario
async function listar(req, res) {
  try {
    const { rows } = await pool.query(
      `SELECT ${COLUMNAS} FROM lugares
       WHERE id IN (SELECT lugar_id FROM favoritos WHERE user_id = $1)
       ORDER BY nombre`,
      [req.usuario.id]
    );
    res.json(rows);
  } catch (err) {
    console.error('Error en listar favoritos:', err);
    res.status(500).json({ error: 'No se pudieron obtener los favoritos' });
  }
}

// POST /api/favoritos/:lugarId → agrega (si ya estaba, no pasa nada)
async function agregar(req, res) {
  const lugarId = idValido(req.params.lugarId);
  if (!lugarId) return res.status(400).json({ error: 'Id de lugar inválido' });
  try {
    await pool.query(
      `INSERT INTO favoritos (user_id, lugar_id) VALUES ($1, $2) ON CONFLICT DO NOTHING`,
      [req.usuario.id, lugarId]
    );
    res.status(201).json({ lugarId, favorito: true });
  } catch (err) {
    if (err.code === '23503') {   // 23503 = el lugar no existe
      return res.status(404).json({ error: 'Lugar no encontrado' });
    }
    console.error('Error en agregar favorito:', err);
    res.status(500).json({ error: 'No se pudo guardar el favorito' });
  }
}

// DELETE /api/favoritos/:lugarId → quita
async function quitar(req, res) {
  const lugarId = idValido(req.params.lugarId);
  if (!lugarId) return res.status(400).json({ error: 'Id de lugar inválido' });
  try {
    await pool.query('DELETE FROM favoritos WHERE user_id = $1 AND lugar_id = $2', [
      req.usuario.id,
      lugarId
    ]);
    res.json({ lugarId, favorito: false });
  } catch (err) {
    console.error('Error en quitar favorito:', err);
    res.status(500).json({ error: 'No se pudo quitar el favorito' });
  }
}

module.exports = { listar, agregar, quitar };
