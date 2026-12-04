ALTER TABLE transactions
    ADD COLUMN reasonableness VARCHAR(30);

CREATE INDEX idx_transactions_reasonableness ON transactions(reasonableness);
