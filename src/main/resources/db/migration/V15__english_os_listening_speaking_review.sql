-- English OS Milestone 5, 6, 7: Listening, Speaking & Weekly Review

CREATE TABLE english_listening_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    audio_url TEXT,
    transcript TEXT NOT NULL,
    mode VARCHAR(30) NOT NULL DEFAULT 'INTENSIVE',
    comprehension_score INTEGER,
    difficulty_tags VARCHAR(255),
    analysis_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_listening_user ON english_listening_records(user_id, created_at);

CREATE TABLE english_speaking_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    topic VARCHAR(255) NOT NULL,
    mode VARCHAR(30) NOT NULL DEFAULT 'FREE_TALK',
    transcript TEXT NOT NULL,
    duration_seconds INTEGER NOT NULL DEFAULT 0,
    self_rating INTEGER,
    attempt_number INTEGER NOT NULL DEFAULT 1,
    feedback_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_speaking_user ON english_speaking_records(user_id, created_at);

CREATE TABLE english_weekly_reviews (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    week_start DATE NOT NULL,
    week_end DATE NOT NULL,
    aggregated_metrics_json TEXT,
    generated_review_json TEXT,
    user_edited_content TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_english_weekly_reviews_user ON english_weekly_reviews(user_id, week_start);
