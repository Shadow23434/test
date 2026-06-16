-- Enable UUID extension (required for uuid_generate_v4())
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Bang USER
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255),
    date_of_birth TIMESTAMP,
    gmail VARCHAR(255),
    phone_number VARCHAR(255),
    password VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);

-- Bang EMPLOYEE
CREATE TABLE IF NOT EXISTS employees (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255),
    date_of_birth TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);

-- Bang EMAIL
CREATE TABLE IF NOT EXISTS emails (
    id VARCHAR(255) PRIMARY KEY,
    email_id VARCHAR(255),
    user_id VARCHAR(255),
    description VARCHAR(255),
    is_seen BOOLEAN DEFAULT FALSE,
    status VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_email_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang MEETING
CREATE TABLE IF NOT EXISTS meetings (
    meeting_id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255),
    meeting_date TIMESTAMP,
    file_path VARCHAR(255),
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_meeting_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang TASK
CREATE TABLE IF NOT EXISTS tasks (
    task_id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    task_id_platfrom VARCHAR(255) UNIQUE,
    user_id VARCHAR(255),
    priority VARCHAR(255),
    assignee VARCHAR(255),
    reporter VARCHAR(255),
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_task_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang REQUEST
CREATE TABLE IF NOT EXISTS requests (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255),
    task_id uuid,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_request_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_request_task FOREIGN KEY (task_id)
        REFERENCES tasks (task_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang RESPONSE
CREATE TABLE IF NOT EXISTS responses (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    request_id uuid,
    employee_id VARCHAR(255),
    user_id VARCHAR(255),
    description TEXT,
    platform INTEGER,
    message_id VARCHAR(255),
    chat_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_response_request FOREIGN KEY (request_id)
        REFERENCES requests (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_response_employee FOREIGN KEY (employee_id)
        REFERENCES employees (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_response_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang REQUEST TRACKING
CREATE TABLE IF NOT EXISTS request_tracking (
    employee_id VARCHAR(255) PRIMARY KEY,
    request_id uuid,
    task_id uuid,
    updated_at TIMESTAMP DEFAULT now(),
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

-- Bang trung gian TASK_EMPLOYEE (quan he N-N)
CREATE TABLE IF NOT EXISTS task_employee (
    employee_id VARCHAR(255),
    task_id uuid,
    PRIMARY KEY (employee_id, task_id),
    CONSTRAINT fk_task_employee_employee FOREIGN KEY (employee_id)
        REFERENCES employees (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_task_employee_task FOREIGN KEY (task_id)
        REFERENCES tasks (task_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Bang Data Analyst
-- Fix: DATETIME -> TIMESTAMP (PostgreSQL khong co kieu DATETIME)
CREATE TABLE IF NOT EXISTS DataAnalyst (
    dataId TEXT PRIMARY KEY,
    user_id INTEGER,
    filename TEXT NOT NULL,
    file_path TEXT NOT NULL,
    source TEXT,
    status TEXT DEFAULT 'pending',
    chart_type TEXT,
    chart_title TEXT,
    chart_data TEXT,
    chart_image TEXT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bang Google Tokens
CREATE TABLE IF NOT EXISTS google_tokens (
    id SERIAL PRIMARY KEY,
    user_id VARCHAR(255) UNIQUE NOT NULL,
    access_token TEXT NOT NULL,
    refresh_token TEXT,
    expires_at TIMESTAMP,
    client_id TEXT,
    client_secret TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_google_tokens_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_google_tokens_user_id ON google_tokens(user_id);

-- Bang Platform Connections
CREATE TABLE IF NOT EXISTS platform_connections (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    platform_type VARCHAR(50) NOT NULL,
    client_id TEXT,
    client_secret TEXT,
    access_token TEXT NOT NULL,
    refresh_token TEXT,
    workspace_id VARCHAR(255),
    workspace_name VARCHAR(255),
    platform_metadata JSONB,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_platform_connection_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT unique_user_platform UNIQUE (user_id, platform_type)
);

CREATE INDEX IF NOT EXISTS idx_platform_connections_user_platform ON platform_connections(user_id, platform_type);
