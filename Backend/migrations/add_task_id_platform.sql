-- Migration: Thêm task_id_platfrom và sửa lại schema tasks
-- Chạy file này nếu bảng tasks đã tồn tại

-- Bước 1: Thêm cột mới
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS task_id_platfrom VARCHAR(255);

-- Bước 2: Thêm unique constraint cho task_id_platfrom
ALTER TABLE tasks ADD CONSTRAINT unique_task_id_platfrom UNIQUE (task_id_platfrom);

-- Bước 3: Thêm index để tăng tốc độ query
CREATE INDEX IF NOT EXISTS idx_tasks_platform ON tasks(task_id_platfrom, user_id);

-- Bước 4: Nếu bảng task_employee đã tồn tại và task_id đang là VARCHAR
-- Cần convert sang UUID
-- ALTER TABLE task_employee ALTER COLUMN task_id TYPE uuid USING task_id::uuid;

-- Lưu ý: 
-- - task_id hiện là PRIMARY KEY kiểu UUID, tự động generate
-- - task_id_platfrom lưu ID từ platform (ví dụ: "clickup_86evhma0n")
-- - Không cần migrate dữ liệu cũ vì đây là feature mới

