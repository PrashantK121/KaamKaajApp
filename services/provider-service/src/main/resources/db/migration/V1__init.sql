-- provider-service owns provider profiles. No foreign keys to other services' data
-- (user_id -> auth-service, category_id -> catalog-service are plain references).
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE provider (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID NOT NULL UNIQUE,
    display_name         VARCHAR(120) NOT NULL,
    phone_e164           VARCHAR(16)  NOT NULL,
    locality             VARCHAR(200),
    lat                  DOUBLE PRECISION,
    lng                  DOUBLE PRECISION,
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
    plan_id              VARCHAR(32) NOT NULL DEFAULT 'FREE', -- copied from subscription.changed events
    rating_avg           NUMERIC(3,2) NOT NULL DEFAULT 0,     -- copied from rating.updated events
    rating_count         INTEGER NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_provider_last_active ON provider (last_active_at);

CREATE TABLE provider_category (
    provider_id  UUID        NOT NULL REFERENCES provider(id) ON DELETE CASCADE,
    category_id  VARCHAR(64) NOT NULL,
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
