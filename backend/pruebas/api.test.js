// Pruebas de la API (se ejecutan con el backend encendido):
//     npm start          (en una terminal)
//     npm test           (en otra)
// Usan el test runner que ya trae Node (node:test), sin instalar nada más.
// Usan los usuarios demo de db/seeds/003_usuarios_demo.sql (contraseña Demo1234).

const { test } = require('node:test');
const assert = require('node:assert');

const API = process.env.API_URL || 'http://localhost:3000/api';

async function pedir(metodo, ruta, { token, cuerpo } = {}) {
  const respuesta = await fetch(API + ruta, {
    method: metodo,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    },
    body: cuerpo ? JSON.stringify(cuerpo) : undefined
  });
  const texto = await respuesta.text();
  return { status: respuesta.status, datos: texto ? JSON.parse(texto) : null };
}

async function entrar(email) {
  const { status, datos } = await pedir('POST', '/auth/login', {
    cuerpo: { email, password: 'Demo1234' }
  });
  assert.strictEqual(status, 200, `no se pudo entrar como ${email}`);
  return datos.token;
}

test('RF-02: lista los lugares y un lugar inexistente da 404', async () => {
  const lista = await pedir('GET', '/lugares');
  assert.strictEqual(lista.status, 200);
  assert.ok(lista.datos.length >= 15);
  assert.strictEqual((await pedir('GET', '/lugares/9999')).status, 404);
  assert.strictEqual((await pedir('GET', '/lugares/abc')).status, 400);
});

test('RF-01: registro, login correcto y login incorrecto', async () => {
  const email = `prueba${Date.now()}@waya.pe`;
  const reg = await pedir('POST', '/auth/registro', {
    cuerpo: { nombre: 'Prueba', email, password: 'secreto1' }
  });
  assert.strictEqual(reg.status, 201);
  assert.ok(reg.datos.token);
  assert.strictEqual(reg.datos.usuario.rol, 'registered_user');

  const repetido = await pedir('POST', '/auth/registro', {
    cuerpo: { nombre: 'Prueba', email, password: 'secreto1' }
  });
  assert.strictEqual(repetido.status, 409);

  const mala = await pedir('POST', '/auth/login', { cuerpo: { email, password: 'otra' } });
  assert.strictEqual(mala.status, 401);

  const corta = await pedir('POST', '/auth/registro', {
    cuerpo: { nombre: 'X', email: 'no-es-correo', password: '1' }
  });
  assert.strictEqual(corta.status, 400);
});

test('Sin token no se puede usar favoritos ni itinerarios', async () => {
  assert.strictEqual((await pedir('GET', '/favoritos')).status, 401);
  assert.strictEqual((await pedir('GET', '/itinerarios')).status, 401);
  assert.strictEqual((await pedir('GET', '/favoritos', { token: 'inventado' })).status, 401);
});

test('RF-09 / CA-05: guardar y quitar un favorito', async () => {
  const token = await entrar('turista@waya.pe');
  await pedir('POST', '/favoritos/3', { token });
  let lista = await pedir('GET', '/favoritos', { token });
  assert.ok(lista.datos.some((l) => l.id === 3));

  await pedir('DELETE', '/favoritos/3', { token });
  lista = await pedir('GET', '/favoritos', { token });
  assert.ok(!lista.datos.some((l) => l.id === 3));

  assert.strictEqual((await pedir('POST', '/favoritos/9999', { token })).status, 404);
});

