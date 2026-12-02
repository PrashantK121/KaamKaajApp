-- KaamKaaj initial schema (directory model — no bookings).
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_user (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone_e164      VARCHAR(16)  NOT NULL UNIQUE,      -- verified via WhatsApp
    role            VARCHAR(16)  NOT NULL CHECK (role IN ('CONSUMER', 'PROVIDER', 'ADMIN', 'AGENT')),
    preferred_lang  VARCHAR(8)   NOT NULL DEFAULT 'hi',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_seen_at    TIMESTAMPTZ
);

CREATE TABLE category (
    id         VARCHAR(64) PRIMARY KEY,
    name_en    VARCHAR(100) NOT NULL,
    name_hi    VARCHAR(100) NOT NULL,
    icon_key   VARCHAR(64),
    synonyms   TEXT[]       NOT NULL DEFAULT '{}',     -- used by AI category matcher
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE provider (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID NOT NULL UNIQUE REFERENCES app_user(id),
    display_name         VARCHAR(120) NOT NULL,
    locality             VARCHAR(200),
    location             GEOGRAPHY(POINT, 4326),
    service_radius_km    NUMERIC(5,1) NOT NULL DEFAULT 5,
    experience_years     SMALLINT,
    photo_key            VARCHAR(300),
    id_photo_key         VARCHAR(300),                 -- no Aadhaar numbers stored
    verification_status  VARCHAR(16) NOT NULL DEFAULT 'PENDING'
                         CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    onboarding_channel   VARCHAR(16) NOT NULL DEFAULT 'VOICE' CHECK (onboarding_channel IN ('VOICE', 'MANUAL', 'AGENT')),
    available_now        BOOLEAN NOT NULL DEFAULT FALSE,
    available_until      TIMESTAMPTZ,
    last_active_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    rating_avg           NUMERIC(3,2) NOT NULL DEFAULT 0,
    rating_count         INTEGER NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_provider_location ON provider USING GIST (location);
CREATE INDEX idx_provider_last_active ON provider (last_active_at);

CREATE TABLE provider_category (
    provider_id  UUID        NOT NULL REFERENCES provider(id) ON DELETE CASCADE,
    category_id  VARCHAR(64) NOT NULL REFERENCES category(id),
    PRIMARY KEY (provider_id, category_id)
);

CREATE TABLE business_hours (
    provider_id  UUID     NOT NULL REFERENCES provider(id) ON DELETE CASCADE,
    day_of_week  SMALLINT NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    opens_at     TIME     NOT NULL,
    closes_at    TIME     NOT NULL,
    PRIMARY KEY (provider_id, day_of_week, opens_at)
);

CREATE TABLE rate_card_item (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id  UUID NOT NULL REFERENCES provider(id) ON DELETE CASCADE,
    label        VARCHAR(120) NOT NULL,
    amount_inr   NUMERIC(10,2) NOT NULL,
    unit         VARCHAR(8) NOT NULL CHECK (unit IN ('VISIT', 'HOUR', 'DAY', 'JOB'))
);

CREATE TABLE category_request (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id          UUID NOT NULL REFERENCES provider(id),
    spoken_text          TEXT NOT NULL,
    language             VARCHAR(8) NOT NULL DEFAULT 'hi',
    status               VARCHAR(16) NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING', 'APPROVED', 'MAPPED', 'REJECTED')),
    resolved_category_id VARCHAR(64) REFERENCES category(id),
    resolved_by          UUID REFERENCES app_user(id),
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_at          TIMESTAMPTZ
);

CREATE TABLE contact_event (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consumer_id  UUID NOT NULL REFERENCES app_user(id),
    provider_id  UUID NOT NULL REFERENCES provider(id),
    channel      VARCHAR(16) NOT NULL CHECK (channel IN ('CALL', 'WHATSAPP')),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_contact_pair ON contact_event (consumer_id, provider_id, created_at);

CREATE TABLE rating (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consumer_id  UUID NOT NULL REFERENCES app_user(id),
    provider_id  UUID NOT NULL REFERENCES provider(id),
    stars        SMALLINT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment      TEXT,
    tags         TEXT[] NOT NULL DEFAULT '{}',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE report (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id  UUID NOT NULL REFERENCES app_user(id),
    provider_id  UUID NOT NULL REFERENCES provider(id),
    reason       VARCHAR(32) NOT NULL,
    details      TEXT,
    status       VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE plan (
    id                VARCHAR(32) PRIMARY KEY,           -- FREE, BASIC, PRO, MAX_PRO
    name              VARCHAR(64) NOT NULL,
    price_inr_month   NUMERIC(10,2) NOT NULL,
    max_categories    INTEGER,                           -- NULL = unlimited
    max_radius_km     NUMERIC(5,1) NOT NULL,
    max_photos        INTEGER NOT NULL,
    verified_badge    BOOLEAN NOT NULL DEFAULT FALSE,
    rank_boost        NUMERIC(4,2) NOT NULL DEFAULT 0,
    active            BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE subscription (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id            UUID NOT NULL REFERENCES provider(id),
    plan_id                VARCHAR(32) NOT NULL REFERENCES plan(id),
    status                 VARCHAR(16) NOT NULL CHECK (status IN ('TRIAL', 'ACTIVE', 'PAST_DUE', 'LAPSED', 'CANCELLED')),
    current_period_start   TIMESTAMPTZ NOT NULL,
    current_period_end     TIMESTAMPTZ NOT NULL,
    razorpay_subscription_id VARCHAR(64),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE consent_record (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES app_user(id),
    purpose     VARCHAR(32) NOT NULL,                    -- VOICE_RECORDING, LOCATION, ID_PHOTO, PUBLIC_PHONE
    version     VARCHAR(16) NOT NULL,
    granted     BOOLEAN NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE device_token (
    user_id     UUID NOT NULL REFERENCES app_user(id),
    fcm_token   VARCHAR(255) NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, fcm_token)
);

-- Seed data
INSERT INTO category (id, name_en, name_hi, icon_key, synonyms) VALUES
  ('electrician', 'Electrician', 'बिजली मिस्त्री', 'bolt',     '{"bijli wala","wiring"}'),
  ('plumber',     'Plumber',     'प्लंबर',         'pipe',     '{"nal wala","pani ki pipe"}'),
  ('house-help',  'House help',  'घरेलू सहायक',    'broom',    '{"kaamwali","bai","safai"}'),
  ('delivery',    'Delivery',    'डिलीवरी',        'package',  '{"parcel","saman pahunchana"}'),
  ('carpenter',   'Carpenter',   'बढ़ई',           'saw',      '{"mistri","furniture"}'),
  ('painter',     'Painter',     'पेंटर',          'brush',    '{"rang","putai"}');

INSERT INTO plan (id, name, price_inr_month, max_categories, max_radius_km, max_photos, verified_badge, rank_boost) VALUES
  ('FREE',    'Free',    0, 1,    3,  1,  FALSE, 0),
  ('BASIC',   'Basic',   0, 2,    10, 3,  TRUE,  0),
  ('PRO',     'Pro',     0, 4,    20, 10, TRUE,  0.5),
  ('MAX_PRO', 'Max Pro', 0, NULL, 50, 25, TRUE,  1.0);   -- prices TBD (docs/SUBSCRIPTIONS.md)
