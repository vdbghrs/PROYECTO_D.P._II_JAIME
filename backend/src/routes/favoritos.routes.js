const { Router } = require('express');
const { listar, agregar, quitar } = require('../controllers/favoritos.controller');
const { requerirSesion } = require('../middlewares/auth');

// RF-09: todas las rutas de favoritos piden sesión
const router = Router();
router.use(requerirSesion);

router.get('/', listar);
router.post('/:lugarId', agregar);
router.delete('/:lugarId', quitar);

module.exports = router;
