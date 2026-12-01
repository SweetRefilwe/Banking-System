-- Banking System database schema (H2, JDBC)
-- The same statements are executed by DatabaseManager.initSchema() when the program starts.

CREATE TABLE IF NOT EXISTS customers (
    customer_id   VARCHAR(10)  PRIMARY KEY,
    first_name    VARCHAR(60)  NOT NULL,
    surname       VARCHAR(60)  NOT NULL,
    address       VARCHAR(200) NOT NULL,
    phone_number  VARCHAR(30)  NOT NULL,
    employed      BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number      VARCHAR(20)   PRIMARY KEY,
    customer_id         VARCHAR(10)   NOT NULL,
    account_type        VARCHAR(12)   NOT NULL CHECK (account_type IN ('SAVINGS', 'INVESTMENT', 'CHEQUE')),
    branch              VARCHAR(80)   NOT NULL,
    balance             DECIMAL(15,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    employer_name       VARCHAR(100),
    employer_address    VARCHAR(200),
    last_interest_month VARCHAR(7),
    CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id   INT           PRIMARY KEY,
    account_number   VARCHAR(20)   NOT NULL,
    transaction_type VARCHAR(12)   NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'INTEREST')),
    amount           DECIMAL(15,2) NOT NULL CHECK (amount > 0),
    description      VARCHAR(200),
    transaction_date TIMESTAMP     NOT NULL,
    balance_after    DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_number)
        REFERENCES accounts (account_number) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts (customer_id);
CREATE INDEX IF NOT EXISTS idx_transactions_account ON transactions (account_number);
