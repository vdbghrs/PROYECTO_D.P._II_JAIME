// Prepara una base de datos vacía (por ejemplo, la de Render) con las tablas y los
// datos de demostración. Corre los mismos archivos .sql y en el mismo orden que el
// README. Si la tabla "lugares" ya existe, no hace nada: así se puede ejecutar
// en cada arranque del servidor sin borrar ni duplicar datos.
//
// Uso: node scripts/iniciar-bd.js   (o npm run iniciar-bd)
const fs = require('fs');
const path = require('path');
const pool = require('../src/config/db');

const ARCHIVOS = [
  'migrations/001_initial_schema.sql',
  'seeds/001_demo_data.sql',
  'migrations/002_lugares_waya.sql',
  'seeds/002_lugares_waya.sql',
  'migrations/003_usuarios_waya.sql',
  'seeds/003_usuarios_demo.sql'
];

async function iniciar() {
  const { rows } = await pool.query("SELECT to_regclass('lugares') AS tabla");
  if (rows[0].tabla) {
    console.log('Base de datos lista (ya tiene la tabla lugares).');
    return;
  }
  for (const archivo of ARCHIVOS) {
    const sql = fs.readFileSync(path.join(__dirname, '..', '..', 'db', archivo), 'utf8');
    await pool.query(sql);
    console.log(`Aplicado: db/${archivo}`);
  }
  console.log('Base de datos creada con los datos de demostración.');
}

iniciar()
  .catch((error) => {
    console.error('No se pudo preparar la base de datos:', error.message);
    process.exitCode = 1;
  })
  .finally(() => pool.end());
