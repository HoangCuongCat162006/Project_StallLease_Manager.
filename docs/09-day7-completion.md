# Day 7 Completion Checklist

## Mục tiêu

Hoàn thành vertical slice đặt cọc giữ chỗ sau khi đơn thuê được duyệt: staff duyệt hồ sơ -> hệ thống tạo yêu cầu đặt cọc -> tenant thanh toán cọc demo -> đơn chuyển sang trạng thái đã đặt cọc.

## Backend đã hoàn thành

- Thêm module `payment`.
- Thêm entity:
  - `PaymentTransaction`
- Thêm enum:
  - `PaymentType`: `DEPOSIT`, `MONTHLY_RENT`
  - `PaymentStatus`: `UNPAID`, `PAID`, `OVERDUE`, `CANCELLED`
  - `PaymentMethod`: `MOCK`, `VNPAY`, `MOMO`, `CASH`
- Thêm repository:
  - `PaymentTransactionRepository`
- Thêm DTO:
  - `PaymentResponse`
  - `MockDepositPaymentRequest`
- Mở rộng `LeaseApplicationResponse` để trả thêm:
  - `depositPaymentId`
  - `depositPaymentStatus`
  - `depositDueAt`
  - `depositPaidAt`
  - `depositPaymentMethod`
  - `depositTransactionCode`

## API đã có

Tenant:

```text
POST /api/tenant/applications/{id}/deposit/mock-pay
```

Admin/Staff vẫn dùng:

```text
PATCH /api/admin/applications/{id}/review
```

Khi staff gửi status `APPROVED`, backend tự chuyển đơn sang `DEPOSIT_PENDING` và tạo giao dịch cọc `UNPAID`.

## Luồng nghiệp vụ

- Đơn mới vẫn bắt đầu từ `PENDING`.
- Staff/admin duyệt hồ sơ bằng action `APPROVED`.
- Backend:
  - Giữ chỗ gian hàng bằng trạng thái `RESERVED`.
  - Tạo yêu cầu đặt cọc trong 7 ngày.
  - Chuyển đơn sang `DEPOSIT_PENDING`.
- Tenant bấm thanh toán cọc demo.
- Backend:
  - Ghi `PaymentTransaction` là `PAID`.
  - Gán `PaymentMethod = MOCK`.
  - Sinh mã giao dịch dạng `MOCK-{applicationId}-{suffix}`.
  - Chuyển đơn sang `DEPOSIT_PAID`.
- Đơn đã `DEPOSIT_PAID` không cho staff đổi lại kết quả duyệt.

## Dashboard đã mở rộng

`GET /api/admin/dashboard/summary` có thêm:

```text
pendingApplications
depositPendingApplications
depositPaidApplications
depositPendingAmount
depositPaidAmount
```

## Frontend đã hoàn thành

- Trang `/tenant/applications/new` có thêm:
  - Timeline trạng thái hồ sơ thuê.
  - Card đặt cọc giữ chỗ.
  - Hạn thanh toán cọc.
  - Nút `Thanh toán cọc demo`.
  - Mã giao dịch sau khi thanh toán.
  - Trạng thái thanh toán cọc.
- Dashboard `/admin` có thêm:
  - KPI `Chờ đặt cọc`.
  - Doanh thu panel hiển thị cọc chờ thu và cọc đã thu.
  - Panel duyệt đơn hiển thị tiền cọc, hạn cọc, trạng thái cọc, phương thức và mã giao dịch.
  - Nút duyệt đổi thành `Yêu cầu cọc`.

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

Smoke test Day 7 đã kiểm tra:

```text
User mới đăng ký -> tạo đơn thuê C-06 -> staff duyệt -> đơn DEPOSIT_PENDING -> tenant thanh toán cọc mock -> đơn DEPOSIT_PAID -> gian C-06 vẫn RESERVED
```

## Demo flow

1. Mở `http://127.0.0.1:5173/stalls`.
2. Chọn một gian đang `Sẵn sàng`.
3. Bấm `Đăng ký thuê gian này`.
4. Đăng nhập user và gửi đơn thuê.
5. Đăng nhập `staff@gmail.com / 123456`.
6. Vào `/admin`, tab `Đơn thuê`.
7. Chọn đơn và bấm `Yêu cầu cọc`.
8. Đăng nhập lại user.
9. Vào `Đơn thuê`.
10. Bấm `Thanh toán cọc demo`.
11. Kiểm tra đơn chuyển sang `Đã đặt cọc` và có mã giao dịch.

## Việc tiếp theo cho Day 8

- Tạo hợp đồng thuê từ đơn đã đặt cọc.
- Tenant xem hợp đồng.
- Xuất/tải hợp đồng PDF bản demo.
