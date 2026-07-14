# Day 17 Completion Checklist

## Mục tiêu

Hoàn thiện phần quản trị khách thuê cho admin/staff. Trước Day 17, khách thuê đã có thể tự cập nhật hồ sơ và upload giấy tờ, nhưng phía quản trị chưa có màn hình riêng để rà soát, xem giấy tờ và xác minh hồ sơ.

## Backend đã làm

### API quản lý khách thuê

Đã thêm nhóm API:

```http
GET /api/admin/tenants
GET /api/admin/tenants/{profileId}/documents
GET /api/admin/tenants/{profileId}/documents/{documentId}/download
PATCH /api/admin/tenants/{profileId}/verification
```

Các API này nằm dưới `/api/admin/**`, nên chỉ tài khoản `ADMIN` hoặc `STAFF` gọi được.

### Lọc hồ sơ khách thuê

API danh sách hỗ trợ:

- Lọc theo trạng thái xác minh.
- Tìm kiếm theo tên hiển thị, email, tên doanh nghiệp hoặc số điện thoại.
- Trả thêm số giấy tờ đã upload để staff biết hồ sơ nào đã đủ tài liệu.

Ví dụ:

```http
GET /api/admin/tenants?status=PENDING_REVIEW&search=Mộc
```

### Xác minh hồ sơ

Staff/admin có thể cập nhật trạng thái:

```text
VERIFIED
NEED_MORE_INFO
REJECTED
PENDING_REVIEW
```

Khi cập nhật, hệ thống lưu thêm ghi chú xác minh vào hồ sơ khách thuê.

## Frontend đã làm

### Tab `Khách thuê` trong `/admin`

Đã thêm tab mới:

```text
Khách thuê
```

Tab này gồm:

- Bộ lọc trạng thái hồ sơ.
- Ô tìm kiếm tên/email/số điện thoại.
- Danh sách hồ sơ khách thuê.
- Thẻ trạng thái xác minh.
- Panel chi tiết hồ sơ.
- Danh sách giấy tờ đã upload.
- Nút tải giấy tờ để staff kiểm tra.
- Nút `Xác minh`, `Bổ sung`, `Từ chối`.

### Giao diện

Giao diện được thiết kế theo tone tối, kính mờ, vàng champagne và xanh emerald giống các phần admin hiện tại. Màu trạng thái được tách rõ:

- `Đã xác minh`: xanh.
- `Chờ duyệt` hoặc `Cần bổ sung`: vàng.
- `Từ chối`: đỏ/cam.
- `Bản nháp`: xanh xám.

## Database

Day 17 không cần thêm bảng mới.

Lý do: chức năng quản lý khách thuê dùng lại các bảng đã có:

```text
tenant_profiles
tenant_documents
app_users
```

## Kiểm thử

Đã chạy:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thành công
```

Smoke test backend đã kiểm tra thêm:

1. Tenant cập nhật hồ sơ.
2. Tenant upload giấy tờ.
3. Staff đăng nhập.
4. Staff xem danh sách hồ sơ chờ duyệt.
5. Staff xem danh sách giấy tờ của tenant.
6. Staff xác minh hồ sơ thành `VERIFIED`.

## Demo flow Day 17

1. Đăng nhập bằng `user@gmail.com / 123456`.
2. Vào `/tenant/profile`, cập nhật hồ sơ và upload giấy tờ.
3. Đăng xuất, đăng nhập bằng `staff@gmail.com / 123456`.
4. Vào `/admin`.
5. Chọn tab `Khách thuê`.
6. Chọn hồ sơ khách thuê.
7. Xem giấy tờ, ghi chú và bấm `Xác minh`, `Bổ sung` hoặc `Từ chối`.

## Việc tiếp theo cho Day 18

- Làm màn quản lý người dùng/tài khoản cho admin.
- Hoặc hoàn thiện tài liệu báo cáo đồ án kèm ảnh chụp giao diện và luồng nghiệp vụ.
