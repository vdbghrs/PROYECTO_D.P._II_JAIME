require('dotenv').config();
const express = require('express');
const cors = require('cors');
const swaggerUi = require('swagger-ui-express');
const YAML = require('yamljs');
const path = require('path');

const lugaresRoutes = require('./routes/lugares.routes');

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

// 404 para cualquier ruta no definida
app.use((req, res) => {
  res.status(404).json({ error: 'Ruta no encontrada' });
});

// Manejador de errores general
app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ error: 'Error interno del servidor' });
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Waya API corriendo en http://localhost:${PORT}`);
  console.log(`Documentación: http://localhost:${PORT}/api-docs`);
});
