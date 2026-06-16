-- Migration: Thêm user_id, platform, uid_platform vào bảng employees
-- Chạy file này để cập nhật schema cho employee management

-- Bước 1: Thêm cột user_id
ALTER TABLE employees ADD COLUMN IF NOT EXISTS user_id uuid;

-- Bước 2: Thêm cột platform (1=Telegram, 2=Zalo)
ALTER TABLE employees ADD COLUMN IF NOT EXISTS platform INTEGER;

-- Bước 3: Thêm cột uid_platform (UID của user trên platform)
ALTER TABLE employees ADD COLUMN IF NOT EXISTS uid_platform uuid;

-- Bước 4: Thêm foreign key constraint cho user_id
ALTER TABLE employees 
ADD CONSTRAINT fk_employee_user 
FOREIGN KEY (user_id) 
REFERENCES users (id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- Bước 5: Thêm unique constraint để tránh duplicate (user_id + uid_platform)
ALTER TABLE employees 
ADD CONSTRAINT unique_user_uid_platform 
UNIQUE (user_id, uid_platform);

-- Bước 6: Thêm index để tăng tốc độ query
CREATE INDEX IF NOT EXISTS idx_employees_user_id ON employees(user_id);
CREATE INDEX IF NOT EXISTS idx_employees_platform ON employees(platform);

-- Bước 7: Thêm check constraint để platform chỉ nhận giá trị 1 hoặc 2
ALTER TABLE employees 
ADD CONSTRAINT check_platform_value 
CHECK (platform IN (1, 2));

-- Lưu ý:
-- - Nếu có dữ liệu cũ trong bảng employees mà không có user_id, cần xử lý trước khi chạy migration này
-- - Platform: 1 = Telegram, 2 = Zalo
-- - uid_platform: ID của employee trên platform (Telegram user ID hoặc Zalo user ID)

