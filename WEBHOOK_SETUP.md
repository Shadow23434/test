# Webhook Response System Implementation

I have implemented the system to capture and display employee responses from Telegram and Zalo.

## 1. Database Updates
A migration file has been created at `Backend/migrations/001_webhook_schema.sql`.
**Action Required:** Please run the SQL in this file against your PostgreSQL database to update the schema.

## 2. Environment Variables
Add the following variables to your `Backend/.env` file:
```env
# Secret tokens to verify webhooks (generate random strings)
TELEGRAM_WEBHOOK_SECRET=your_telegram_secret
ZALO_WEBHOOK_SECRET=your_zalo_secret
```

## 3. Webhook Configuration
You need to expose your local backend to the internet. You can use **ngrok** (requires installation) or **ssh** (built-in).

### Option A: Using SSH (No installation required)
Run this command in your terminal:
```bash
ssh -R 80:localhost:5000 serveo.net
# OR
ssh -R 80:localhost:5000 localhost.run
```
Copy the HTTPS URL from the output (e.g., `https://random-name.serveo.net`).

### Option B: Using Ngrok
1. Download and install ngrok from [ngrok.com](https://ngrok.com/download).
2. Run: `ngrok http 5000`
3. Copy the HTTPS URL.

### Configure Webhooks
Using the URL you got from above:

### Telegram
URL: `https://<your-tunnel-url>/api/webhooks/telegram`
*Note: Telegram doesn't strictly require a secret in the URL for verification if you rely on the bot token, but my implementation checks for a valid employee match.*

### Zalo
URL: `https://<your-ngrok-url>/api/webhooks/zalo`
You must set the webhook using the Zalo API:
```bash
curl -X POST https://bot-api.zapps.me/bot<YOUR_ZALO_BOT_TOKEN>/setWebhook \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://<your-ngrok-url>/api/webhooks/zalo",
    "secret_token": "<YOUR_ZALO_WEBHOOK_SECRET>"
  }'
```

## 4. Features Added
- **Requests Tab:** View history of sent reminders.
- **Responses Tab:** View replies from employees.
- **Automatic Tracking:** When a reminder is sent, the system tracks it. When an employee replies, the message is linked to the last request sent to them.
