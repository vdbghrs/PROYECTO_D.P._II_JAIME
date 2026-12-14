const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const pool = require('../config/db');
const { textoValido, emailValido } = require('../utils/validar');

// RF-01: registrar, iniciar sesión (y cerrar sesión, que en la app es borrar el token).
// RNF-04: la contraseña se guarda como hash bcrypt, nunca en texto claro.

// Si un usuario tiene varios roles, se usa el de más permisos.
const ORDEN_ROLES = ['administrator', 'business_manager', 'registered_user'];

async function rolDe(userId) {
  const { rows } = await pool.query(
    `SELECT r.code FROM user_roles ur JOIN roles r ON r.id = ur.role_id WHERE ur.user_id = $1`,
    [userId]
  );
  const codigos = rows.map((r) => r.code);
  return ORDEN_ROLES.find((rol) => codigos.includes(rol)) || 'registered_user';
}

// Crea la respuesta con el token (válido 7 días) y los datos públicos del usuario.
function respuestaSesion(usuario, rol) {
  const datos = { id: usuario.id, nombre: usuario.display_name, rol };
  const token = jwt.sign(datos, process.env.JWT_SECRET, { expiresIn: '7d' });
  return {
    token,
    usuario: { id: usuario.id, nombre: usuario.display_name, email: usuario.email, rol }
  };
}

// POST /api/auth/registro  { nombre, email, password }
async function registro(req, res) {
  const { nombre, email, password } = req.body || {};
  if (!textoValido(nombre, 2, 60)) {
    return res.status(400).json({ error: 'El nombre debe tener entre 2 y 60 caracteres' });
  }
  if (!emailValido(email)) {
    return res.status(400).json({ error: 'El correo no es válido' });
  }
  if (typeof password !== 'string' || password.length < 6) {
    return res.status(400).json({ error: 'La contraseña debe tener al menos 6 caracteres' });
  }

  try {
    const hash = await bcrypt.hash(password, 10);
    const { rows } = await pool.query(
      `INSERT INTO users (email, password_hash, display_name)
       VALUES ($1, $2, $3) RETURNING id, email, display_name`,
      [email.trim().toLowerCase(), hash, nombre.trim()]
    );
    const usuario = rows[0];
    await pool.query(
      `INSERT INTO user_roles (user_id, role_id)
       SELECT $1, id FROM roles WHERE code = 'registered_user'`,
      [usuario.id]
    );
    res.status(201).json(respuestaSesion(usuario, 'registered_user'));
  } catch (err) {
    if (err.code === '23505') {   // 23505 = valor repetido (el correo ya existe)
      return res.status(409).json({ error: 'Ya existe una cuenta con ese correo' });
    }
    console.error('Error en registro:', err);
    res.status(500).json({ error: 'No se pudo crear la cuenta' });
  }
}

// POST /api/auth/login  { email, password }
async function login(req, res) {
  const { email, password } = req.body || {};
  if (!emailValido(email) || typeof password !== 'string' || password.length === 0) {
    return res.status(400).json({ error: 'Ingresa tu correo y contraseña' });
  }

  try {
    const { rows } = await pool.query(
      `SELECT id, email, display_name, password_hash, is_active
       FROM users WHERE lower(email) = lower($1)`,
      [email.trim()]
    );
    const usuario = rows[0];
    // Mismo mensaje si no existe o si la contraseña es incorrecta (no da pistas)
    const correcta = usuario && (await bcrypt.compare(password, usuario.password_hash));
    if (!correcta || !usuario.is_active) {
      return res.status(401).json({ error: 'Correo o contraseña incorrectos' });
    }
    res.json(respuestaSesion(usuario, await rolDe(usuario.id)));
  } catch (err) {
    console.error('Error en login:', err);
    res.status(500).json({ error: 'No se pudo iniciar sesión' });
  }
}

// GET /api/auth/perfil  (con token) → datos del usuario de la sesión
async function perfil(req, res) {
  try {
    const { rows } = await pool.query(
      'SELECT id, email, display_name AS nombre FROM users WHERE id = $1',
      [req.usuario.id]
    );
    if (rows.length === 0) return res.status(404).json({ error: 'Usuario no encontrado' });
    res.json({ ...rows[0], rol: await rolDe(req.usuario.id) });
  } catch (err) {
    console.error('Error en perfil:', err);
    res.status(500).json({ error: 'No se pudo obtener el perfil' });
  }
}

// PUT /api/auth/password  { actual, nueva }  → el usuario cambia su contraseña
async function cambiarPassword(req, res) {
  const { actual, nueva } = req.body || {};
  if (typeof actual !== 'string' || typeof nueva !== 'string' || nueva.length < 6) {
    return res.status(400).json({ error: 'La nueva contraseña debe tener al menos 6 caracteres' });
  }
  try {
    const { rows } = await pool.query('SELECT password_hash FROM users WHERE id = $1', [req.usuario.id]);
    if (rows.length === 0 || !(await bcrypt.compare(actual, rows[0].password_hash))) {
      return res.status(401).json({ error: 'La contraseña actual no es correcta' });
    }
    await pool.query('UPDATE users SET password_hash = $1 WHERE id = $2', [
      await bcrypt.hash(nueva, 10), req.usuario.id
    ]);
    res.json({ mensaje: 'Contraseña actualizada' });
  } catch (err) {
    console.error('Error en cambiar contraseña:', err);
    res.status(500).json({ error: 'No se pudo cambiar la contraseña' });
  }
}

// GET /api/auth/negocios  → negocios que el usuario de la sesión puede editar (RF-13).
// El administrador puede editar todos.
async function misNegocios(req, res) {
  try {
    const { rows } = req.usuario.rol === 'administrator'
      ? await pool.query('SELECT id, nombre FROM lugares ORDER BY id')
      : await pool.query(
        `SELECT l.id, l.nombre FROM lugar_responsables lr JOIN lugares l ON l.id = lr.lugar_id
         WHERE lr.user_id = $1 ORDER BY l.id`,
        [req.usuario.id]
      );
    res.json(rows);
  } catch (err) {
    console.error('Error en mis negocios:', err);
    res.status(500).json({ error: 'No se pudieron obtener tus negocios' });
  }
}

module.exports = { registro, login, perfil, cambiarPassword, misNegocios, rolDe };
