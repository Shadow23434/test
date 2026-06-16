# Các Sửa Đổi Đã Thực Hiện

## Tóm tắt

Đã sửa 3 vấn đề chính mà user chỉ ra:

1. ✅ **Client ID/Secret riêng cho mỗi user** - Không hardcode trong .env
2. ✅ **Lỗi foreign key** - Hướng dẫn fix incompatible types
3. ✅ **Frontend URL sai** - Sửa từ 5173 sang 8080

---

## Chi tiết Thay đổi

### 1. Database Schema - Thêm Client Credentials

**File: `Backend/db.sql`**

Thêm 2 trường mới vào bảng `platform_connections`:
- `client_id TEXT`
- `client_secret TEXT`

```sql
CREATE TABLE platform_connections (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    platform_type VARCHAR(50) NOT NULL,
    client_id TEXT,              -- ✨ MỚI
    client_secret TEXT,          -- ✨ MỚI
    access_token TEXT NOT NULL,
    -- ... các trường khác
);
```

**Lợi ích:**
- Mỗi user lưu credentials riêng trong database
- Không cần hardcode trong environment variables
- Bảo mật tốt hơn (mỗi user chỉ truy cập workspace của họ)

---

### 2. Backend Model - Hỗ trợ Client Credentials

**File: `Backend/src/models/platform.model.js`**

**Trước:**
```javascript
export const createOrUpdatePlatformConnection = async (userId, platformType, data) => {
  const { accessToken, refreshToken, ... } = data;
  // INSERT vào 9 fields
}
```

**Sau:**
```javascript
export const createOrUpdatePlatformConnection = async (userId, platformType, data) => {
  const { clientId, clientSecret, accessToken, refreshToken, ... } = data;
  // INSERT vào 11 fields (thêm client_id, client_secret)
}
```

**Thay đổi:**
- Thêm `clientId` và `clientSecret` vào parameters
- INSERT statement thêm 2 fields
- ON CONFLICT UPDATE giữ credentials nếu đã có

---

### 3. Backend Controller - OAuth Flow mới

**File: `Backend/src/controllers/platform.controller.js`**

#### 3.1. `initiateOAuth()` - Nhận credentials từ user

**Trước:**
```javascript
const clientId = process.env.CLICKUP_CLIENT_ID;
const clientSecret = process.env.CLICKUP_CLIENT_SECRET;
```

**Sau:**
```javascript
const { platform, clientId, clientSecret } = req.body;

// Validate
if (!clientId || !clientSecret) {
  return res.status(400).json({ message: "Vui lòng nhập Client ID và Secret" });
}

// Lưu credentials vào DB trước khi redirect
await createOrUpdatePlatformConnection(userId, platform, {
  clientId,
  clientSecret,
  accessToken: "temp"
});

// Tạo state chứa userId để callback lấy lại
const state = JSON.stringify({ userId, platform });
const authUrl = getClickUpAuthUrl(clientId, redirectUri) + `&state=${encodeURIComponent(state)}`;
```

**Thay đổi:**
- Nhận `clientId` và `clientSecret` từ request body
- Lưu vào database ngay lập tức
- Thêm `state` parameter chứa `userId` và `platform`

#### 3.2. `handleOAuthCallback()` - Lấy credentials từ DB

**Trước:**
```javascript
const clientId = process.env.CLICKUP_CLIENT_ID;
const clientSecret = process.env.CLICKUP_CLIENT_SECRET;
const tempUserId = `temp_${crypto.randomUUID()}`; // ❌ Không biết user nào
```

**Sau:**
```javascript
// Parse state để lấy userId
const { userId, platform } = JSON.parse(decodeURIComponent(state));

// Lấy credentials từ database
const connection = await findPlatformConnection(userId, platform);
const clientId = connection.client_id;
const clientSecret = connection.client_secret;

// Dùng userId thật để lưu token
await createOrUpdatePlatformConnection(userId, "clickup", {
  clientId,
  clientSecret,
  accessToken, // Token thật từ ClickUp
  workspaceId: team.id,
  workspaceName: team.name,
});
```

**Thay đổi:**
- Parse `state` để lấy `userId` và `platform`
- Lấy credentials từ database theo `userId`
- Sử dụng `userId` thật thay vì `tempUserId`

#### 3.3. Frontend URL

