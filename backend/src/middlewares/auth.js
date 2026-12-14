const jwt = require('jsonwebtoken');

// Middlewares de sesión (RNF-04: la autorización se valida en el backend).
// La app manda el token en la cabecera:  Authorization: Bearer <token>

function leerToken(req) {
  const cabecera = req.headers.authorization || '';
  const [tipo, token] = cabecera.split(' ');
  if (tipo !== 'Bearer' || !token) return null;
  try {
    // Si el token fue modificado o ya venció, verify lanza un error
    return jwt.verify(token, process.env.JWT_SECRET);
  } catch {
    return null;
  }
}

// Exige sesión: si no hay token válido responde 401.
// Si lo hay, deja los datos del usuario en req.usuario = { id, nombre, rol }.
function requerirSesion(req, res, next) {
  const usuario = leerToken(req);
  if (!usuario) {
    return res.status(401).json({ error: 'Debes iniciar sesión' });
  }
  req.usuario = usuario;
  next();
}

// Sesión opcional: si hay token lo usa, si no, sigue como visitante.
function sesionOpcional(req, res, next) {
  req.usuario = leerToken(req);
  next();
}

// Exige uno de los roles indicados (por ejemplo 'administrator'). Responde 403 si no lo tiene.
function requerirRol(...roles) {
  return (req, res, next) => {
    if (!req.usuario || !roles.includes(req.usuario.rol)) {
      return res.status(403).json({ error: 'No tienes permiso para esta acción' });
    }
    next();
  };
}

module.exports = { requerirSesion, sesionOpcional, requerirRol };
