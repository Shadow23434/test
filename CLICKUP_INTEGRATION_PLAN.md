# Kế hoạch Tích hợp ClickUp OAuth

## Tổng quan
Tích hợp OAuth với ClickUp để đồng bộ tasks một chiều từ ClickUp về hệ thống. Thiết kế mở rộng cho nhiều nền tảng khác trong tương lai (Jira, Trello, Asana...).

---

## 1. Database Schema

### Bảng `platform_connections`
Lưu trữ kết nối OAuth cho TẤT CẢ nền tảng (ClickUp, Jira, Trello, Asana...)

```sql
CREATE TABLE platform_connections (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    platform_type VARCHAR(50) NOT NULL,  -- 'clickup', 'jira', 'trello', etc.
    access_token TEXT NOT NULL,
    refresh_token TEXT,  -- nullable, một số platform có
    workspace_id VARCHAR(255),
    workspace_name VARCHAR(255),
    platform_metadata JSONB,  -- lưu thông tin riêng của từng platform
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

**Lợi ích:**
- Chỉ cần 1 bảng cho tất cả nền tảng
- Dễ mở rộng thêm platform mới
- Query hiệu quả với index
- Metadata JSONB linh hoạt cho từng platform

---

## 2. Backend - Models

### File: `Backend/src/models/platform.model.js`

```javascript
// Tạo hoặc cập nhật kết nối platform
export const createOrUpdatePlatformConnection(userId, platformType, data)

// Lấy kết nối theo user và platform
export const findPlatformConnection(userId, platformType)

// Lấy tất cả kết nối của user
export const findAllPlatformConnections(userId)

// Xóa kết nối
export const deletePlatformConnection(userId, platformType)
```

---

## 3. Backend - Controller

### File: `Backend/src/controllers/platform.controller.js`

Tổng quát cho nhiều nền tảng:

```javascript
// Khởi tạo OAuth cho bất kỳ platform nào
export const initiateOAuth(req, res)
// Body: { platform: 'clickup' }

// Xử lý OAuth callback
export const handleOAuthCallback(req, res)
// Query: ?code=...&state=...

// Lấy trạng thái kết nối của user
export const getConnectionStatus(req, res)
// Query: ?platform=clickup

// Đồng bộ tasks từ platform về database
export const syncTasks(req, res)
// Body: { platform: 'clickup' }

// Hủy kết nối
export const unlinkPlatform(req, res)
// Body: { platform: 'clickup' }
```

### File: `Backend/src/services/clickup.service.js`

Logic riêng cho ClickUp:

```javascript
// Lấy OAuth URL
export const getClickUpAuthUrl()

// Đổi code lấy token
export const exchangeCodeForToken(code)

// Lấy workspace info
export const getWorkspaceInfo(accessToken)

// Lấy tasks từ ClickUp
export const fetchTasksFromClickUp(accessToken, workspaceId)

// Map ClickUp task sang database schema
export const mapClickUpTask(clickupTask, userId)
```

---

## 4. Backend - Routes

### File: `Backend/src/routes/platform.routes.js`

```javascript
POST   /api/platform/connect       // Khởi tạo OAuth
GET    /api/platform/callback      // OAuth callback
GET    /api/platform/status        // Kiểm tra kết nối
POST   /api/platform/sync          // Sync tasks thủ công
POST   /api/platform/unlink        // Hủy kết nối
GET    /api/platform/list          // Danh sách platforms đã kết nối
```

**Đăng ký trong `Backend/src/server.js`:**
```javascript
import platformRoutes from './routes/platform.routes.js';
app.use('/api/platform', platformRoutes);
```

---

## 5. Frontend - Component Dialog

### File: `Frontend/src/components/PlatformConnectDialog.tsx`

**UI Components:**
- Dialog với title "Connect Platform"
- Select dropdown: Chọn platform (ClickUp, Coming soon: Jira, Trello...)
- Button "Connect" (disabled nếu chưa chọn platform)
- Hiển thị trạng thái kết nối:
  - ✅ Connected to ClickUp (workspace_name)
  - Button "Sync Now" để đồng bộ
  - Button "Disconnect"

**State Management:**
```typescript
const [selectedPlatform, setSelectedPlatform] = useState('clickup')
const [connectionStatus, setConnectionStatus] = useState(null)
const [isSyncing, setIsSyncing] = useState(false)
```

**Functions:**
- `handleConnect()`: Mở OAuth popup
- `handleSync()`: Gọi API sync tasks
- `handleDisconnect()`: Hủy kết nối
- `checkConnectionStatus()`: Kiểm tra trạng thái

---

## 6. Frontend - Integration

### File: `Frontend/src/pages/Tasks.tsx`

**Thêm vào header:**
```tsx
<Button onClick={() => setOpenDialog(true)}>
  <Link className="h-4 w-4" />
  Connect Platform
</Button>
```

**Thêm dialog:**
```tsx
<PlatformConnectDialog 
  open={openDialog} 
  onOpenChange={setOpenDialog}
  onSyncComplete={handleSyncComplete}
