-- auth-service owns identities (phone verified via WhatsApp), consents and device tokens.
-- Login challenges live in Redis (TTL), not here.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_user (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone_e164      VARCHAR(16)  NOT NULL UNIQUE,
    role            VARCHAR(16)  NOT NULL CHECK (role IN ('CONSUMER', 'PROVIDER', 'ADMIN', 'AGENT')),
    preferred_lang  VARCHAR(8)   NOT NULL DEFAULT 'hi',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_seen_at    TIMESTAMPTZ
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
