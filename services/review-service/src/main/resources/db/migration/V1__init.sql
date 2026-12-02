-- review-service owns contact events (Call/WhatsApp taps), ratings (gated by contact) and reports.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE contact_event (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consumer_id  UUID NOT NULL,
    provider_id  UUID NOT NULL,
    channel      VARCHAR(16) NOT NULL CHECK (channel IN ('CALL', 'WHATSAPP')),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_contact_pair ON contact_event (consumer_id, provider_id, created_at);

CREATE TABLE rating (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consumer_id  UUID NOT NULL,
    provider_id  UUID NOT NULL,
    stars        SMALLINT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment      TEXT,
    tags         TEXT[] NOT NULL DEFAULT '{}',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_rating_provider ON rating (provider_id, created_at);

CREATE TABLE report (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id  UUID NOT NULL,
    provider_id  UUID NOT NULL,
    reason       VARCHAR(32) NOT NULL,
    details      TEXT,
    status       VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
