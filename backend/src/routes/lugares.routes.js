const { Router } = require('express');
const { listar, obtener, actualizar } = require('../controllers/lugares.controller');
const resenas = require('../controllers/resenas.controller');
const { requerirSesion, sesionOpcional, requerirRol } = require('../middlewares/auth');

const router = Router();

router.get('/', listar);
router.get('/:id', obtener);

// RF-13 / RF-14: editar datos del lugar (responsable de ese negocio o administrador)
router.put('/:id', requerirSesion, requerirRol('business_manager', 'administrator'), actualizar);

// RF-10 / RF-11: reseñas del lugar. Ver no pide sesión; opinar sí.
router.get('/:id/resenas', sesionOpcional, resenas.listar);
router.post('/:id/resenas', requerirSesion, resenas.guardar);

module.exports = router;