test('RF-07 / RF-08 / CA-04: itinerario con dos lugares, cambiar orden y consultar', async () => {
  const token = await entrar('turista@waya.pe');
  const creado = await pedir('POST', '/itinerarios', {
    token,
    cuerpo: { titulo: 'Prueba CA-04', fecha: '2026-12-20' }
  });
  assert.strictEqual(creado.status, 201);
  const id = creado.datos.id;

  await pedir('POST', `/itinerarios/${id}/lugares`, { token, cuerpo: { lugarId: 1 } });
  await pedir('POST', `/itinerarios/${id}/lugares`, { token, cuerpo: { lugarId: 2 } });
  const repetido = await pedir('POST', `/itinerarios/${id}/lugares`, { token, cuerpo: { lugarId: 1 } });
  assert.strictEqual(repetido.status, 409);

  const reordenado = await pedir('PUT', `/itinerarios/${id}/orden`, {
    token,
    cuerpo: { lugares: [2, 1] }
  });
  assert.deepStrictEqual(reordenado.datos.lugares.map((l) => l.id), [2, 1]);

  const consultado = await pedir('GET', `/itinerarios/${id}`, { token });
  assert.deepStrictEqual(consultado.datos.lugares.map((l) => l.id), [2, 1]);

  // CA-07: otra persona no puede tocarlo
  const otro = await entrar('negocio@waya.pe');
  assert.strictEqual((await pedir('DELETE', `/itinerarios/${id}`, { token: otro })).status, 403);
  assert.strictEqual(
    (await pedir('PUT', `/itinerarios/${id}`, { token: otro, cuerpo: { titulo: 'robado' } })).status,
    403
  );

  assert.strictEqual((await pedir('DELETE', `/itinerarios/${id}`, { token })).status, 204);
});

test('RF-10 / RF-11 / CA-06: reseña válida cambia el promedio; inválida se rechaza', async () => {
  const token = await entrar('turista@waya.pe');
  const mala = await pedir('POST', '/lugares/2/resenas', {
    token,
    cuerpo: { puntuacion: 9, comentario: 'x' }
  });
  assert.strictEqual(mala.status, 400);

  const buena = await pedir('POST', '/lugares/2/resenas', {
    token,
    cuerpo: { puntuacion: 4, comentario: 'Muy interesante, llevar abrigo.' }
  });
  assert.strictEqual(buena.status, 201);
  assert.ok(buena.datos.total >= 1);
  const mia = buena.datos.resenas.find((r) => r.esMia);
  assert.ok(mia);

  // CA-07: otra persona no puede borrarla
  const otro = await entrar('negocio@waya.pe');
  assert.strictEqual((await pedir('DELETE', `/resenas/${mia.id}`, { token: otro })).status, 403);

  // CA-08: el administrador la oculta y deja de contar en el promedio
  const admin = await entrar('admin@waya.pe');
  const oculta = await pedir('PATCH', `/resenas/${mia.id}/estado`, {
    token: admin,
    cuerpo: { estado: 'oculta' }
  });
  assert.strictEqual(oculta.status, 200);
  const publico = await pedir('GET', '/lugares/2/resenas');
  assert.ok(!publico.datos.resenas.some((r) => r.id === mia.id));

  // Un usuario normal no puede moderar
  assert.strictEqual(
    (await pedir('PATCH', `/resenas/${mia.id}/estado`, { token, cuerpo: { estado: 'publicada' } })).status,
    403
  );

  assert.strictEqual((await pedir('DELETE', `/resenas/${mia.id}`, { token })).status, 204);
});

test('RF-12: recomendaciones con y sin sesión', async () => {
  const visitante = await pedir('GET', '/recomendaciones');
  assert.strictEqual(visitante.status, 200);
  assert.ok(visitante.datos.length > 0);
  assert.strictEqual(visitante.datos[0].motivo, 'Mejor valorado');

  // Usuario nuevo, sin otros favoritos, para que el resultado no dependa de datos anteriores
  const nuevo = await pedir('POST', '/auth/registro', {
    cuerpo: { nombre: 'Prueba RF12', email: `rf12_${Date.now()}@waya.pe`, password: 'secreto1' }
  });
  const token = nuevo.datos.token;
  await pedir('POST', '/favoritos/4', { token });   // un mirador
  const conSesion = await pedir('GET', '/recomendaciones', { token });
  assert.ok(conSesion.datos.length > 0);
  assert.ok(conSesion.datos.every((l) => l.categoria === 'Mirador' && l.id !== 4));
});

