-- V9__weekly_review_content.sql
-- Add full markdown content column to weekly_reviews
ALTER TABLE weekly_reviews ADD COLUMN IF NOT EXISTS content TEXT;
