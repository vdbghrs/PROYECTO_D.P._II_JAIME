const { Router } = require('express');
const { registro, login, perfil } = require('../controllers/auth.controller');
const { requerirSesion } = require('../middlewares/auth');

// RF-01: registro e inicio de sesión
const router = Router();

router.post('/registro', registro);
router.post('/login', login);
router.get('/perfil', requerirSesion, perfil);

module.exports = router;
