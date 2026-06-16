-- Update responses table
ALTER TABLE responses ADD COLUMN IF NOT EXISTS platform INTEGER; -- 1: Telegram, 2: Zalo
ALTER TABLE responses ADD COLUMN IF NOT EXISTS message_id VARCHAR(255);
ALTER TABLE responses ADD COLUMN IF NOT EXISTS chat_id VARCHAR(255);
ALTER TABLE responses ALTER COLUMN description TYPE TEXT;

-- Create request_tracking table
CREATE TABLE IF NOT EXISTS request_tracking (
    employee_id uuid,
    request_id uuid,
    task_id uuid,
    updated_at TIMESTAMP DEFAULT now(),
    PRIMARY KEY (employee_id),
    CONSTRAINT fk_tracking_employee FOREIGN KEY (employee_id)
        REFERENCES employees (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_tracking_request FOREIGN KEY (request_id)
        REFERENCES requests (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_tracking_task FOREIGN KEY (task_id)
        REFERENCES tasks (task_id)
        ON DELETE CASCADE
);

-- Index for faster lookups
CREATE INDEX IF NOT EXISTS idx_responses_request_id ON responses(request_id);
CREATE INDEX IF NOT EXISTS idx_requests_user_id ON requests(user_id);
