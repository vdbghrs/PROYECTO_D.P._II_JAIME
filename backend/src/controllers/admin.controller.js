const bcrypt = require('bcryptjs');
const pool = require('../config/db');
const { rolDe } = require('./auth.controller');

// RF-14: el administrador gestiona usuarios y roles.
// Todas estas rutas pasan antes por requerirRol('administrator') (ver admin.routes.js).

const ROLES_VALIDOS = ['registered_user', 'business_manager', 'administrator'];

// GET /api/admin/usuarios
async function listarUsuarios(req, res) {
  try {
    const { rows } = await pool.query(
      `SELECT u.id, u.email, u.display_name AS nombre, u.is_active AS activo,
              COALESCE(string_agg(r.code, ', '), '') AS roles
       FROM users u
       LEFT JOIN user_roles ur ON ur.user_id = u.id
       LEFT JOIN roles r ON r.id = ur.role_id
       GROUP BY u.id ORDER BY u.created_at`
    );
    res.json(rows);
  } catch (err) {
    console.error('Error en listar usuarios:', err);
    res.status(500).json({ error: 'No se pudieron obtener los usuarios' });
  }
}

// PUT /api/admin/usuarios/:id/rol  { rol }  → deja al usuario con ese único rol
async function cambiarRol(req, res) {
  const { rol } = req.body || {};
  if (!ROLES_VALIDOS.includes(rol)) {
    return res.status(400).json({ error: `El rol debe ser uno de: ${ROLES_VALIDOS.join(', ')}` });
  }
  const cliente = await pool.connect();
  try {
    const { rowCount } = await cliente.query('SELECT 1 FROM users WHERE id::text = $1', [req.params.id]);
    if (rowCount === 0) return res.status(404).json({ error: 'Usuario no encontrado' });

    await cliente.query('BEGIN');
    await cliente.query('DELETE FROM user_roles WHERE user_id::text = $1', [req.params.id]);
    await cliente.query(
      `INSERT INTO user_roles (user_id, role_id) SELECT $1::uuid, id FROM roles WHERE code = $2`,
      [req.params.id, rol]
    );
    await cliente.query('COMMIT');
    res.json({ id: req.params.id, rol: await rolDe(req.params.id) });
  } catch (err) {
    await cliente.query('ROLLBACK').catch(() => {});
    console.error('Error en cambiar rol:', err);
    res.status(500).json({ error: 'No se pudo cambiar el rol' });
  } finally {
    cliente.release();
  }
}

// PUT /api/admin/usuarios/:id/password  { nueva }
// Recuperación de contraseña: el usuario la pide al administrador, que le asigna una
// contraseña temporal; luego el usuario la cambia desde su Perfil.
async function restablecerPassword(req, res) {
  const { nueva } = req.body || {};
  if (typeof nueva !== 'string' || nueva.length < 6) {
    return res.status(400).json({ error: 'La contraseña debe tener al menos 6 caracteres' });
  }
  try {
    const { rowCount } = await pool.query('UPDATE users SET password_hash = $1 WHERE id::text = $2', [
      await bcrypt.hash(nueva, 10), req.params.id
    ]);
    if (rowCount === 0) return res.status(404).json({ error: 'Usuario no encontrado' });
    res.json({ mensaje: 'Contraseña restablecida' });
  } catch (err) {
    console.error('Error en restablecer contraseña:', err);
    res.status(500).json({ error: 'No se pudo restablecer la contraseña' });
  }
}

module.exports = { listarUsuarios, cambiarRol, restablecerPassword };
