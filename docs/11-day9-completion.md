# Day 9 Completion Checklist

## Mục tiêu

Hoàn thành vertical slice công nợ sau hợp đồng: staff/admin tạo hóa đơn tiền thuê theo tháng, tenant xem hóa đơn và thanh toán demo, dashboard có chỉ số công nợ tiền thuê.

## Backend đã làm

### Mở rộng payment transaction

`payment_transactions` đã được dùng cho cả:

- `DEPOSIT`: tiền cọc giữ chỗ từ Day 7.
- `MONTHLY_RENT`: hóa đơn tiền thuê tháng từ Day 9.

Đã bổ sung thông tin cho hóa đơn thuê:

- `leaseContract`
- `billingPeriod` dạng `yyyy-MM`
- `dueAt`
- `paidAt`
- `paymentMethod`
- `transactionCode`

### API admin/staff

```http
GET /api/admin/rent-invoices
GET /api/admin/rent-invoices?status=UNPAID&billingPeriod=2026-07
POST /api/admin/rent-invoices/contracts/{contractId}
POST /api/admin/rent-invoices/generate-current-month
```

Luồng tạo hóa đơn:

1. Chỉ tạo hóa đơn cho hợp đồng `ACTIVE`.
2. Mỗi hợp đồng chỉ có một hóa đơn cho một kỳ `yyyy-MM`.
3. Số tiền hóa đơn lấy từ `monthlyRent` của hợp đồng.
4. Hạn thanh toán mặc định là ngày 05 của kỳ hóa đơn.
5. Hóa đơn quá hạn tự chuyển sang `OVERDUE` khi mở danh sách hoặc dashboard.

### API tenant

```http
GET /api/tenant/rent-invoices
POST /api/tenant/rent-invoices/{id}/mock-pay
```

Tenant chỉ xem và thanh toán được hóa đơn thuộc hợp đồng của chính mình.

### Dashboard summary

Đã bổ sung các chỉ số:

```text
rentUnpaidInvoices
rentOverdueInvoices
rentUnpaidAmount
rentOverdueAmount
rentPaidAmount
```

## Frontend đã làm

### Admin dashboard

Đã thêm tab `Công nợ` trong `/admin`:

- Lọc hóa đơn theo trạng thái.
- Lọc hóa đơn theo kỳ tháng.
- Xem tenant, gian hàng, hợp đồng, hạn thanh toán, số tiền, trạng thái.
- Sinh hóa đơn tháng hiện tại cho toàn bộ hợp đồng active.
- Tạo hóa đơn tháng trực tiếp từ tab `Hợp đồng`.
- KPI dashboard hiển thị công nợ thuê.

### Tenant

Đã thêm trang:

```text
/tenant/payments
```

Tenant có thể:

- Xem tổng tiền chưa thanh toán, quá hạn, đã thanh toán.
- Xem từng hóa đơn tiền thuê theo kỳ.
- Thanh toán demo hóa đơn chưa thanh toán/quá hạn.
- Xem mã giao dịch sau khi thanh toán.

## Kiểm thử

Smoke test backend Day 9 đã kiểm tra:

1. Tenant tạo đơn thuê.
2. Staff duyệt đơn và tạo yêu cầu đặt cọc.
3. Tenant thanh toán cọc demo.
4. Staff tạo hợp đồng.
5. Staff tạo hóa đơn tiền thuê theo tháng.
6. Tenant xem được hóa đơn.
7. Tenant thanh toán hóa đơn demo.
8. Hóa đơn chuyển sang `PAID` và có mã giao dịch `RENT-...`.
9. Gian hàng vẫn ở trạng thái `OCCUPIED`.

Kết quả đã chạy:

```text
Backend: ./mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thành công
```

## Demo flow Day 9

1. Chạy backend profile `demo`.
2. Chạy frontend.
3. Hoàn tất flow Day 8 để có hợp đồng active.
4. Admin mở `/admin`, vào tab `Hợp đồng`, bấm `Tạo hóa đơn tháng`.
5. Admin vào tab `Công nợ` để xem hóa đơn vừa tạo.
6. Tenant mở `Thanh toán`, bấm `Thanh toán demo`.
7. Admin refresh tab `Công nợ` để thấy hóa đơn chuyển sang `Đã thanh toán`.

## Việc tiếp theo cho Day 10

- Báo cáo doanh thu theo tháng.
- Xuất CSV/Excel danh sách công nợ.
- Nhắc hạn thanh toán cho tenant.
- Nâng thanh toán demo thành cổng VNPay/MoMo giả lập chi tiết hơn.
