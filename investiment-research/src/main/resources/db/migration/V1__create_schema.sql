-- Stock snapshots: raw market data from external providers
CREATE TABLE stock_snapshot (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticker          VARCHAR(10)  NOT NULL,
    snapshot_date   DATE         NOT NULL,
    open_price      NUMERIC(18, 4) NOT NULL,
    close_price     NUMERIC(18, 4) NOT NULL,
    high_price      NUMERIC(18, 4) NOT NULL,
    low_price       NUMERIC(18, 4) NOT NULL,
    volume          BIGINT       NOT NULL,
    provider        VARCHAR(50)  NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_stock_snapshot_ticker_date UNIQUE (ticker, snapshot_date),
    CONSTRAINT chk_stock_snapshot_prices CHECK (
        high_price >= low_price AND open_price >= 0 AND close_price >= 0
    ),
    CONSTRAINT chk_stock_snapshot_volume CHECK (volume >= 0)
);

CREATE INDEX idx_stock_snapshot_ticker ON stock_snapshot (ticker);
CREATE INDEX idx_stock_snapshot_date ON stock_snapshot (snapshot_date DESC);
CREATE INDEX idx_stock_snapshot_ticker_date ON stock_snapshot (ticker, snapshot_date DESC);

COMMENT ON TABLE stock_snapshot IS 'Historical OHLCV snapshots. One row per ticker per day. Partition-ready by snapshot_date.';

-- Derived ML features: separated from raw snapshots for independent evolution
CREATE TABLE stock_feature (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticker          VARCHAR(10)  NOT NULL,
    snapshot_date   DATE         NOT NULL,
    sma_7           NUMERIC(18, 6),
    sma_30          NUMERIC(18, 6),
    ema_7           NUMERIC(18, 6),
    ema_30          NUMERIC(18, 6),
    return_7_days   NUMERIC(18, 6),
    return_30_days  NUMERIC(18, 6),
    volatility      NUMERIC(18, 6),
    daily_amplitude NUMERIC(18, 6),
    average_volume  NUMERIC(18, 6),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_stock_feature_ticker_date UNIQUE (ticker, snapshot_date)
);

CREATE INDEX idx_stock_feature_ticker ON stock_feature (ticker);
CREATE INDEX idx_stock_feature_ticker_date ON stock_feature (ticker, snapshot_date DESC);

COMMENT ON TABLE stock_feature IS 'Computed technical indicators for ML pipeline consumption.';

-- Process execution audit trail
CREATE TABLE process_execution (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_date    DATE         NOT NULL,
    status            VARCHAR(30)  NOT NULL,
    total_stocks      INT          NOT NULL,
    processed_stocks  INT          NOT NULL DEFAULT 0,
    failed_stocks     INT          NOT NULL DEFAULT 0,
    started_at        TIMESTAMPTZ  NOT NULL,
    finished_at       TIMESTAMPTZ,
    correlation_id    VARCHAR(100) NOT NULL,
    error_message     TEXT,

    CONSTRAINT uk_process_execution_date UNIQUE (execution_date)
);

CREATE INDEX idx_process_execution_started ON process_execution (started_at DESC);
CREATE INDEX idx_process_execution_correlation ON process_execution (correlation_id);

COMMENT ON TABLE process_execution IS 'Daily collection job audit. Unique per execution_date ensures idempotency at process level.';

-- Provider-level execution details
CREATE TABLE provider_execution (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    process_execution_id  UUID         NOT NULL REFERENCES process_execution(id) ON DELETE CASCADE,
    ticker                VARCHAR(10)  NOT NULL,
    provider              VARCHAR(50)  NOT NULL,
    status                VARCHAR(20)  NOT NULL,
    response_time_ms      BIGINT       NOT NULL,
    error_message         TEXT,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_provider_execution_process ON provider_execution (process_execution_id);
CREATE INDEX idx_provider_execution_ticker ON provider_execution (ticker);
CREATE INDEX idx_provider_execution_provider ON provider_execution (provider, status);

COMMENT ON TABLE provider_execution IS 'Per-ticker provider attempt log for observability and SLA tracking.';
