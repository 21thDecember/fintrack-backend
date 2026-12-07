-- English OS: Foundation & Vocabulary Spaced Repetition Tables

CREATE TABLE english_goals (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    target_type VARCHAR(30) NOT NULL DEFAULT 'WEEKLY_MINUTES',
    target_value INTEGER NOT NULL DEFAULT 120,
    target_unit VARCHAR(30) NOT NULL DEFAULT 'MINUTES',
    start_date DATE,
    target_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_goals_user_status ON english_goals(user_id, status);

CREATE TABLE english_resources (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    resource_type VARCHAR(30) NOT NULL DEFAULT 'ARTICLE',
    url TEXT,
    content_text TEXT,
    author VARCHAR(150),
    estimated_level VARCHAR(20),
    tags VARCHAR(500),
    notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_resources_user_type ON english_resources(user_id, resource_type);

CREATE TABLE english_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    skill VARCHAR(30) NOT NULL,
    mode VARCHAR(30) NOT NULL DEFAULT 'EXTENSIVE',
    title VARCHAR(255) NOT NULL,
    goal_id UUID REFERENCES english_goals(id) ON DELETE SET NULL,
    resource_id UUID REFERENCES english_resources(id) ON DELETE SET NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    duration_seconds INTEGER NOT NULL DEFAULT 0,
    self_rating INTEGER,
    difficulty VARCHAR(20),
    outcome_notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'STARTED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_sessions_user_skill ON english_sessions(user_id, skill, completed_at);
CREATE INDEX idx_english_sessions_resource ON english_sessions(resource_id);

CREATE TABLE english_vocabulary_items (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    term VARCHAR(255) NOT NULL,
    normalized_term VARCHAR(255) NOT NULL,
    item_type VARCHAR(30) NOT NULL DEFAULT 'WORD',
    pronunciation_text VARCHAR(150),
    definition_english TEXT,
    meaning_vietnamese TEXT,
    example_sentence TEXT,
    learner_example TEXT,
    source_resource_id UUID REFERENCES english_resources(id) ON DELETE SET NULL,
    source_session_id UUID REFERENCES english_sessions(id) ON DELETE SET NULL,
    tags VARCHAR(500),
    level VARCHAR(20),
    confidence INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    next_review_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    interval_days INTEGER NOT NULL DEFAULT 0,
    review_count INTEGER NOT NULL DEFAULT 0,
    lapse_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_vocab_review_queue ON english_vocabulary_items(user_id, status, next_review_at);
CREATE INDEX idx_english_vocab_term ON english_vocabulary_items(user_id, normalized_term);

CREATE TABLE english_vocabulary_review_events (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    vocabulary_item_id UUID NOT NULL REFERENCES english_vocabulary_items(id) ON DELETE CASCADE,
    session_id UUID REFERENCES english_sessions(id) ON DELETE SET NULL,
    review_mode VARCHAR(30) NOT NULL DEFAULT 'EN_TO_MEANING',
    result VARCHAR(20) NOT NULL,
    reviewed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    next_review_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_english_vocab_events_item ON english_vocabulary_review_events(vocabulary_item_id, reviewed_at);
