const pool = require('../config/db');
const { COLUMNAS } = require('./lugares.controller');
const { idValido, textoValido, fechaValida } = require('../utils/validar');

// RF-07: crear, editar y eliminar itinerarios propios.
// RF-08: añadir, retirar y reordenar lugares de un itinerario.
// CA-07: nadie puede tocar el itinerario de otra persona; el dueño sale del token.

// Revisa que el itinerario exista y sea del usuario.
// Devuelve null si todo está bien, o la respuesta de error que hay que enviar.
async function verificarDueno(itinerarioId, userId) {
  const { rows } = await pool.query('SELECT user_id FROM itinerarios WHERE id = $1', [itinerarioId]);
  if (rows.length === 0) return { status: 404, error: 'Itinerario no encontrado' };
  if (rows[0].user_id !== userId) {
    return { status: 403, error: 'Este itinerario pertenece a otra persona' };
  }
  return null;
}

// Arma los itinerarios con su lista de lugares en orden.
async function cargarItinerarios(userId, itinerarioId = null) {
  const { rows: itinerarios } = await pool.query(
    `SELECT id, titulo, to_char(fecha, 'YYYY-MM-DD') AS fecha
     FROM itinerarios
     WHERE user_id = $1 AND ($2::int IS NULL OR id = $2)
     ORDER BY fecha NULLS LAST, id`,
    [userId, itinerarioId]
  );
  if (itinerarios.length === 0) return [];

  const ids = itinerarios.map((i) => i.id);
  const { rows: paradas } = await pool.query(
    `SELECT il.itinerario_id, il.orden, l.*
     FROM itinerario_lugares il
     JOIN LATERAL (SELECT ${COLUMNAS} FROM lugares WHERE lugares.id = il.lugar_id) l ON true
     WHERE il.itinerario_id = ANY($1)
     ORDER BY il.orden`,
    [ids]
  );

  return itinerarios.map((it) => ({
    ...it,
    lugares: paradas
      .filter((p) => p.itinerario_id === it.id)
      .map(({ itinerario_id, orden, ...lugar }) => lugar)
  }));
}

// Responde con un itinerario ya actualizado
async function enviarItinerario(res, userId, id, status = 200) {
  const [itinerario] = await cargarItinerarios(userId, id);
  res.status(status).json(itinerario);
}

function validarDatos(body) {
  const { titulo, fecha } = body || {};
  if (!textoValido(titulo, 1, 80)) return 'El título es obligatorio (máximo 80 caracteres)';
  if (!fechaValida(fecha)) return 'La fecha debe tener el formato AAAA-MM-DD';
  return null;
}

// GET /api/itinerarios
async function listar(req, res) {
  try {
    res.json(await cargarItinerarios(req.usuario.id));
  } catch (err) {
    console.error('Error en listar itinerarios:', err);
    res.status(500).json({ error: 'No se pudieron obtener los itinerarios' });
  }
}

// GET /api/itinerarios/:id
async function obtener(req, res) {
  const id = idValido(req.params.id);
  if (!id) return res.status(400).json({ error: 'Id inválido' });
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });
    await enviarItinerario(res, req.usuario.id, id);
  } catch (err) {
    console.error('Error en obtener itinerario:', err);
    res.status(500).json({ error: 'No se pudo obtener el itinerario' });
  }
}

// POST /api/itinerarios  { titulo, fecha? }
async function crear(req, res) {
  const error = validarDatos(req.body);
  if (error) return res.status(400).json({ error });
  try {
    const { rows } = await pool.query(
      `INSERT INTO itinerarios (user_id, titulo, fecha) VALUES ($1, $2, $3) RETURNING id`,
      [req.usuario.id, req.body.titulo.trim(), req.body.fecha || null]
    );
    await enviarItinerario(res, req.usuario.id, rows[0].id, 201);
  } catch (err) {
    console.error('Error en crear itinerario:', err);
    res.status(500).json({ error: 'No se pudo crear el itinerario' });
  }
}

// PUT /api/itinerarios/:id  { titulo, fecha? }
async function editar(req, res) {
  const id = idValido(req.params.id);
  if (!id) return res.status(400).json({ error: 'Id inválido' });
  const error = validarDatos(req.body);
  if (error) return res.status(400).json({ error });
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });
    await pool.query(
      `UPDATE itinerarios SET titulo = $1, fecha = $2, actualizado_en = now() WHERE id = $3`,
      [req.body.titulo.trim(), req.body.fecha || null, id]
    );
    await enviarItinerario(res, req.usuario.id, id);
  } catch (err) {
    console.error('Error en editar itinerario:', err);
    res.status(500).json({ error: 'No se pudo editar el itinerario' });
  }
}

