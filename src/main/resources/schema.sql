-- Demo retail-bank schema. This file is also sent to Claude as the schema description,
-- so the comments matter: they tell the model what each column means.

CREATE TABLE customers (
    id          BIGINT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    city        VARCHAR(50)  NOT NULL,   -- UK city
    segment     VARCHAR(20)  NOT NULL,   -- RETAIL, PREMIER or BUSINESS
    joined_on   DATE         NOT NULL
);

CREATE TABLE accounts (
    id           BIGINT PRIMARY KEY,
    customer_id  BIGINT        NOT NULL REFERENCES customers(id),
    type         VARCHAR(20)   NOT NULL, -- CURRENT, SAVINGS or CREDIT_CARD
    currency     CHAR(3)       NOT NULL, -- ISO 4217, e.g. GBP
    balance      DECIMAL(12,2) NOT NULL,
    opened_on    DATE          NOT NULL
);

CREATE TABLE payments (
    id              BIGINT PRIMARY KEY,
    account_id      BIGINT        NOT NULL REFERENCES accounts(id), -- the paying account
    amount          DECIMAL(12,2) NOT NULL,  -- always positive, in the account currency
    scheme          VARCHAR(10)   NOT NULL,  -- FPS (Faster Payments), BACS, CHAPS or CARD
    status          VARCHAR(10)   NOT NULL,  -- COMPLETED, FAILED or PENDING
    failure_reason  VARCHAR(40),             -- set only when status = FAILED, e.g. INSUFFICIENT_FUNDS
    payee_name      VARCHAR(100)  NOT NULL,
    created_at      TIMESTAMP     NOT NULL
);

-- Read-only user for model-generated SQL (defence in depth on top of SqlGuard)
CREATE USER IF NOT EXISTS ANALYST PASSWORD 'analyst';
GRANT SELECT ON SCHEMA PUBLIC TO ANALYST;
