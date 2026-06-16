-- Drop old table if exists
DROP TABLE IF EXISTS bot_config;

-- Create bot_config table with flexible JSONB structure
CREATE TABLE IF NOT EXISTS bot_config (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4 (),
    user_id VARCHAR(255) NOT NULL UNIQUE,
    platform_configs JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT now (),
    updated_at TIMESTAMP DEFAULT now (),
    CONSTRAINT fk_bot_config_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Index for faster lookups
CREATE INDEX IF NOT EXISTS idx_bot_config_user_id ON bot_config (user_id);

-- Index for JSONB queries (optional but recommended)
CREATE INDEX IF NOT EXISTS idx_bot_config_platform_configs ON bot_config USING GIN (platform_configs);

-- Example structure for platform_configs:
-- {
--   "telegram": {
--     "bot_token": "your_telegram_token",
--     "webhook_secret": "optional_secret"
--   },
--   "zalo": {
--     "bot_token": "your_zalo_token",
--     "webhook_secret": "your_zalo_secret"
--   },
--   "slack": {
--     "bot_token": "your_slack_token",
--     "webhook_secret": "your_slack_secret"
--   }
-- }