# Backend Deployment Summary - AutoCEO

**Date:** 2025-11-26
**Server IP:** `65.21.187.102`
**Domain:** `datn.tedux.vn`
**Status:** ✅ Successfully Deployed

## 1. Server Environment Setup
We prepared the Ubuntu server with the necessary runtime and tools:
- **Node.js v20**: Installed via NodeSource.
- **Nginx**: Installed as a reverse proxy.
- **PM2**: Installed globally to manage the Node.js process.
- **Certbot**: Installed to handle SSL/HTTPS certificates.

## 2. Code Deployment
- **Repository**: Cloned from `https://github.com/theducdev/AutoCEO_datn`.
- **Path**: `/var/www/AutoCEO_datn/Backend`.
- **Dependencies**: Installed via `npm install`.

## 3. Configuration
- **Environment Variables (.env)**:
  - `PORT=5000`
  - `DATABASE_URL`: Pointing to local PostgreSQL (`localhost:5432`).
  - `GMAIL_REDIRECT_URI`: Updated to `https://datn.tedux.vn/api/gmail/callback`.
  - Other keys (AWS, OpenAI, Gemini, SMTP) were copied from your local setup.

## 4. Process Management (PM2)
- **Service Name**: `autoceo-backend`
- **Startup**: Configured to auto-start on server reboot (`pm2 startup` & `pm2 save`).
- **Commands**:
  - Check status: `pm2 status`
  - View logs: `pm2 logs autoceo-backend`
  - Restart: `pm2 restart autoceo-backend`

## 5. Nginx Reverse Proxy
Configured Nginx to forward traffic from `datn.tedux.vn` to `localhost:5000`.

**File:** `/etc/nginx/sites-available/datn.tedux.vn`
```nginx
server {
    server_name datn.tedux.vn;

    location / {
        proxy_pass http://localhost:5000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}
```

## 6. SSL/HTTPS
- **Certificate**: Generated via Let's Encrypt (`certbot --nginx`).
- **Auto-renewal**: Certbot handles this automatically.
- **Access**: The API is now secure at `https://datn.tedux.vn`.

## ⚠️ Required Actions (Post-Deployment)
To ensure full functionality, you must update these external services:

1.  **Google Cloud Console**:
    - Add `https://datn.tedux.vn/api/gmail/callback` to **Authorized redirect URIs**.

2.  **Zalo Webhook**:
    - Update the webhook URL in the app's Bot Configuration to `https://datn.tedux.vn/api/webhooks/zalo`.
