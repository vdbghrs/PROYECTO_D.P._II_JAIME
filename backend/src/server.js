require('dotenv').config();
const express = require('express');
const cors = require('cors');
const swaggerUi = require('swagger-ui-express');
const YAML = require('yamljs');
const path = require('path');

// Sin la clave de los tokens no se puede iniciar sesión de forma segura (RNF-04)
if (!process.env.JWT_SECRET) {
  console.error('Falta JWT_SECRET en el archivo .env (ver .env.example)');
  process.exit(1);
}

const lugaresRoutes = require('./routes/lugares.routes');
const authRoutes = require('./routes/auth.routes');
const favoritosRoutes = require('./routes/favoritos.routes');
const itinerariosRoutes = require('./routes/itinerarios.routes');
const resenasRoutes = require('./routes/resenas.routes');
const recomendacionesRoutes = require('./routes/recomendaciones.routes');
const adminRoutes = require('./routes/admin.routes');

const app = express();

app.use(cors());
app.use(express.json());

app.get('/api/health', (req, res) => res.json({ status: 'ok' }));

// Swagger UI: documentación interactiva en /api-docs, a partir de
// src/docs/openapi.yaml. Si se agrega un endpoint, hay que documentarlo ahí.
const openapiDocument = YAML.load(path.join(__dirname, 'docs', 'openapi.yaml'));
app.use('/api-docs', swaggerUi.serve, swaggerUi.setup(openapiDocument));
app.get('/api-docs.json', (req, res) => res.json(openapiDocument));

app.use('/api/lugares', lugaresRoutes);
app.use('/api/auth', authRoutes);
app.use('/api/favoritos', favoritosRoutes);
app.use('/api/itinerarios', itinerariosRoutes);
app.use('/api/resenas', resenasRoutes);
app.use('/api/recomendaciones', recomendacionesRoutes);
app.use('/api/admin', adminRoutes);

// 404 para cualquier ruta no definida
app.use((req, res) => {
  res.status(404).json({ error: 'Ruta no encontrada' });
});

// Manejador de errores general
app.use((err, req, res, next) => {
  // JSON mal escrito en el cuerpo de la petición (RNF-06: respuestas inválidas)
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'El cuerpo de la petición no es un JSON válido' });
  }
  console.error(err);
  res.status(500).json({ error: 'Error interno del servidor' });
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Waya API corriendo en http://localhost:${PORT}`);
  console.log(`Documentación: http://localhost:${PORT}/api-docs`);
});
