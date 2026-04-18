CREATE TABLE licenses (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID            NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tool_id        UUID            NOT NULL REFERENCES tools(id) ON DELETE CASCADE,
    assigned_at    TIMESTAMP       NOT NULL DEFAULT NOW(),
    last_active_at TIMESTAMP,
    status         VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    assigned_by    UUID            REFERENCES users(id),
    revoked_at     TIMESTAMP,
    revoked_by     UUID            REFERENCES users(id),
    UNIQUE(user_id, tool_id)
);

CREATE INDEX idx_licenses_user_id        ON licenses(user_id);
CREATE INDEX idx_licenses_tool_id        ON licenses(tool_id);
CREATE INDEX idx_licenses_status         ON licenses(status);
CREATE INDEX idx_licenses_last_active_at ON licenses(last_active_at);
