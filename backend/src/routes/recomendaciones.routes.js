const { Router } = require('express');
const { listar } = require('../controllers/recomendaciones.controller');
const { sesionOpcional } = require('../middlewares/auth');

// RF-12: con sesión usa los favoritos del usuario; sin sesión, los mejor valorados
const router = Router();
router.get('/', sesionOpcional, listar);

module.exports = router;