/>
```

**Xử lý sync:**
```typescript
const handleSyncComplete = (newTasks) => {
  setTasks([...tasks, ...newTasks])
  toast.success("Tasks synced successfully!")
}
```

---

## 7. Environment Variables

### File: `Backend/.env`

```env
# ClickUp OAuth
CLICKUP_CLIENT_ID=your_client_id_here
CLICKUP_CLIENT_SECRET=your_client_secret_here
CLICKUP_REDIRECT_URI=http://localhost:5000/api/platform/callback

# Frontend URL
FRONTEND_URL=http://localhost:5173
```

**Hướng dẫn lấy credentials:**
1. Truy cập https://app.clickup.com/settings/apps
2. Tạo App mới
3. Copy Client ID và Client Secret
4. Thêm Redirect URL: `http://localhost:5000/api/platform/callback`

---

## Chi tiết kỹ thuật

### ClickUp OAuth Flow

```
1. User chọn ClickUp và nhấn "Connect"
   ↓
2. Frontend gọi POST /api/platform/connect { platform: 'clickup' }
   ↓
3. Backend tạo authorization URL và trả về
   ↓
4. Frontend mở popup với URL này
   ↓
5. User authorize trên ClickUp
   ↓
6. ClickUp redirect về /api/platform/callback?code=xxx&state=clickup
   ↓
7. Backend:
   - Đổi code lấy access_token
   - Lấy workspace info
   - Lưu vào platform_connections
   - Redirect về Frontend với status=success
   ↓
8. Frontend đóng popup, refresh connection status
```

### Sync Tasks Flow

```
1. User nhấn "Sync Now"
   ↓
2. Frontend gọi POST /api/platform/sync { platform: 'clickup' }
   ↓
3. Backend:
   - Lấy connection từ platform_connections
   - Gọi ClickUp API: GET /api/v2/team/{workspace_id}/task
   - Map dữ liệu: ClickUp task → Database schema
   - Insert/Update vào bảng tasks
   ↓
4. Trả về danh sách tasks mới cho Frontend
```

### Mapping dữ liệu ClickUp → Database

```javascript
ClickUp Task Structure:
{
  id: "abc123",
  name: "Fix bug in login",
  priority: { priority: "1", color: "#f50000" },  // 1=Urgent, 2=High, 3=Normal, 4=Low
  assignees: [{ id: 123, username: "john", email: "john@example.com" }],
  creator: { id: 456, username: "admin" },
  due_date: "1609459200000"
}

Database Schema (tasks table):
{
  task_id: "clickup_abc123",  // Prefix để tránh conflict
  user_id: "user_id_from_jwt",
  description: "Fix bug in login",
  priority: "high",  // Map: 1,2 → high, 3 → medium, 4 → low
  assignee: "john",
  reporter: "admin",
  created_at: now(),
  updated_at: now()
}
```

---

## Mở rộng tương lai

Khi thêm platform mới (ví dụ: Jira), chỉ cần:

1. **Backend**: Tạo `services/jira.service.js` với logic riêng
2. **Backend**: Thêm case 'jira' vào `platform.controller.js`
3. **Frontend**: Thêm option "Jira" vào Select
4. **.env**: Thêm `JIRA_CLIENT_ID`, `JIRA_CLIENT_SECRET`

**KHÔNG CẦN** tạo bảng mới hoặc thay đổi schema!

---

## Thứ tự Implementation

1. ✅ Database: Thêm bảng `platform_connections`
2. ✅ Backend Models: `platform.model.js`
3. ✅ Backend Services: `clickup.service.js`
4. ✅ Backend Controller: `platform.controller.js`
5. ✅ Backend Routes: `platform.routes.js` và đăng ký
6. ✅ Frontend Component: `PlatformConnectDialog.tsx`
7. ✅ Frontend Integration: Cập nhật `Tasks.tsx`
8. ✅ Environment: Thêm credentials vào `.env`
9. ✅ Testing: Kiểm tra OAuth flow và sync

---

## API Endpoints Summary

| Method | Endpoint | Body/Query | Description |
|--------|----------|------------|-------------|
| POST | `/api/platform/connect` | `{ platform: 'clickup' }` | Lấy OAuth URL |
| GET | `/api/platform/callback` | `?code=xxx&state=clickup` | OAuth callback |
| GET | `/api/platform/status` | `?platform=clickup` | Kiểm tra kết nối |
| POST | `/api/platform/sync` | `{ platform: 'clickup' }` | Sync tasks |
| POST | `/api/platform/unlink` | `{ platform: 'clickup' }` | Hủy kết nối |
| GET | `/api/platform/list` | - | Danh sách platforms |

---

## Notes

- Sử dụng `verifyToken` middleware cho tất cả routes
- OAuth popup phải handle popup blocker
- Lưu `platform_type` để dễ filter và query
- JSONB `platform_metadata` cho flexibility
- Error handling cho expired tokens

