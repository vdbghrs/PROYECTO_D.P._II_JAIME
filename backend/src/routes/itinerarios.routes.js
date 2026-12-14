const { Router } = require('express');
const c = require('../controllers/itinerarios.controller');
const { requerirSesion } = require('../middlewares/auth');

// RF-07 / RF-08: todas las rutas de itinerarios piden sesión
const router = Router();
router.use(requerirSesion);

router.get('/', c.listar);
router.post('/', c.crear);
router.get('/:id', c.obtener);
router.put('/:id', c.editar);
router.delete('/:id', c.eliminar);
router.post('/:id/lugares', c.agregarLugar);
router.delete('/:id/lugares/:lugarId', c.quitarLugar);
router.put('/:id/orden', c.reordenar);

module.exports = router;
