# Day 6 Completion Checklist

## Mục tiêu

Hoàn thành vertical slice đăng ký thuê: khách thuê chọn gian -> gửi đơn thuê -> staff/admin xem đơn -> duyệt, từ chối hoặc yêu cầu bổ sung.

## Backend đã hoàn thành

- Thêm module `lease`.
- Thêm entity:
  - `LeaseApplication`
- Thêm enum:
  - `LeaseApplicationStatus`: `PENDING`, `NEED_MORE_INFO`, `APPROVED`, `REJECTED`, `DEPOSIT_PENDING`, `DEPOSIT_PAID`
- Thêm repository:
  - `LeaseApplicationRepository`
- Thêm DTO:
  - `LeaseApplicationCreateRequest`
  - `LeaseApplicationReviewRequest`
  - `LeaseApplicationResponse`
- Thêm service:
  - `LeaseApplicationService`

## API đã có

Tenant:

```text
GET  /api/tenant/applications
POST /api/tenant/applications
```

Admin/Staff:

```text
GET   /api/admin/applications
GET   /api/admin/applications?status=PENDING
PATCH /api/admin/applications/{id}/review
```

## Luồng nghiệp vụ

- Khách thuê chỉ gửi đơn cho gian đang `AVAILABLE`.
- Một khách không thể gửi trùng đơn đang xử lý cho cùng một gian.
- Đơn mới có trạng thái `PENDING`.
- Staff/admin có thể đổi trạng thái đơn sang:
  - `APPROVED`
  - `NEED_MORE_INFO`
  - `REJECTED`
- Khi đơn được `APPROVED`, gian hàng tự chuyển sang `RESERVED`.
- Nếu gian đang `OCCUPIED` hoặc `MAINTENANCE`, backend không cho duyệt giữ chỗ.

## Frontend đã hoàn thành

- Thêm route:

```text
/tenant/applications/new
/tenant/applications/new?stallId={id}
```

- Trang chi tiết gian hàng có nút `Đăng ký thuê gian này`.
- Nếu chưa đăng nhập, người dùng được đưa qua login rồi quay lại đúng form đăng ký.
- Trang đăng ký thuê có:
  - Thông tin gian đã chọn.
  - Ngày bắt đầu thuê.
  - Ngày kết thúc thuê.
  - Ngành hàng dự kiến.
  - Ghi chú gửi staff.
  - Danh sách đơn thuê của tôi.
  - Ghi chú phản hồi từ staff.
- Header có thêm nút `Đơn thuê` khi đã đăng nhập.
- Dashboard admin có tab `Đơn thuê`.
- Tab `Đơn thuê` có:
  - Bộ lọc trạng thái đơn.
  - Danh sách đơn thuê.
  - Panel xem chi tiết đơn.
  - Nút `Duyệt`, `Bổ sung`, `Từ chối`.

## Kết quả kiểm thử

Backend:

```text
.\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

Smoke test Day 6 đã kiểm tra:

```text
User mới đăng ký -> tạo đơn thuê C-06 -> staff xem đơn PENDING -> staff APPROVED -> gian C-06 thành RESERVED
```

## Demo flow

1. Mở `http://127.0.0.1:5173/stalls`.
2. Chọn một gian đang `Sẵn sàng`.
3. Bấm `Đăng ký thuê gian này`.
4. Đăng nhập user nếu chưa đăng nhập.
5. Điền form và bấm `Gửi đơn thuê`.
6. Đăng nhập `staff@gmail.com / 123456`.
7. Vào `/admin`.
8. Chọn tab `Đơn thuê`.
9. Chọn đơn và bấm `Duyệt`, `Bổ sung` hoặc `Từ chối`.

## Việc tiếp theo cho Day 7

- Đặt cọc sau khi đơn được duyệt.
- Trạng thái thanh toán cọc.
- Chuyển đơn đã duyệt sang bước hợp đồng.
