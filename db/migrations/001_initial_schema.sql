-- ExplorePuno database schema, PostgreSQL 16+
-- Apply with: docker compose exec -T db psql -U explorepuno -d explorepuno < db/migrations/001_initial_schema.sql

BEGIN;

CREATE TABLE roles (
    id smallint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code text NOT NULL UNIQUE,
    name text NOT NULL,
    CONSTRAINT roles_code_format CHECK (code ~ '^[a-z_]+$')
);

CREATE TABLE permissions (
    id smallint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code text NOT NULL UNIQUE,
    description text NOT NULL
);

CREATE TABLE role_permissions (
    role_id smallint NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id smallint NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    email text NOT NULL,
    password_hash text NOT NULL,
    display_name text NOT NULL,
    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT users_email_not_blank CHECK (length(trim(email)) > 0),
    CONSTRAINT users_display_name_not_blank CHECK (length(trim(display_name)) > 0)
);
CREATE UNIQUE INDEX users_email_lower_uq ON users (lower(email));

CREATE TABLE user_profiles (
    user_id uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    bio text,
    avatar_url text,
    preferred_language text NOT NULL DEFAULT 'es',
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT user_profiles_language_not_blank CHECK (length(trim(preferred_language)) > 0)
);

CREATE TABLE user_roles (
    user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id smallint NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
    assigned_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_id)
);
CREATE INDEX user_roles_role_idx ON user_roles (role_id, user_id);

CREATE TABLE categories (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL UNIQUE,
    slug text NOT NULL UNIQUE,
    description text,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT categories_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT categories_slug_format CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

CREATE TABLE attractions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL,
    slug text NOT NULL UNIQUE,
    summary text NOT NULL,
    description text,
    address text,
    district text,
    region text NOT NULL DEFAULT 'Puno',
    latitude numeric(9,6),
    longitude numeric(9,6),
    is_published boolean NOT NULL DEFAULT false,
    created_by uuid REFERENCES users(id) ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT attractions_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT attractions_summary_not_blank CHECK (length(trim(summary)) > 0),
    CONSTRAINT attractions_latitude_range CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),
    CONSTRAINT attractions_longitude_range CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180),
    CONSTRAINT attractions_coordinates_pair CHECK ((latitude IS NULL) = (longitude IS NULL))
);
CREATE INDEX attractions_published_name_idx ON attractions (name) WHERE is_published;
CREATE INDEX attractions_district_idx ON attractions (district);

CREATE TABLE businesses (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL,
    slug text NOT NULL UNIQUE,
    summary text NOT NULL,
    description text,
    address text,
    district text,
    phone text,
    website_url text,
    email text,
    latitude numeric(9,6),
    longitude numeric(9,6),
    is_published boolean NOT NULL DEFAULT false,
    created_by uuid REFERENCES users(id) ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT businesses_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT businesses_summary_not_blank CHECK (length(trim(summary)) > 0),
    CONSTRAINT businesses_latitude_range CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),
    CONSTRAINT businesses_longitude_range CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180),
    CONSTRAINT businesses_coordinates_pair CHECK ((latitude IS NULL) = (longitude IS NULL))
);
CREATE INDEX businesses_published_name_idx ON businesses (name) WHERE is_published;
CREATE INDEX businesses_district_idx ON businesses (district);

CREATE TABLE business_managers (
    business_id uuid NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    assigned_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (business_id, user_id)
);
CREATE INDEX business_managers_user_idx ON business_managers (user_id, business_id);

CREATE TABLE attraction_categories (
    attraction_id uuid NOT NULL REFERENCES attractions(id) ON DELETE CASCADE,
    category_id uuid NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (attraction_id, category_id)
);
CREATE INDEX attraction_categories_category_idx ON attraction_categories (category_id, attraction_id);

CREATE TABLE business_categories (
    business_id uuid NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    category_id uuid NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (business_id, category_id)
);
CREATE INDEX business_categories_category_idx ON business_categories (category_id, business_id);

CREATE TABLE itineraries (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title text NOT NULL,
    description text,
    itinerary_date date,
    is_public boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT itineraries_title_not_blank CHECK (length(trim(title)) > 0)
);
CREATE INDEX itineraries_user_date_idx ON itineraries (user_id, itinerary_date);
CREATE INDEX itineraries_public_date_idx ON itineraries (itinerary_date) WHERE is_public;

