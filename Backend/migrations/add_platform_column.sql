-- Migration: Thêm cột platform, uid_platform, user_id vào bảng employees

-- Bước 1: Thêm cột user_id (VARCHAR để khớp users.id)
ALTER TABLE employees ADD COLUMN IF NOT EXISTS user_id VARCHAR(255);

-- Bước 2: Thêm cột platform (1 = Telegram, 2 = Zalo)
ALTER TABLE employees ADD COLUMN IF NOT EXISTS platform INTEGER;

-- Bước 3: Thêm cột uid_platform
ALTER TABLE employees ADD COLUMN IF NOT EXISTS uid_platform VARCHAR(255);

-- Bước 4: Foreign key
ALTER TABLE employees
ADD CONSTRAINT fk_employees_user
FOREIGN KEY (user_id) REFERENCES users(id)
ON DELETE CASCADE ON UPDATE CASCADE;

-- Bước 5: Unique constraint (user_id + uid_platform)
ALTER TABLE employees
ADD CONSTRAINT unique_user_uid_platform
UNIQUE (user_id, uid_platform);
