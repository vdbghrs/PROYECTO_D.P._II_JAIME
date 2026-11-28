-- Clearly synthetic demonstration content. Do not use for production.
BEGIN;

INSERT INTO roles (code, name) VALUES
    ('visitor', 'Visitante'),
    ('registered_user', 'Usuario registrado'),
    ('business_manager', 'Responsable de negocio'),
    ('administrator', 'Administrador')
ON CONFLICT (code) DO NOTHING;

INSERT INTO permissions (code, description) VALUES
    ('browse_public_content', 'Consultar contenido publicado'),
    ('manage_own_profile', 'Editar el perfil propio'),
    ('manage_own_itineraries', 'Crear y editar itinerarios propios'),
    ('manage_own_reviews', 'Crear y editar reseñas propias'),
    ('manage_assigned_business', 'Gestionar negocios asignados'),
    ('moderate_content', 'Revisar reportes y moderar contenido'),
    ('manage_catalog', 'Administrar atractivos, negocios y categorías'),
    ('manage_users_roles', 'Administrar usuarios y roles')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE (r.code = 'visitor' AND p.code = 'browse_public_content')
   OR (r.code = 'registered_user' AND p.code IN ('browse_public_content', 'manage_own_profile', 'manage_own_itineraries', 'manage_own_reviews'))
   OR (r.code = 'business_manager' AND p.code IN ('browse_public_content', 'manage_own_profile', 'manage_own_itineraries', 'manage_own_reviews', 'manage_assigned_business'))
   OR (r.code = 'administrator' AND p.code IN ('browse_public_content', 'manage_own_profile', 'manage_own_itineraries', 'manage_own_reviews', 'manage_assigned_business', 'moderate_content', 'manage_catalog', 'manage_users_roles'))
ON CONFLICT DO NOTHING;

INSERT INTO categories (name, slug, description) VALUES
    ('Naturaleza', 'naturaleza', 'Lugares naturales y paisajes.'),
    ('Patrimonio cultural', 'patrimonio-cultural', 'Sitios de interés histórico y cultural.'),
    ('Hospedaje', 'hospedaje', 'Servicios de alojamiento.'),
    ('Gastronomía', 'gastronomia', 'Restaurantes y experiencias gastronómicas.')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO attractions (name, slug, summary, description, district, latitude, longitude, is_published)
VALUES ('Demo: Islas Uros', 'demo-islas-uros', 'Atractivo de demostración para pruebas locales.', 'Registro ficticio de muestra; confirmar datos antes de publicar.', 'Puno', -15.820000, -69.970000, true),
       ('Demo: Mirador de prueba', 'demo-mirador-prueba', 'Atractivo sintético de demostración.', 'Contenido de prueba, no constituye una ficha oficial.', 'Puno', -15.840000, -70.020000, true)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO businesses (name, slug, summary, description, address, district, is_published)
VALUES ('Demo: Hospedaje Lago', 'demo-hospedaje-lago', 'Negocio ficticio para probar el catálogo.', 'Datos de demostración sin relación con un negocio real.', 'Dirección de prueba, Puno', 'Puno', true),
       ('Demo: Cocina Altiplánica', 'demo-cocina-altiplanica', 'Negocio ficticio para probar categorías y reseñas.', 'Datos de demostración sin relación con un negocio real.', 'Dirección de prueba, Puno', 'Puno', true)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO attraction_categories (attraction_id, category_id)
SELECT a.id, c.id FROM attractions a CROSS JOIN categories c
WHERE a.slug = 'demo-islas-uros' AND c.slug IN ('naturaleza', 'patrimonio-cultural')
ON CONFLICT DO NOTHING;
INSERT INTO business_categories (business_id, category_id)
SELECT b.id, c.id FROM businesses b CROSS JOIN categories c
WHERE (b.slug = 'demo-hospedaje-lago' AND c.slug = 'hospedaje')
   OR (b.slug = 'demo-cocina-altiplanica' AND c.slug = 'gastronomia')
ON CONFLICT DO NOTHING;

COMMIT;
