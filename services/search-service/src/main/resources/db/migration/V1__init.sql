-- search-service keeps a denormalised, PostGIS-indexed read model of providers,
-- built ONLY from events (provider.*, rating.updated, subscription.changed). Rebuildable at any time.
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE provider_index (
    provider_id        UUID PRIMARY KEY,
    category_ids       TEXT[] NOT NULL DEFAULT '{}',
    location           GEOGRAPHY(POINT, 4326),
    service_radius_km  NUMERIC(5,1) NOT NULL DEFAULT 5,
    available_now      BOOLEAN NOT NULL DEFAULT FALSE,
    last_active_at     TIMESTAMPTZ,
    verified           BOOLEAN NOT NULL DEFAULT FALSE,
    rating_avg         NUMERIC(3,2) NOT NULL DEFAULT 0,
    rating_count       INTEGER NOT NULL DEFAULT 0,
    plan_boost         NUMERIC(4,2) NOT NULL DEFAULT 0,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_provider_index_location ON provider_index USING GIST (location);
CREATE INDEX idx_provider_index_categories ON provider_index USING GIN (category_ids);
