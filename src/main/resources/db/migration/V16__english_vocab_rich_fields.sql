ALTER TABLE english_vocabulary_items
    ADD COLUMN IF NOT EXISTS part_of_speech VARCHAR(50),
    ADD COLUMN IF NOT EXISTS collocations TEXT,
    ADD COLUMN IF NOT EXISTS word_family TEXT,
    ADD COLUMN IF NOT EXISTS synonyms TEXT;
