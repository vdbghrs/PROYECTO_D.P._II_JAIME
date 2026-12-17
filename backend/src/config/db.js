const { Pool } = require('pg');
require('dotenv').config();

// Pool de conexiones: reutiliza conexiones en vez de abrir una nueva
// por cada consulta (igual que el ejemplo MiBolsillo-API, pero con PostgreSQL).
//
// En la laptop se usan DB_HOST, DB_USER, etc. (archivo .env).
// En Render (servidor en internet) la base llega en una sola variable: DATABASE_URL.
const pool = process.env.DATABASE_URL
  ? new Pool({
      connectionString: process.env.DATABASE_URL,
      // DB_SSL=true solo si se conecta desde fuera de Render (URL externa)
      ssl: process.env.DB_SSL === 'true' ? { rejectUnauthorized: false } : false,
      max: 10
    })
  : new Pool({
      host: process.env.DB_HOST,
      port: process.env.DB_PORT,
      user: process.env.DB_USER,
      password: process.env.DB_PASSWORD,
      database: process.env.DB_NAME,
      max: 10
    });

module.exports = pool;
