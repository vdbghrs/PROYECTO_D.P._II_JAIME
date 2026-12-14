-- Usuarios de demostración (solo para pruebas locales; NO usar en producción).
-- Contraseña de los tres: Demo1234
-- La contraseña NO se guarda en texto claro: se guarda su hash bcrypt (RNF-04).
-- Requiere antes: db/seeds/001_demo_data.sql (roles) y 003_usuarios_waya.sql.

BEGIN;

INSERT INTO users (id, email, password_hash, display_name) VALUES
  ('11111111-1111-1111-1111-111111111111', 'turista@waya.pe',
   '$2a$10$aXiruZ7rgJ6IuqIdZBEvSOM1eBptbhujphkEKXqIlSYllHgmWC8RG', 'Turista Demo'),
  ('22222222-2222-2222-2222-222222222222', 'negocio@waya.pe',
   '$2a$10$aXiruZ7rgJ6IuqIdZBEvSOM1eBptbhujphkEKXqIlSYllHgmWC8RG', 'Responsable Demo'),
  ('33333333-3333-3333-3333-333333333333', 'admin@waya.pe',
   '$2a$10$aXiruZ7rgJ6IuqIdZBEvSOM1eBptbhujphkEKXqIlSYllHgmWC8RG', 'Administrador Demo')
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON
     (u.email = 'turista@waya.pe' AND r.code = 'registered_user')
  OR (u.email = 'negocio@waya.pe' AND r.code = 'business_manager')
  OR (u.email = 'admin@waya.pe'   AND r.code = 'administrator')
ON CONFLICT DO NOTHING;

-- El responsable demo administra el "Demo: Restaurante Altiplano" (lugar 6)
INSERT INTO lugar_responsables (user_id, lugar_id)
VALUES ('22222222-2222-2222-2222-222222222222', 6)
ON CONFLICT DO NOTHING;

-- Dos reseñas de ejemplo para que el promedio no salga vacío
INSERT INTO resenas (user_id, lugar_id, puntuacion, comentario) VALUES
  ('22222222-2222-2222-2222-222222222222', 1, 5, 'Muy bonito, ir temprano y con bloqueador.'),
  ('33333333-3333-3333-3333-333333333333', 1, 4, 'Vale la pena, aunque es bastante turístico.')
ON CONFLICT DO NOTHING;

COMMIT;
