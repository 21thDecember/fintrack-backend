-- V10__task_type.sql
-- Thêm cột phân loại loại công việc (TASK: Công việc chính, QUICK_NOTE: Việc vặt / Ghi chú nhanh)

ALTER TABLE tasks ADD COLUMN IF NOT EXISTS task_type VARCHAR(30) NOT NULL DEFAULT 'TASK';
CREATE INDEX IF NOT EXISTS idx_tasks_user_type ON tasks(user_id, task_type);