test('RF-13 / RF-14: responsable edita solo su negocio; admin gestiona usuarios', async () => {
  const responsable = await entrar('negocio@waya.pe');
  const propio = await pedir('PUT', '/lugares/6', {
    token: responsable,
    cuerpo: { horario: 'Lunes a domingo, 11:00 a 22:00' }
  });
  assert.strictEqual(propio.status, 200);
  assert.strictEqual(propio.datos.horario, 'Lunes a domingo, 11:00 a 22:00');
  // Se deja el horario como estaba
  await pedir('PUT', '/lugares/6', { token: responsable, cuerpo: { horario: 'Lun a sáb, 12:00 a 21:00' } });

  const ajeno = await pedir('PUT', '/lugares/7', {
    token: responsable,
    cuerpo: { horario: '24 horas' }
  });
  assert.strictEqual(ajeno.status, 403);

  const turista = await entrar('turista@waya.pe');
  assert.strictEqual((await pedir('GET', '/admin/usuarios', { token: turista })).status, 403);

  const admin = await entrar('admin@waya.pe');
  const usuarios = await pedir('GET', '/admin/usuarios', { token: admin });
  assert.strictEqual(usuarios.status, 200);
  assert.ok(usuarios.datos.length >= 3);
});

test('RNF-03: lugares paginados', async () => {
  const p1 = await pedir('GET', '/lugares?pagina=1&limite=5');
  assert.strictEqual(p1.status, 200);
  assert.strictEqual(p1.datos.lugares.length, 5);
  assert.ok(p1.datos.total >= 15);
  const p2 = await pedir('GET', '/lugares?pagina=2&limite=5');
  assert.notStrictEqual(p2.datos.lugares[0].id, p1.datos.lugares[0].id);
  assert.strictEqual((await pedir('GET', '/lugares?limite=500')).status, 400);
});

test('RF-01: cambiar contraseña y recuperación por el administrador', async () => {
  const email = `prueba_clave_${Date.now()}@waya.pe`;
  const reg = await pedir('POST', '/auth/registro', {
    cuerpo: { nombre: 'Prueba Clave', email, password: 'secreto1' }
  });
  const token = reg.datos.token;
  const mala = await pedir('PUT', '/auth/password', { token, cuerpo: { actual: 'otra', nueva: 'secreto2' } });
  assert.strictEqual(mala.status, 401);
  const bien = await pedir('PUT', '/auth/password', { token, cuerpo: { actual: 'secreto1', nueva: 'secreto2' } });
  assert.strictEqual(bien.status, 200);
  assert.strictEqual((await pedir('POST', '/auth/login', { cuerpo: { email, password: 'secreto2' } })).status, 200);

  // El turista no puede restablecer contraseñas; el administrador sí
  const turista = await entrar('turista@waya.pe');
  const ruta = `/admin/usuarios/${reg.datos.usuario.id}/password`;
  assert.strictEqual((await pedir('PUT', ruta, { token: turista, cuerpo: { nueva: 'temporal1' } })).status, 403);
  const admin = await entrar('admin@waya.pe');
  assert.strictEqual((await pedir('PUT', ruta, { token: admin, cuerpo: { nueva: 'temporal1' } })).status, 200);
  assert.strictEqual((await pedir('POST', '/auth/login', { cuerpo: { email, password: 'temporal1' } })).status, 200);
});

test('RF-13 / RF-14: mis negocios y catálogo solo para el administrador', async () => {
  const negocio = await entrar('negocio@waya.pe');
  const mios = await pedir('GET', '/auth/negocios', { token: negocio });
  assert.deepStrictEqual(mios.datos.map((n) => n.id), [6]);
  const turista = await entrar('turista@waya.pe');
  assert.strictEqual((await pedir('GET', '/auth/negocios', { token: turista })).datos.length, 0);

  // El responsable no puede cambiar la categoría; el administrador sí
  const intento = await pedir('PUT', '/lugares/6', { token: negocio, cuerpo: { categoria: 'Otra' } });
  assert.strictEqual(intento.status, 403);
  const admin = await entrar('admin@waya.pe');
  const antes = (await pedir('GET', '/lugares/6')).datos.categoria;
  const cambio = await pedir('PUT', '/lugares/6', { token: admin, cuerpo: { categoria: 'Prueba' } });
  assert.strictEqual(cambio.datos.categoria, 'Prueba');
  await pedir('PUT', '/lugares/6', { token: admin, cuerpo: { categoria: antes } });
});
