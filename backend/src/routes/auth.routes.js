const { Router } = require('express');
const { registro, login, perfil, cambiarPassword, misNegocios } = require('../controllers/auth.controller');
const { requerirSesion } = require('../middlewares/auth');

// RF-01: registro e inicio de sesión
const router = Router();

router.post('/registro', registro);
router.post('/login', login);
router.get('/perfil', requerirSesion, perfil);
router.put('/password', requerirSesion, cambiarPassword);
router.get('/negocios', requerirSesion, misNegocios);

module.exports = router;
