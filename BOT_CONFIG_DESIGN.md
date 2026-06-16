# Bot Configuration - Flexible Multi-Platform Design

## 📊 Database Structure

Bảng `bot_config` sử dụng **JSONB** để lưu cấu hình linh hoạt cho nhiều platform:

```sql
CREATE TABLE bot_config (
    id uuid PRIMARY KEY,
    user_id uuid UNIQUE,
    platform_configs JSONB DEFAULT '{}',
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## 🔧 Platform Config Structure

```json
{
  "telegram": {
    "bot_token": "your_telegram_bot_token",
    "webhook_secret": "optional_telegram_secret"
  },
  "zalo": {
    "bot_token": "your_zalo_bot_token",
    "webhook_secret": "your_zalo_webhook_secret"
  },
  "slack": {
    "bot_token": "your_slack_bot_token",
    "webhook_secret": "your_slack_secret"
  }
}
```

## ✅ Ưu điểm của thiết kế JSONB

1. **Linh hoạt**: Dễ dàng thêm platform mới (Slack, Discord, Teams...) mà không cần ALTER TABLE
2. **Scalable**: Mỗi platform có thể có các field riêng
3. **Performance**: Index GIN cho JSONB queries nhanh
4. **Clean Code**: Không cần thêm column mỗi khi có platform mới

## 🚀 Cách thêm Platform mới

### 1. Backend - Không cần thay đổi gì!
Code hiện tại đã hỗ trợ dynamic platforms:
```javascript
const platformConfigs = botConfigResult.rows[0]?.platform_configs || {};
const slackToken = platformConfigs.slack?.bot_token; // Tự động hoạt động!
```

### 2. Frontend - Chỉ cần thêm UI
```tsx
// Thêm vào BotConfig interface (optional, vì đã có [key: string])
export interface BotConfig {
  telegram?: PlatformConfig;
  zalo?: PlatformConfig;
  slack?: PlatformConfig; // Thêm dòng này
}

// Thêm form input trong Tasks.tsx
<div className="space-y-2">
  <Label htmlFor="slack-token">Slack Bot Token</Label>
  <Input
    id="slack-token"
    type="password"
    value={botConfig.slack?.bot_token || ""}
    onChange={(e) => setBotConfig({ 
      ...botConfig, 
      slack: { ...botConfig.slack, bot_token: e.target.value }
    })}
  />
</div>
```

### 3. Thêm logic gửi message cho platform mới
Trong `task.controller.js`:
```javascript
} else if (task.platform === 3) { // Slack
  if (slackToken) {
    await axios.post(
      `https://slack.com/api/chat.postMessage`,
      { channel: task.uid_platform, text: message },
      { headers: { Authorization: `Bearer ${slackToken}` } }
    );
    reminderSent = true;
    platform = "slack";
  }
}
```

## 📝 Example Usage

```javascript
// Lưu config cho nhiều platform
await botConfigService.updateBotConfig({
  telegram: { 
    bot_token: "123:ABC",
    webhook_secret: "secret123" 
  },
  zalo: { 
    bot_token: "zalo_token",
    webhook_secret: "zalo_secret" 
  },
  slack: { 
    bot_token: "xoxb-slack-token" 
  }
});

// Lấy config
const config = await botConfigService.getBotConfig();
console.log(config.telegram.bot_token); // "123:ABC"
console.log(config.slack.bot_token);    // "xoxb-slack-token"
```

## 🎯 Migration đã chạy

Bảng `bot_config` đã được tạo với cấu trúc JSONB. Bạn có thể bắt đầu sử dụng ngay!