Sửa tất cả `FRONTEND_URL` mặc định:
```javascript
const frontendUrl = process.env.FRONTEND_URL || "http://localhost:8080";
```

---

### 4. Backend App - CORS Configuration

**File: `Backend/src/app.js`**

**Trước:**
```javascript
const allowedOrigins = [
  "http://localhost:3000",
  "http://localhost:5173",  // ❌ Sai
  "http://localhost:8080",
  "http://localhost:8081",
];
```

**Sau:**
```javascript
const allowedOrigins = [
  "http://localhost:3000",
  "http://localhost:8080",  // ✅ Đúng
  "http://localhost:8081",
];
```

---

### 5. Frontend Dialog - Input Credentials

**File: `Frontend/src/components/PlatformConnectDialog.tsx`**

#### 5.1. State Management

Thêm state cho credentials:
```typescript
const [clientId, setClientId] = useState("");
const [clientSecret, setClientSecret] = useState("");
```

#### 5.2. UI - Input Fields

Thêm form nhập credentials (chỉ hiển thị khi chưa kết nối):
```tsx
{!connectionStatus?.connected && (
  <div className="space-y-4 rounded-lg border p-4 bg-muted/50">
    <div className="space-y-2">
      <Label htmlFor="clientId">Client ID</Label>
      <Input
        id="clientId"
        type="text"
        placeholder="Nhập ClickUp Client ID"
        value={clientId}
        onChange={(e) => setClientId(e.target.value)}
      />
    </div>
    <div className="space-y-2">
      <Label htmlFor="clientSecret">Client Secret</Label>
      <Input
        id="clientSecret"
        type="password"
        placeholder="Nhập ClickUp Client Secret"
        value={clientSecret}
        onChange={(e) => setClientSecret(e.target.value)}
      />
    </div>
    <p className="text-xs text-muted-foreground">
      💡 Lấy Client ID và Secret từ{" "}
      <a href="https://app.clickup.com/settings/apps" target="_blank">
        ClickUp Settings
      </a>
    </p>
  </div>
)}
```

#### 5.3. Connect Handler

Gửi credentials khi connect:
```typescript
const handleConnect = async () => {
  if (!clientId || !clientSecret) {
    toast.error("Vui lòng nhập Client ID và Client Secret");
    return;
  }

  const response = await axios.post(
    `${API_BASE_URL}/platform/connect`,
    { 
      platform: selectedPlatform,
      clientId,      // ✨ MỚI
      clientSecret   // ✨ MỚI
    },
    { headers: { Authorization: `Bearer ${token}` } }
  );

  // Clear credentials sau khi kết nối thành công
  setClientId("");
  setClientSecret("");
};
```

#### 5.4. Button Validation

Disable button nếu thiếu credentials:
```tsx
<Button
  onClick={handleConnect}
  disabled={isLoading || !selectedPlatform || !clientId || !clientSecret}
>
  Kết nối ngay
</Button>
```

---

### 6. Documentation Updates

**File: `CLICKUP_SETUP.md`**

#### Thay đổi chính:

1. **Bước 2 - Environment Variables**:
   - ❌ Xóa: `CLICKUP_CLIENT_ID`, `CLICKUP_CLIENT_SECRET`
   - ✅ Giữ: `CLICKUP_REDIRECT_URI`, `FRONTEND_URL=http://localhost:8080`
   - ✅ Thêm lưu ý: Credentials do user tự nhập

2. **Bước 3 - Database Schema**:
   - ✅ Thêm: `client_id TEXT`, `client_secret TEXT`
   - ✅ Thêm warning về UUID vs VARCHAR

3. **Bước 6 - Testing**:
   - ✅ Update: Thêm bước nhập Client ID/Secret
   - ✅ Update: URL từ 5173 → 8080

4. **API Endpoints**:
   - ✅ Update: POST /platform/connect thêm clientId, clientSecret

5. **Troubleshooting**:
   - ✅ Thêm: Lỗi foreign key constraint UUID vs VARCHAR
   - ✅ Update: Các lỗi liên quan credentials

---

## Flow Mới

### User Journey:

