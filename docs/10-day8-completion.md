# Day 8 Completion Checklist

## Mục tiêu

Hoàn thành vertical slice hợp đồng thuê: staff tạo hợp đồng từ đơn đã đặt cọc, gian hàng chuyển sang đang thuê, tenant xem danh sách hợp đồng và tải bản hợp đồng demo.

## Backend đã làm

### Module contract

Đã thêm module `contract` gồm:

- `LeaseContract`
- `ContractStatus`
- `LeaseContractRepository`
- `LeaseContractService`
- DTO request/response cho hợp đồng
- Controller cho admin/staff và tenant

### API admin/staff

```http
GET /api/admin/contracts
GET /api/admin/contracts?status=ACTIVE
POST /api/admin/contracts/from-application/{applicationId}
```

Luồng tạo hợp đồng:

1. Staff chọn đơn thuê có trạng thái `DEPOSIT_PAID`.
2. Hệ thống kiểm tra đơn chưa có hợp đồng.
3. Tạo mã hợp đồng dạng `HD-yyyyMMdd-xxxxx`.
4. Tạo hợp đồng trạng thái `ACTIVE`.
5. Chuyển gian hàng sang `OCCUPIED`.

### API tenant

```http
GET /api/tenant/contracts
GET /api/tenant/contracts/{id}/download
```

Tenant chỉ xem và tải được hợp đồng của chính mình. File tải về hiện là bản HTML demo để chạy ổn định trong môi trường học tập; bước sau có thể nâng lên PDF.

## Frontend đã làm

### Admin dashboard

Đã thêm tab `Hợp đồng` trong `/admin`:

- Lọc hợp đồng theo trạng thái.
- Xem mã hợp đồng, gian hàng, tenant, thời hạn thuê, tiền cọc.
- Tạo hợp đồng trực tiếp trong panel duyệt đơn khi đơn đã đặt cọc.
- Hiển thị hợp đồng đã liên kết với đơn thuê.

### Tenant

Đã thêm trang:

```text
/tenant/contracts
```

Tenant có thể:

- Xem danh sách hợp đồng thuê của mình.
- Xem trạng thái hợp đồng.
- Xem thời hạn thuê, tiền cọc, giá thuê tháng.
- Tải hợp đồng demo về máy.

## Kiểm thử

Smoke test backend Day 8 đã kiểm tra:

1. Tenant đăng ký thuê gian.
2. Staff duyệt đơn và tạo yêu cầu đặt cọc.
3. Tenant thanh toán cọc demo.
4. Staff tạo hợp đồng từ đơn đã đặt cọc.
5. Tenant xem được hợp đồng của mình.
6. Tenant tải được file hợp đồng.
7. Gian hàng chuyển sang `OCCUPIED`.

Kết quả đã chạy:

```text
Backend: ./mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thành công
```

## Demo flow Day 8

1. Chạy backend bằng profile `demo`.
2. Chạy frontend.
3. Đăng nhập tenant, tạo đơn thuê gian.
4. Đăng nhập staff/admin, duyệt đơn để yêu cầu đặt cọc.
5. Tenant thanh toán cọc demo tại trang đơn thuê.
6. Staff/admin quay lại đơn thuê và bấm `Tạo hợp đồng thuê`.
7. Tenant mở `Hợp đồng` để xem và tải hợp đồng.

## Việc tiếp theo cho Day 9

- Sinh hóa đơn tiền thuê theo tháng.
- Lịch sử thanh toán của tenant.
- Bộ lọc công nợ cho admin/staff.
- Có thể nâng file hợp đồng từ HTML demo sang PDF.
