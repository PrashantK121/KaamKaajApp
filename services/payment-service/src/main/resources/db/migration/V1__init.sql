-- payment-service owns plans, provider subscriptions and payment records (Razorpay).
-- Consumers never pay. Plan limits are data, tunable without a release.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE plan (
    id                VARCHAR(32) PRIMARY KEY,           -- FREE, BASIC, PRO, MAX_PRO
    name              VARCHAR(64) NOT NULL,
    price_inr_month   NUMERIC(10,2) NOT NULL,
    max_categories    INTEGER,                           -- NULL = unlimited
    max_radius_km     NUMERIC(5,1) NOT NULL,
    max_photos        INTEGER NOT NULL,
    verified_badge    BOOLEAN NOT NULL DEFAULT FALSE,
    rank_boost        NUMERIC(4,2) NOT NULL DEFAULT 0,
    razorpay_plan_id  VARCHAR(64),
    active            BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE subscription (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id              UUID NOT NULL,              -- provider-service reference
    plan_id                  VARCHAR(32) NOT NULL REFERENCES plan(id),
    status                   VARCHAR(16) NOT NULL CHECK (status IN ('TRIAL', 'ACTIVE', 'PAST_DUE', 'LAPSED', 'CANCELLED')),
    current_period_start     TIMESTAMPTZ NOT NULL,
    current_period_end       TIMESTAMPTZ NOT NULL,
    razorpay_subscription_id VARCHAR(64),
    created_at               TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at               TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_subscription_current ON subscription (provider_id) WHERE status IN ('TRIAL', 'ACTIVE', 'PAST_DUE');

CREATE TABLE payment (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id      UUID NOT NULL REFERENCES subscription(id),
    razorpay_payment_id  VARCHAR(64) UNIQUE,
    amount_inr           NUMERIC(10,2) NOT NULL,
    status               VARCHAR(16) NOT NULL,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Razorpay webhook idempotency
CREATE TABLE processed_webhook (
    event_id     VARCHAR(64) PRIMARY KEY,
    received_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO plan (id, name, price_inr_month, max_categories, max_radius_km, max_photos, verified_badge, rank_boost) VALUES
  ('FREE',    'Free',    0, 1,    3,  1,  FALSE, 0),
  ('BASIC',   'Basic',   0, 2,    10, 3,  TRUE,  0),
  ('PRO',     'Pro',     0, 4,    20, 10, TRUE,  0.5),
  ('MAX_PRO', 'Max Pro', 0, NULL, 50, 25, TRUE,  1.0);   -- prices TBD (docs/SUBSCRIPTIONS.md)
