# Tổng Hợp Triển Khai Phân Trang (Pagination Implementation Summary)

## 1. Mục Tiêu
Triển khai tính năng phân trang và lọc dữ liệu phía server (server-side pagination & filtering) cho các trang quản lý chính: Emails, Tasks, Responses, và Requests nhằm cải thiện hiệu suất và trải nghiệm người dùng.

## 2. Thay Đổi Backend
Các API endpoint đã được cập nhật để hỗ trợ tham số `page`, `limit` và các bộ lọc cụ thể. Cấu trúc phản hồi (response) được chuẩn hóa để bao gồm thông tin phân trang.

### 2.1. Gmail Controller (`gmail.controller.js`)
- **Endpoint**: `listEmails`
- **Query Params**: 
  - `page`: Số trang hiện tại (mặc định 1)
  - `limit`: Số lượng item mỗi trang (mặc định 10)
  - `status`: Lọc theo trạng thái (high, medium, low, new)
  - `date`: Lọc theo ngày
- **Response**: Thêm object `pagination` chứa `{ total, page, limit, totalPages }`.

### 2.2. Task Controller (`task.controller.js`)
- **Endpoint**: `getTasks`
- **Query Params**: 
  - `page`, `limit`
  - `priority`: Lọc theo mức độ ưu tiên
  - `assignee`: Lọc theo nhân viên được giao
  - `date`: Lọc theo ngày tạo
- **Response**: Thêm object `pagination`.

### 2.3. Response Controller (`response.controller.js`)
- **Endpoint**: `getResponses`
- **Query Params**: 
  - `page`, `limit`
  - `employeeId`: Lọc theo nhân viên
  - `date`: Lọc theo ngày tạo
- **Response**: Thêm object `pagination`.

### 2.4. Request Controller (`request.controller.js`)
- **Endpoint**: `getRequests`
- **Query Params**: 
  - `page`, `limit`
  - `employeeId`: Lọc theo nhân viên
  - `date`: Lọc theo ngày gửi
- **Response**: Thêm object `pagination`.

## 3. Thay Đổi Frontend

### 3.1. Components Mới
- **`PaginationCustom`** (`Frontend/src/components/ui/pagination-custom.tsx`)
  - Component tái sử dụng được xây dựng trên nền tảng `shadcn/ui`.
  - Chức năng: Hiển thị dãy số trang, nút Previous/Next, và xử lý logic hiển thị dấu `...` (ellipsis) khi số lượng trang lớn.

### 3.2. Services
Cập nhật các file service để hỗ trợ truyền tham số và định nghĩa lại interface response:
- **`email.service.ts`**: Cập nhật `getEmails` nhận `GetEmailsParams`.
- **`task.service.ts`**: Cập nhật `getTasks` nhận `GetTasksParams`.
- **`response.service.ts`**: Cập nhật `getResponses` nhận `GetResponsesParams`.
- **`request.service.ts`**: Cập nhật `getRequests` nhận `GetRequestsParams`.

### 3.3. Pages (Giao Diện)
Cập nhật logic tại các trang để tích hợp phân trang server-side:
- **Emails Page (`Emails.tsx`)**: 
  - Quản lý state `currentPage`, `totalPages`.
  - Tích hợp bộ lọc Status và Date gọi lại API.
  - Thay thế logic lọc client-side cũ.
- **Tasks Page (`Tasks.tsx`)**: 
  - Tích hợp phân trang.
  - Bộ lọc Priority, Employee, Date kích hoạt fetch lại dữ liệu từ server.
- **Responses Page (`Responses.tsx`)** & **Requests Page (`Requests.tsx`)**:
  - Tương tự, chuyển đổi sang phân trang server-side và lọc theo Employee/Date.

## 4. Lưu Ý
- Khi thay đổi bộ lọc (filter), trang hiện tại (`currentPage`) sẽ tự động reset về 1 để đảm bảo hiển thị đúng dữ liệu.
- Dữ liệu được tải theo từng trang (mặc định 10 items/trang), giúp giảm tải cho client khi số lượng bản ghi lớn.
