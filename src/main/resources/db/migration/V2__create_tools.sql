CREATE TABLE tools (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100)    NOT NULL,
    abbr          VARCHAR(5)      NOT NULL,
    total_seats   INTEGER         NOT NULL DEFAULT 0,
    cost_monthly  NUMERIC(10,2)   NOT NULL DEFAULT 0,
    renewal_date  DATE,
    status        VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    website_url   VARCHAR(255),
    created_at    TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tools_status       ON tools(status);
CREATE INDEX idx_tools_renewal_date ON tools(renewal_date);
