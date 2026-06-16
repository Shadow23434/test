#!/bin/bash
# Script to check server logs and status

echo "=== Checking PM2 Status ==="
pm2 status

echo -e "\n=== Last 50 lines of Backend Logs ==="
pm2 logs autoceo-backend --lines 50 --nostream

echo -e "\n=== Nginx Error Logs (last 20 lines) ==="
sudo tail -n 20 /var/log/nginx/error.log

echo -e "\n=== Check disk space ==="
df -h

echo -e "\n=== Check uploads directory permissions ==="
ls -la /var/www/AutoCEO_datn/Backend/uploads/