CREATE TABLE itinerary_stops (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    itinerary_id uuid NOT NULL REFERENCES itineraries(id) ON DELETE CASCADE,
    stop_order integer NOT NULL,
    attraction_id uuid REFERENCES attractions(id) ON DELETE RESTRICT,
    business_id uuid REFERENCES businesses(id) ON DELETE RESTRICT,
    planned_arrival time,
    notes text,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT itinerary_stops_order_positive CHECK (stop_order > 0),
    CONSTRAINT itinerary_stops_one_target CHECK ((attraction_id IS NOT NULL)::integer + (business_id IS NOT NULL)::integer = 1),
    CONSTRAINT itinerary_stops_order_uq UNIQUE (itinerary_id, stop_order)
);
CREATE INDEX itinerary_stops_attraction_idx ON itinerary_stops (attraction_id) WHERE attraction_id IS NOT NULL;
CREATE INDEX itinerary_stops_business_idx ON itinerary_stops (business_id) WHERE business_id IS NOT NULL;

CREATE TABLE favorites (
    user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    attraction_id uuid REFERENCES attractions(id) ON DELETE CASCADE,
    business_id uuid REFERENCES businesses(id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT favorites_one_target CHECK ((attraction_id IS NOT NULL)::integer + (business_id IS NOT NULL)::integer = 1)
);
CREATE UNIQUE INDEX favorites_user_attraction_uq ON favorites (user_id, attraction_id) WHERE attraction_id IS NOT NULL;
CREATE UNIQUE INDEX favorites_user_business_uq ON favorites (user_id, business_id) WHERE business_id IS NOT NULL;
CREATE INDEX favorites_user_created_idx ON favorites (user_id, created_at DESC);

CREATE TABLE reviews (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    attraction_id uuid REFERENCES attractions(id) ON DELETE CASCADE,
    business_id uuid REFERENCES businesses(id) ON DELETE CASCADE,
    rating smallint NOT NULL,
    comment text,
    status text NOT NULL DEFAULT 'published',
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT reviews_one_target CHECK ((attraction_id IS NOT NULL)::integer + (business_id IS NOT NULL)::integer = 1),
    CONSTRAINT reviews_rating_range CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT reviews_status_check CHECK (status IN ('pending', 'published', 'hidden', 'rejected'))
);
CREATE UNIQUE INDEX reviews_user_attraction_uq ON reviews (user_id, attraction_id) WHERE attraction_id IS NOT NULL;
CREATE UNIQUE INDEX reviews_user_business_uq ON reviews (user_id, business_id) WHERE business_id IS NOT NULL;
CREATE INDEX reviews_attraction_status_created_idx ON reviews (attraction_id, status, created_at DESC) WHERE attraction_id IS NOT NULL;
CREATE INDEX reviews_business_status_created_idx ON reviews (business_id, status, created_at DESC) WHERE business_id IS NOT NULL;
CREATE INDEX reviews_user_created_idx ON reviews (user_id, created_at DESC);

CREATE TABLE content_reports (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id uuid REFERENCES users(id) ON DELETE SET NULL,
    attraction_id uuid REFERENCES attractions(id) ON DELETE CASCADE,
    business_id uuid REFERENCES businesses(id) ON DELETE CASCADE,
    review_id uuid REFERENCES reviews(id) ON DELETE CASCADE,
    reason text NOT NULL,
    details text,
    status text NOT NULL DEFAULT 'open',
    resolved_by uuid REFERENCES users(id) ON DELETE SET NULL,
    resolution_note text,
    created_at timestamptz NOT NULL DEFAULT now(),
    resolved_at timestamptz,
    CONSTRAINT content_reports_one_target CHECK ((attraction_id IS NOT NULL)::integer + (business_id IS NOT NULL)::integer + (review_id IS NOT NULL)::integer = 1),
    CONSTRAINT content_reports_reason_not_blank CHECK (length(trim(reason)) > 0),
    CONSTRAINT content_reports_status_check CHECK (status IN ('open', 'in_review', 'resolved', 'dismissed'))
);
CREATE INDEX content_reports_queue_idx ON content_reports (status, created_at) WHERE status IN ('open', 'in_review');
CREATE INDEX content_reports_reporter_idx ON content_reports (reporter_id, created_at DESC);

-- These names document local schema history and make repeat application explicit.
CREATE TABLE schema_migrations (
    version text PRIMARY KEY,
    applied_at timestamptz NOT NULL DEFAULT now()
);
INSERT INTO schema_migrations (version) VALUES ('001_initial_schema');

COMMIT;
