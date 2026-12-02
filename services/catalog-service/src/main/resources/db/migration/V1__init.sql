-- catalog-service owns categories and the category-request support queue.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE category (
    id         VARCHAR(64) PRIMARY KEY,
    name_en    VARCHAR(100) NOT NULL,
    name_hi    VARCHAR(100) NOT NULL,
    icon_key   VARCHAR(64),
    synonyms   TEXT[]       NOT NULL DEFAULT '{}',     -- used by the AI category matcher
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE category_request (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id          UUID NOT NULL,                -- provider-service reference
    spoken_text          TEXT NOT NULL,
    language             VARCHAR(8) NOT NULL DEFAULT 'hi',
    status               VARCHAR(16) NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING', 'APPROVED', 'MAPPED', 'REJECTED')),
    resolved_category_id VARCHAR(64) REFERENCES category(id),
    resolved_by          UUID,                         -- admin user id (auth-service)
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_at          TIMESTAMPTZ
);
CREATE INDEX idx_category_request_status ON category_request (status, created_at);

INSERT INTO category (id, name_en, name_hi, icon_key, synonyms) VALUES
  ('electrician', 'Electrician', 'बिजली मिस्त्री', 'bolt',     '{"bijli wala","wiring"}'),
  ('plumber',     'Plumber',     'प्लंबर',         'pipe',     '{"nal wala","pani ki pipe"}'),
  ('house-help',  'House help',  'घरेलू सहायक',    'broom',    '{"kaamwali","bai","safai"}'),
  ('delivery',    'Delivery',    'डिलीवरी',        'package',  '{"parcel","saman pahunchana"}'),
  ('carpenter',   'Carpenter',   'बढ़ई',           'saw',      '{"mistri","furniture"}'),
  ('painter',     'Painter',     'पेंटर',          'brush',    '{"rang","putai"}');
