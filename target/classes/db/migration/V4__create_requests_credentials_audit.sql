CREATE TABLE requests (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tool_id     UUID            NOT NULL REFERENCES tools(id) ON DELETE CASCADE,
    reason      TEXT            NOT NULL,
    status      VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    reviewed_by UUID            REFERENCES users(id),
    reviewed_at TIMESTAMP,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_requests_user_id ON requests(user_id);
CREATE INDEX idx_requests_status  ON requests(status);

-- ----------------------------------------------------------------

CREATE TABLE credentials (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tool_id         UUID            NOT NULL REFERENCES tools(id) ON DELETE CASCADE,
    key_name        VARCHAR(100)    NOT NULL,
    encrypted_value TEXT            NOT NULL,
    owner_id        UUID            REFERENCES users(id),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_credentials_tool_id ON credentials(tool_id);

-- ----------------------------------------------------------------

CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id    UUID            REFERENCES users(id),
    actor_name  VARCHAR(150),
    action      VARCHAR(100)    NOT NULL,
    resource    VARCHAR(255),
    type        VARCHAR(20)     NOT NULL DEFAULT 'INFO',
    ip_address  VARCHAR(50),
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_actor_id  ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);