```
1. User mở Dialog "Connect Platform"
   ↓
2. User chọn platform (ClickUp)
   ↓
3. User nhập Client ID và Client Secret
   ↓
4. Click "Kết nối ngay"
   ↓
5. Frontend gửi POST /platform/connect với credentials
   ↓
6. Backend lưu credentials vào DB với access_token="temp"
   ↓
7. Backend tạo OAuth URL với state={userId,platform}
   ↓
8. Frontend mở popup OAuth
   ↓
9. User authorize trên ClickUp
   ↓
10. ClickUp redirect về /callback?code=xxx&state={userId,platform}
   ↓
11. Backend parse state → lấy userId
   ↓
12. Backend query DB để lấy client_id và client_secret
   ↓
13. Backend exchange code → access_token
   ↓
14. Backend update DB với access_token thật
   ↓
15. Redirect về frontend với success
   ↓
16. Frontend kiểm tra status → Hiển thị "Đã kết nối"
```

---

## Security Considerations

### ✅ Đã làm:
- Mỗi user lưu credentials riêng trong database
- Credentials được truyền qua HTTPS (production)
- JWT authentication cho tất cả API calls
- Client Secret dùng input type="password"

### 🔒 Khuyến nghị thêm:
1. **Encrypt credentials trong database**:
   ```javascript
   import crypto from 'crypto';
   
   function encrypt(text) {
     const cipher = crypto.createCipher('aes-256-cbc', process.env.ENCRYPTION_KEY);
     return cipher.update(text, 'utf8', 'hex') + cipher.final('hex');
   }
   ```

2. **Rate limiting cho OAuth endpoints**

3. **Audit log cho credential access**

---

## Testing Checklist

### Backend:
- [ ] Tạo bảng `platform_connections` với client_id, client_secret
- [ ] Test POST /platform/connect với credentials
- [ ] Test callback flow với state parameter
- [ ] Kiểm tra credentials được lưu đúng trong DB
- [ ] Test OAuth flow end-to-end

### Frontend:
- [ ] Input fields hiển thị đúng
- [ ] Validation: không cho connect nếu thiếu credentials
- [ ] Clear credentials sau khi connect thành công
- [ ] Status hiển thị "Đã kết nối" đúng
- [ ] Sync tasks hoạt động

### Integration:
- [ ] User A connect với credentials A → chỉ thấy workspace A
- [ ] User B connect với credentials B → chỉ thấy workspace B
- [ ] Popup không bị chặn
- [ ] Redirect về đúng URL (8080)

---

## Files Changed Summary

| File | Type | Changes |
|------|------|---------|
| `Backend/db.sql` | Modified | Thêm client_id, client_secret |
| `Backend/src/models/platform.model.js` | Modified | Support client credentials |
| `Backend/src/controllers/platform.controller.js` | Modified | Nhận credentials từ request, lưu DB, parse state |
| `Backend/src/app.js` | Modified | CORS 5173 → 8080 |
| `Frontend/src/components/PlatformConnectDialog.tsx` | Modified | Thêm input fields, gửi credentials |
| `CLICKUP_SETUP.md` | Modified | Update docs toàn bộ |
| `FIXES_APPLIED.md` | New | File này |

---

## Breaking Changes

### ⚠️ Migration Required:

Nếu đã có bảng `platform_connections` cũ, cần chạy migration:

```sql
-- Thêm columns mới
ALTER TABLE platform_connections 
ADD COLUMN client_id TEXT,
ADD COLUMN client_secret TEXT;

-- Nếu bảng users dùng UUID
ALTER TABLE platform_connections
ALTER COLUMN id TYPE UUID USING id::uuid,
ALTER COLUMN user_id TYPE UUID USING user_id::uuid;
```

### API Changes:

**POST /api/platform/connect**
- Trước: `{ platform: 'clickup' }`
- Sau: `{ platform: 'clickup', clientId: 'xxx', clientSecret: 'xxx' }`

---

## Conclusion

Tất cả 3 vấn đề đã được giải quyết:

1. ✅ **Client credentials riêng**: Mỗi user nhập và lưu trong DB
2. ✅ **Foreign key error**: Thêm hướng dẫn fix UUID vs VARCHAR
3. ✅ **Frontend URL**: Đã sửa thành 8080

System bây giờ:
- ✨ Scalable cho nhiều users
- 🔒 Bảo mật hơn (mỗi user = 1 workspace)
- 🎯 Đúng architecture (không hardcode secrets)
- 📱 UI/UX tốt (có input form rõ ràng)

