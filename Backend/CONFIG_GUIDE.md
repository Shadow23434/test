# Hướng dẫn cấu hình URL cho Backend

## Các thay đổi đã thực hiện

Đã thay thế tất cả các localhost URLs hardcoded trong `auth.controller.js` bằng biến môi trường để dễ dàng cấu hình cho các môi trường khác nhau.

## Cấu hình trong file .env

Bạn cần thêm 2 biến môi trường sau vào file `.env` của bạn:

```env
# Backend và Frontend URLs
BACKEND_URL=http://localhost:5000
FRONTEND_URL=http://localhost:8080
```

### Các môi trường khác nhau:

#### Development (Local):
```env
BACKEND_URL=http://localhost:5000
FRONTEND_URL=http://localhost:8080
```

#### Staging:
```env
BACKEND_URL=https://api-staging.yourdomain.com
FRONTEND_URL=https://staging.yourdomain.com
```

#### Production:
```env
BACKEND_URL=https://api.yourdomain.com
FRONTEND_URL=https://yourdomain.com
```

## Các vị trí đã được cập nhật

1. **verifyEmail** (dòng 373): OAuth2 redirect URL
2. **verifyEmailCallback** (dòng 418): OAuth2 redirect URL
3. **verifyEmailCallback** (dòng 455): Frontend redirect sau khi xác thực thành công
4. **refreshGoogleToken** (dòng 537): OAuth2 redirect URL

## Lưu ý quan trọng

⚠️ **Sau khi thay đổi URL trong .env, bạn cần:**

1. Restart lại server backend
2. Cập nhật lại **Authorized redirect URIs** trong Google Cloud Console:
   - Vào [Google Cloud Console](https://console.cloud.google.com/)
   - Chọn project của bạn
   - Vào **APIs & Services** > **Credentials**
   - Chọn OAuth 2.0 Client ID của bạn
   - Thêm redirect URI mới: `{BACKEND_URL}/api/auth/verify-email/callback`
   - Ví dụ: `https://api.yourdomain.com/api/auth/verify-email/callback`

## Kiểm tra cấu hình

Để kiểm tra xem biến môi trường đã được load đúng chưa, bạn có thể thêm log tạm thời:

```javascript
console.log('BACKEND_URL:', process.env.BACKEND_URL);
console.log('FRONTEND_URL:', process.env.FRONTEND_URL);
```
