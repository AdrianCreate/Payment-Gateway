CREATE TABLE idempotency_keys
(
    id              UUID PRIMARY KEY,
    idempotency_key TEXT        NOT NULL,
    request_hash    TEXT        NOT NULL,
    request_path    TEXT        NOT NULL,
    response_code   INT,
    response_body   TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    locked_at       TIMESTAMPTZ          DEFAULT now(),
    payment_id      UUID REFERENCES payments (id)
);

CREATE UNIQUE INDEX idempotency_key_request_path_idx
    ON idempotency_keys (idempotency_key, request_path);

CREATE INDEX idempotency_keys_payment_id_idx
    ON idempotency_keys (payment_id);