const { Pool } = require('pg');
require('dotenv').config();

// Pool de conexiones: reutiliza conexiones en vez de abrir una nueva
// por cada consulta (igual que el ejemplo MiBolsillo-API, pero con PostgreSQL).
const pool = new Pool({
  host: process.env.DB_HOST,
  port: process.env.DB_PORT,
  user: process.env.DB_USER,
  password: process.env.DB_PASSWORD,
  database: process.env.DB_NAME,
  max: 10
});

module.exports = pool;
