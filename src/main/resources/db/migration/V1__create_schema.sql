CREATE TABLE accounts (
    id          BIGSERIAL      PRIMARY KEY,
    owner_name  VARCHAR(100)   NOT NULL,
    currency    VARCHAR(3)     NOT NULL,
    balance     NUMERIC(19, 2) NOT NULL DEFAULT 0 CHECK (balance >= 0),
    version     BIGINT         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE transfers (
    id               BIGSERIAL      PRIMARY KEY,
    from_account_id  BIGINT         NOT NULL REFERENCES accounts (id),
    to_account_id    BIGINT         NOT NULL REFERENCES accounts (id),
    amount           NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    currency         VARCHAR(3)     NOT NULL,
    idempotency_key  VARCHAR(64)    NOT NULL UNIQUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CHECK (from_account_id <> to_account_id)
);

CREATE INDEX idx_transfers_from ON transfers (from_account_id, created_at DESC);
CREATE INDEX idx_transfers_to   ON transfers (to_account_id, created_at DESC);