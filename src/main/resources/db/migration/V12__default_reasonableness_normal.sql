UPDATE transactions
SET reasonableness = 'NORMAL'
WHERE reasonableness IS NULL;

ALTER TABLE transactions
    ALTER COLUMN reasonableness SET DEFAULT 'NORMAL';
