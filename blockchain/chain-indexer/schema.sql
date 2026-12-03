-- transfers table: stores on-chain ERC20 transfer records
-- each transfer = one row

-- 先删掉可能残留的旧表，保证可重复执行
DROP TABLE IF EXISTS transfers CASCADE;

CREATE TABLE transfers (
    id            BIGSERIAL    PRIMARY KEY,                       -- auto-increment primary key
    block_number  BIGINT       NOT NULL,                          -- block number
    token_address TEXT         NOT NULL,                          -- token contract address
    token_symbol  TEXT,                                           -- token symbol (USDC etc.), nullable
    from_addr     TEXT         NOT NULL,                          -- sender address
    to_addr       TEXT         NOT NULL,                          -- receiver address
    value_raw     NUMERIC      NOT NULL,                          -- amount in smallest unit (fits huge numbers)
    tx_hash       TEXT         NOT NULL,                          -- transaction hash
    log_index     INT          NOT NULL,                          -- log index within the block
    block_time    TIMESTAMPTZ  NOT NULL,                          -- block timestamp
    created_at    TIMESTAMPTZ  DEFAULT now(),                     -- inserted time, defaults to now
    UNIQUE (tx_hash, log_index)                                    -- no duplicate: same tx + same log only once
);

-- indexes for fast lookup by address / by block
CREATE INDEX idx_transfers_from  ON transfers (from_addr);
CREATE INDEX idx_transfers_to    ON transfers (to_addr);
CREATE INDEX idx_transfers_block ON transfers (block_number);
