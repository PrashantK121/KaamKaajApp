-- Local only: one database + user per service (same layout as RDS in AWS, see infra/modules/data).
CREATE USER auth WITH PASSWORD 'auth';         CREATE DATABASE auth OWNER auth;
CREATE USER provider WITH PASSWORD 'provider'; CREATE DATABASE provider OWNER provider;
CREATE USER catalog WITH PASSWORD 'catalog';   CREATE DATABASE catalog OWNER catalog;
CREATE USER search WITH PASSWORD 'search';     CREATE DATABASE search OWNER search;
CREATE USER review WITH PASSWORD 'review';     CREATE DATABASE review OWNER review;
CREATE USER payment WITH PASSWORD 'payment';   CREATE DATABASE payment OWNER payment;
-- Extensions need superuser: create them up front so Flyway (as the service user) can run.
\c search
CREATE EXTENSION IF NOT EXISTS postgis;
\c auth
CREATE EXTENSION IF NOT EXISTS pgcrypto;
\c provider
CREATE EXTENSION IF NOT EXISTS pgcrypto;
\c catalog
CREATE EXTENSION IF NOT EXISTS pgcrypto;
\c review
CREATE EXTENSION IF NOT EXISTS pgcrypto;
\c payment
CREATE EXTENSION IF NOT EXISTS pgcrypto;
