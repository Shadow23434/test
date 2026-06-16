# Hướng dẫn Cấu hình ClickUp Integration

## Bước 1: Tạo ClickUp App

1. Truy cập [ClickUp Settings - Apps](https://app.clickup.com/settings/apps)
2. Click vào **"+ Create an App"**
3. Điền thông tin:
   - **App Name**: Tên app của bạn (ví dụ: "AutoCEO Task Sync")
   - **Redirect URL(s)**: `http://localhost:5000/api/platform/callback`
   - **Description**: Mô tả về ứng dụng

4. Sau khi tạo, bạn sẽ nhận được:
   - **Client ID**
   - **Client Secret**

## Bước 2: Cấu hình Backend

Thêm các biến sau vào file `Backend/.env`:

```env
# ClickUp OAuth Integration (chỉ cần redirect URI, credentials do user tự cung cấp)
CLICKUP_REDIRECT_URI=http://localhost:5000/api/platform/callback

# Frontend URL (để redirect sau OAuth)
FRONTEND_URL=http://localhost:8080
```

**Lưu ý quan trọng:**
- ⚠️ **KHÔNG CẦN** hardcode Client ID và Client Secret vào `.env`
- Mỗi user sẽ nhập Client ID và Secret của riêng họ qua giao diện
- Credentials được lưu an toàn trong database cho từng user

## Bước 3: Cập nhật Database

Chạy migration để tạo bảng `platform_connections`:

```bash
# Kết nối vào PostgreSQL
psql -U your_username -d your_database

# Chạy file SQL
\i Backend/db.sql
```

Hoặc chạy trực tiếp query tạo bảng:

```sql
CREATE TABLE platform_connections (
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

CREATE INDEX idx_platform_connections_user_platform 
    ON platform_connections(user_id, platform_type);
```

**⚠️ Lưu ý về kiểu dữ liệu:**
- Nếu bảng `users` của bạn sử dụng `UUID` cho `id`, hãy thay `VARCHAR(255)` thành `UUID` trong trường `user_id` và `id` của bảng `platform_connections`
- Nếu gặp lỗi foreign key constraint về kiểu dữ liệu, kiểm tra kiểu dữ liệu của `users.id` và đảm bảo `platform_connections.user_id` cùng kiểu

## Bước 4: Khởi động Server

```bash
cd Backend
npm install
npm run dev
```

Server sẽ chạy tại `http://localhost:5000`

## Bước 5: Khởi động Frontend

```bash
cd Frontend
npm install
npm run dev
```

Frontend sẽ chạy tại `http://localhost:8080`

## Bước 6: Test Integration

1. Truy cập `http://localhost:8080/tasks`
2. Click vào button **"Connect Platform"**
3. Chọn **"ClickUp"** trong dropdown
4. Nhập **Client ID** và **Client Secret** của bạn (từ ClickUp App Settings)
5. Click **"Kết nối ngay"**
6. Popup sẽ mở và yêu cầu bạn authorize
7. Sau khi authorize thành công, popup sẽ đóng
8. Trạng thái sẽ hiển thị **"Đã kết nối"**
9. Click **"Đồng bộ Tasks"** để sync tasks từ ClickUp

**Mỗi user có credentials riêng:**
- User A nhập Client ID/Secret của họ → Chỉ họ truy cập workspace của họ
- User B nhập Client ID/Secret của họ → Chỉ họ truy cập workspace của họ
- Credentials được lưu an toàn trong database, được mã hóa (khuyến nghị thêm encryption)

## Cấu trúc API Endpoints

### 1. Khởi tạo OAuth
```
POST /api/platform/connect
Headers: Authorization: Bearer {token}
Body: { 
  "platform": "clickup",
  "clientId": "your_client_id",
  "clientSecret": "your_client_secret"
}
Response: { 
  "status": "success",
  "authUrl": "https://app.clickup.com/api?client_id=...&state=...",
  "platform": "clickup"
}
```

### 2. OAuth Callback
```
GET /api/platform/callback?code={code}&state={userId,platform}
Response: Redirect về frontend với status
Example: http://localhost:8080/tasks?connection=success&platform=clickup&workspace=My%20Workspace
```

### 3. Kiểm tra trạng thái kết nối
```
GET /api/platform/status?platform=clickup
Headers: Authorization: Bearer {token}
Response: {
  "status": "success",
  "connected": true,
  "platform": "clickup",
  "workspace": {
    "id": "123",
    "name": "My Workspace"
  }
}
```

### 4. Đồng bộ Tasks
```
POST /api/platform/sync
Headers: Authorization: Bearer {token}
Body: { "platform": "clickup" }
Response: {
  "status": "success",
  "synced": 5,
  "tasks": [...]
}
```

### 5. Hủy kết nối
```
POST /api/platform/unlink
Headers: Authorization: Bearer {token}
Body: { "platform": "clickup" }
Response: { "status": "success", "message": "Đã hủy kết nối với clickup" }
```

## Troubleshooting

### Lỗi: "Vui lòng nhập Client ID và Client Secret"
- Đảm bảo bạn đã điền đầy đủ Client ID và Client Secret trong form
- Credentials lấy từ ClickUp Settings > Apps

### Lỗi: "Không thể lấy access token từ ClickUp"
- Kiểm tra Client ID và Client Secret nhập vào có đúng không
- Kiểm tra `CLICKUP_REDIRECT_URI` trong `.env` khớp với Redirect URL trong ClickUp App Settings
- Đảm bảo Redirect URL trong ClickUp App là: `http://localhost:5000/api/platform/callback`

### Lỗi Foreign Key: "incompatible types VARCHAR and UUID"
- Bảng `users` của bạn dùng UUID cho `id`
- Sửa bảng `platform_connections`: thay `VARCHAR(255)` thành `UUID` cho cả `id` và `user_id`
- Hoặc convert bảng `users.id` sang VARCHAR(255)

### Lỗi: "Popup bị chặn"
- Cho phép popup trong browser settings
- Thử lại bằng cách click button "Kết nối ngay"

### Tasks không hiển thị sau khi sync
- Kiểm tra database xem có insert tasks không
- Kiểm tra mapping priority và assignee có đúng không
- Xem logs trong console để debug

## Mở rộng cho Platform khác

Để thêm platform mới (Jira, Trello, Asana...):

1. Tạo file service: `Backend/src/services/{platform}.service.js`
2. Implement các hàm:
   - `get{Platform}AuthUrl()`
   - `exchangeCodeForToken()`
   - `fetchAndMapTasks()`
3. Thêm case mới trong `platform.controller.js`
4. Thêm credentials vào `.env`
5. Thêm option trong `PlatformConnectDialog.tsx`

**KHÔNG CẦN** tạo bảng mới trong database!

## Tài liệu tham khảo

- [ClickUp API Documentation](https://clickup.com/api/)
- [ClickUp OAuth Flow](https://clickup.com/api/developer-portal/authentication/)
- [ClickUp Scopes](https://clickup.com/api/developer-portal/oauth-scopes/)

