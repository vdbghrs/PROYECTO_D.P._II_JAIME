const { Router } = require('express');
const { listarUsuarios, cambiarRol, restablecerPassword } = require('../controllers/admin.controller');
const { requerirSesion, requerirRol } = require('../middlewares/auth');

// RF-14: solo el administrador
const router = Router();
router.use(requerirSesion, requerirRol('administrator'));

router.get('/usuarios', listarUsuarios);
router.put('/usuarios/:id/rol', cambiarRol);
router.put('/usuarios/:id/password', restablecerPassword);

module.exports = router;
