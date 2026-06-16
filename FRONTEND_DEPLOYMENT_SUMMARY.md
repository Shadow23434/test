# Frontend Deployment Summary - AutoCEO

**Date:** 2025-11-26
**Server IP:** `65.21.187.102`
**Domain:** `datn.tedux.vn`
**Status:** ✅ Successfully Deployed

## 1. Codebase Preparation
We updated the code to support the production environment:
- **Frontend (`src/lib/axios.ts`)**: Replaced hardcoded `localhost` URLs with dynamic `axiosInstance.defaults.baseURL`.
- **Backend (`src/app.js`)**: Added `https://datn.tedux.vn` to the allowed CORS origins.

## 2. Build Process (On Server)
We built the React application directly on the server to ensure compatibility.
- **Path**: `/var/www/AutoCEO_datn/Frontend`
- **Environment**: Created `.env` with `VITE_API_URL=https://datn.tedux.vn/api`.
- **Command**: `npm run build`
- **Output**: The production build is located in `/var/www/AutoCEO_datn/Frontend/dist`.

## 3. Nginx Configuration
We updated Nginx to serve both the Frontend (Static) and Backend (API) on the same domain.

**File:** `/etc/nginx/sites-available/datn.tedux.vn`
```nginx
server {
    server_name datn.tedux.vn;

    # Frontend (Root)
    location / {
        root /var/www/AutoCEO_datn/Frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html; # SPA Fallback
    }

    # Backend (API)
    location /api {
        proxy_pass http://localhost:5000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}
```

## 4. Final Steps
- **SSL**: Re-applied `certbot` to secure the domain.
- **Backend**: Restarted via PM2 to apply CORS changes.
- **Firewall**: Confirmed external firewall (Hetzner) allows ports 80/443.

## ⚠️ Important Reminders
- **Google Login**: Ensure `https://datn.tedux.vn/api/gmail/callback` is added to Google Cloud Console.
- **Zalo Webhook**: Update the webhook URL in the app to `https://datn.tedux.vn/api/webhooks/zalo`.
