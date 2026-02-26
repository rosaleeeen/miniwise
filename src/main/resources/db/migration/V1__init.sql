CREATE TABLE accounts (
                          id            UUID        PRIMARY KEY,
                          owner_id      TEXT        NOT NULL,
                          currency      CHAR(3)     NOT NULL CHECK (currency = UPPER(currency)),
                          kind          TEXT        NOT NULL CHECK (kind IN ('USER', 'INTERNAL', 'FEES')),
                          created_at    TIMESTAMPTZ NOT NULL,
                          bal_minor     BIGINT      NOT NULL CHECK (bal_minor >= 0),
                          CONSTRAINT    uq_accounts UNIQUE (owner_id, currency, kind)
);

CREATE TABLE transactions (
                              id          UUID        PRIMARY KEY,
                              idem_key    UUID        NOT NULL UNIQUE,
                              txn_status  TEXT        NOT NULL CHECK (txn_status IN ('PENDING', 'POSTED', 'REVERSED')),
                              kind        TEXT        NOT NULL CHECK (kind IN ('TRANSFER', 'FEE')),
                              txn_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE entries (
                         id               UUID        PRIMARY KEY,
                         acct_id          UUID        NOT NULL,
                         txn_id           UUID        NOT NULL,
                         amount_minor     BIGINT      NOT NULL CHECK (amount_minor <> 0),
                         FOREIGN KEY (acct_id) REFERENCES accounts(id),
                         FOREIGN KEY (txn_id) REFERENCES transactions(id)
);

CREATE TABLE transfer_details (
                        txn_id            UUID        PRIMARY KEY,
                        sender_acct_id    UUID        NOT NULL,
                        receiver_acct_id  UUID        NOT NULL,
                        amount_minor      BIGINT      NOT NULL CHECK (amount_minor > 0),
                        FOREIGN KEY (txn_id) REFERENCES transactions(id),
                        FOREIGN KEY (sender_acct_id) REFERENCES accounts(id),
                        FOREIGN KEY (receiver_acct_id) REFERENCES accounts(id)
);