// DELETE /api/itinerarios/:id
async function eliminar(req, res) {
  const id = idValido(req.params.id);
  if (!id) return res.status(400).json({ error: 'Id inválido' });
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });
    await pool.query('DELETE FROM itinerarios WHERE id = $1', [id]);
    res.status(204).end();
  } catch (err) {
    console.error('Error en eliminar itinerario:', err);
    res.status(500).json({ error: 'No se pudo eliminar el itinerario' });
  }
}

// POST /api/itinerarios/:id/lugares  { lugarId } → lo agrega al final
async function agregarLugar(req, res) {
  const id = idValido(req.params.id);
  const lugarId = idValido(req.body && req.body.lugarId);
  if (!id || !lugarId) return res.status(400).json({ error: 'Id de itinerario o de lugar inválido' });
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });
    await pool.query(
      `INSERT INTO itinerario_lugares (itinerario_id, lugar_id, orden)
       SELECT $1, $2, COALESCE(MAX(orden), 0) + 1 FROM itinerario_lugares WHERE itinerario_id = $1`,
      [id, lugarId]
    );
    await enviarItinerario(res, req.usuario.id, id, 201);
  } catch (err) {
    if (err.code === '23505') return res.status(409).json({ error: 'Ese lugar ya está en el itinerario' });
    if (err.code === '23503') return res.status(404).json({ error: 'Lugar no encontrado' });
    console.error('Error en agregar lugar al itinerario:', err);
    res.status(500).json({ error: 'No se pudo agregar el lugar' });
  }
}

// DELETE /api/itinerarios/:id/lugares/:lugarId → lo quita y vuelve a numerar 1, 2, 3...
async function quitarLugar(req, res) {
  const id = idValido(req.params.id);
  const lugarId = idValido(req.params.lugarId);
  if (!id || !lugarId) return res.status(400).json({ error: 'Id de itinerario o de lugar inválido' });
  const cliente = await pool.connect();
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });
    await cliente.query('BEGIN');
    await cliente.query('DELETE FROM itinerario_lugares WHERE itinerario_id = $1 AND lugar_id = $2', [id, lugarId]);
    await cliente.query(
      `UPDATE itinerario_lugares il SET orden = n.nuevo
       FROM (SELECT lugar_id, ROW_NUMBER() OVER (ORDER BY orden) AS nuevo
             FROM itinerario_lugares WHERE itinerario_id = $1) n
       WHERE il.itinerario_id = $1 AND il.lugar_id = n.lugar_id`,
      [id]
    );
    await cliente.query('COMMIT');
    await enviarItinerario(res, req.usuario.id, id);
  } catch (err) {
    await cliente.query('ROLLBACK').catch(() => {});
    console.error('Error en quitar lugar del itinerario:', err);
    res.status(500).json({ error: 'No se pudo quitar el lugar' });
  } finally {
    cliente.release();
  }
}

// PUT /api/itinerarios/:id/orden  { lugares: [3, 1, 8] } → nuevo orden
async function reordenar(req, res) {
  const id = idValido(req.params.id);
  const nuevos = req.body && req.body.lugares;
  if (!id || !Array.isArray(nuevos) || !nuevos.every((x) => idValido(x))) {
    return res.status(400).json({ error: 'Envía { "lugares": [ids en el nuevo orden] }' });
  }
  const cliente = await pool.connect();
  try {
    const problema = await verificarDueno(id, req.usuario.id);
    if (problema) return res.status(problema.status).json({ error: problema.error });

    // La lista nueva debe tener exactamente los mismos lugares que ya tiene el itinerario
    const { rows } = await cliente.query(
      'SELECT lugar_id FROM itinerario_lugares WHERE itinerario_id = $1',
      [id]
    );
    const actuales = rows.map((r) => r.lugar_id).sort((a, b) => a - b);
    const enviados = [...nuevos].map(Number).sort((a, b) => a - b);
    if (actuales.length !== enviados.length || actuales.some((v, i) => v !== enviados[i])) {
      return res.status(400).json({ error: 'La lista debe tener los mismos lugares del itinerario' });
    }

    await cliente.query('BEGIN');
    for (let i = 0; i < nuevos.length; i++) {
      await cliente.query(
        'UPDATE itinerario_lugares SET orden = $1 WHERE itinerario_id = $2 AND lugar_id = $3',
        [i + 1, id, Number(nuevos[i])]
      );
    }
    await cliente.query('COMMIT');
    await enviarItinerario(res, req.usuario.id, id);
  } catch (err) {
    await cliente.query('ROLLBACK').catch(() => {});
    console.error('Error en reordenar itinerario:', err);
    res.status(500).json({ error: 'No se pudo cambiar el orden' });
  } finally {
    cliente.release();
  }
}

module.exports = { listar, obtener, crear, editar, eliminar, agregarLugar, quitarLugar, reordenar };
