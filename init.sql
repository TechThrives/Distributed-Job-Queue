-- Distributed Job Queue — Database Setup
-- Run this manually against PostgreSQL before starting the application.
-- (Hibernate ddl-auto is set to validate, so the table must exist.)

CREATE TABLE IF NOT EXISTS job (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_type        VARCHAR(50) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'QUEUED',
    retry_count     INT NOT NULL DEFAULT 0,
    max_retries     INT NOT NULL DEFAULT 3,
    payload         JSONB NOT NULL DEFAULT '{}',
    result          JSONB,
    failure_reason  TEXT,
    locked_by       VARCHAR(100),
    locked_at       TIMESTAMP,
    next_retry_at   TIMESTAMP,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_job_status ON job(status);
