const { Router } = require('express');
const { eliminar, moderar } = require('../controllers/resenas.controller');
const { requerirSesion, requerirRol } = require('../middlewares/auth');

// Rutas de una reseña por su id (crear y listar están en lugares.routes.js)
const router = Router();
router.use(requerirSesion);

router.delete('/:id', eliminar);                                       // autor o admin
router.patch('/:id/estado', requerirRol('administrator'), moderar);    // CA-08

module.exports = router;
