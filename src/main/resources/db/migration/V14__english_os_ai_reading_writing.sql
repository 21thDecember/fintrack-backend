-- English OS Milestone 3 & 4: AI Interactions, Reading, Writing & Error Bank

CREATE TABLE english_ai_interactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    task VARCHAR(50) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    model VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    duration_ms BIGINT NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_ai_interactions_user ON english_ai_interactions(user_id, created_at);

CREATE TABLE english_reading_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    session_id UUID REFERENCES english_sessions(id) ON DELETE SET NULL,
    resource_id UUID REFERENCES english_resources(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    source_text TEXT NOT NULL,
    reading_purpose VARCHAR(30) NOT NULL DEFAULT 'GENERAL',
    summary TEXT,
    quiz_json TEXT,
    comprehension_score INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_reading_user ON english_reading_records(user_id, created_at);

CREATE TABLE english_writing_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    session_id UUID REFERENCES english_sessions(id) ON DELETE SET NULL,
    writing_type VARCHAR(40) NOT NULL DEFAULT 'JOURNAL',
    prompt TEXT,
    original_draft TEXT NOT NULL,
    corrected_draft TEXT,
    improved_draft TEXT,
    feedback_json TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_writing_user ON english_writing_records(user_id, created_at);

CREATE TABLE english_grammar_errors (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    writing_record_id UUID REFERENCES english_writing_records(id) ON DELETE SET NULL,
    category VARCHAR(40) NOT NULL DEFAULT 'GRAMMAR',
    original_text TEXT NOT NULL,
    corrected_text TEXT NOT NULL,
    explanation TEXT,
    practice_topic VARCHAR(150),
    occurrence_count INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_grammar_errors_user ON english_grammar_errors(user_id, status);
