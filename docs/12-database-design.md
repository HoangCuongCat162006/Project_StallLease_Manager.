# Thiết kế Database - StallLease Manager

## Mục tiêu thiết kế

Database được thiết kế cho hệ thống quản lý thuê gian hàng theo luồng nghiệp vụ:

```text
Khách thuê -> Hồ sơ thuê -> Đơn thuê -> Đặt cọc -> Hợp đồng -> Hóa đơn tiền thuê -> Báo cáo/nhắc việc
```

Thiết kế hiện tại phục vụ tốt cho demo đồ án, chạy MySQL thật và giải thích với giảng viên. File SQL hoàn chỉnh nằm ở:

```text
backend/database/stalllease_manager_mysql_day16.sql
```

## ERD tổng quan

```mermaid
erDiagram
  APP_USERS ||--o| TENANT_PROFILES : owns
  APP_USERS ||--o{ PASSWORD_RESET_OTPS : receives
  APP_USERS ||--o{ LEASE_APPLICATIONS : reviews
  APP_USERS ||--o{ LEASE_CONTRACTS : creates
  APP_USERS ||--o{ NOTIFICATIONS : receives

  TENANT_PROFILES ||--o{ TENANT_DOCUMENTS : uploads
  TENANT_PROFILES ||--o{ LEASE_APPLICATIONS : submits
  TENANT_PROFILES ||--o{ LEASE_CONTRACTS : signs

  AREAS ||--o{ STALLS : contains
  STALLS ||--o{ LEASE_APPLICATIONS : requested_for
  STALLS ||--o{ LEASE_CONTRACTS : leased_as

  LEASE_APPLICATIONS ||--o| LEASE_CONTRACTS : becomes
  LEASE_APPLICATIONS ||--o{ PAYMENT_TRANSACTIONS : has
  LEASE_CONTRACTS ||--o{ PAYMENT_TRANSACTIONS : generates
```

## Danh sách bảng

| Bảng | Mục đích |
|---|---|
| `app_users` | Lưu tài khoản đăng nhập, mật khẩu đã hash, vai trò `ADMIN`, `STAFF`, `USER`. |
| `password_reset_otps` | Lưu OTP quên mật khẩu đã hash, hạn dùng, số lần nhập sai và thời điểm đã dùng. |
| `tenant_profiles` | Lưu hồ sơ khách thuê, thông tin cá nhân/doanh nghiệp, mã số thuế, ngành kinh doanh. |
| `tenant_documents` | Lưu metadata giấy tờ khách thuê upload; file thật nằm trong thư mục `backend/uploads`. |
| `areas` | Lưu khu/khu vực mặt bằng, ví dụ khu A Food Court, khu B Kiosk. |
| `stalls` | Lưu từng gian hàng, diện tích, giá thuê, tiền cọc, vị trí lưới mặt bằng và trạng thái. |
| `lease_applications` | Lưu đơn đăng ký thuê gian, thời hạn thuê mong muốn, trạng thái xét duyệt. |
| `lease_contracts` | Lưu hợp đồng chính thức sau khi khách đặt cọc và nhân viên tạo hợp đồng. |
| `payment_transactions` | Lưu cả tiền cọc và hóa đơn tiền thuê tháng để dễ báo cáo công nợ/doanh thu. |
| `notifications` | Lưu thông báo nhắc hạn hợp đồng, nhắc hóa đơn, trạng thái đã đọc/chưa đọc. |

Ghi chú: chức năng `Việc cần làm` ở Day 13-14 không tạo bảng riêng. Backend tổng hợp task động từ các bảng `lease_applications`, `payment_transactions`, `lease_contracts` và `notifications`.

## Quan hệ chính

| Quan hệ | Ý nghĩa |
|---|---|
| `app_users` 1-1 `tenant_profiles` | Một tài khoản khách thuê có một hồ sơ thuê. |
| `areas` 1-n `stalls` | Một khu có nhiều gian hàng. |
| `tenant_profiles` 1-n `tenant_documents` | Một hồ sơ có nhiều giấy tờ upload. |
| `tenant_profiles` 1-n `lease_applications` | Một khách thuê có thể gửi nhiều đơn thuê. |
| `stalls` 1-n `lease_applications` | Một gian có thể được nhiều khách gửi đơn qua các thời điểm khác nhau. |
| `lease_applications` 1-1 `lease_contracts` | Một đơn đã đặt cọc chỉ tạo một hợp đồng chính thức. |
| `lease_applications` 1-n `payment_transactions` | Một đơn có thể phát sinh giao dịch đặt cọc. |
| `lease_contracts` 1-n `payment_transactions` | Một hợp đồng có nhiều hóa đơn tiền thuê theo tháng. |
| `app_users` 1-n `notifications` | Một người dùng nhận nhiều thông báo. |

## Trạng thái nghiệp vụ

### Vai trò tài khoản

```text
ADMIN
STAFF
USER
```

### Hồ sơ khách thuê

```text
DRAFT
PENDING_REVIEW
VERIFIED
NEED_MORE_INFO
REJECTED
```

### Gian hàng

```text
AVAILABLE
RESERVED
OCCUPIED
MAINTENANCE
```

### Đơn thuê

```text
PENDING
NEED_MORE_INFO
APPROVED
REJECTED
DEPOSIT_PENDING
DEPOSIT_PAID
```

### Hợp đồng

```text
DRAFT
ACTIVE
EXPIRED
TERMINATED
```

### Thanh toán

```text
UNPAID
PAID
OVERDUE
CANCELLED
```

`payment_transactions.type` phân biệt:

```text
DEPOSIT
MONTHLY_RENT
```

## Lý do thiết kế

- Tách `app_users` và `tenant_profiles` để hệ thống vừa quản lý đăng nhập, vừa quản lý hồ sơ thuê chi tiết.
- Tách `lease_applications` và `lease_contracts` vì đơn thuê là giai đoạn xét duyệt, hợp đồng là giai đoạn pháp lý sau đặt cọc.
- Dùng chung `payment_transactions` cho tiền cọc và tiền thuê tháng để báo cáo doanh thu/công nợ dễ mở rộng.
- Dùng `billing_period` dạng `yyyy-MM` để mỗi hợp đồng có một hóa đơn theo từng tháng.
- Thêm index ở các cột hay lọc: trạng thái gian, trạng thái đơn, trạng thái hợp đồng, trạng thái thanh toán, kỳ hóa đơn.
- Không tạo bảng task riêng vì task hiện tại là dữ liệu tổng hợp theo thời gian thực, tránh trùng lặp dữ liệu.

## File SQL

File chính nên dùng khi nộp và chạy MySQL:

```text
backend/database/stalllease_manager_mysql_day16.sql
```

File này có:

- `DROP DATABASE IF EXISTS stalllease_manager` để reset dữ liệu demo.
- `CREATE DATABASE stalllease_manager` với charset `utf8mb4`.
- `CREATE TABLE` cho toàn bộ schema.
- Khóa chính, khóa ngoại, unique key, index và check constraint.
- Seed 3 tài khoản demo, 1 hồ sơ khách thuê mẫu, 3 khu và 30 gian hàng.

Tài khoản demo:

```text
admin@gmail.com / 123456
staff@gmail.com / 123456
user@gmail.com / 123456
```

## Cách import MySQL bằng PowerShell

Không dùng cú pháp này trong PowerShell:

```powershell
mysql -u root -p < file.sql
```

PowerShell dễ báo lỗi với toán tử `<`. Dùng script đã tạo:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend\database"
.\import-day16.ps1
```

Nếu MySQL không nằm trong PATH, truyền đường dẫn trực tiếp:

```powershell
.\import-day16.ps1 -MysqlPath "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
```

Sau khi nhập mật khẩu MySQL, nếu chạy thành công, MySQL Workbench sẽ có database:

```text
stalllease_manager
```

## Kết nối Spring Boot với MySQL

File cấu hình:

```text
backend/src/main/resources/application.properties
```

Cấu hình mặc định:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/stalllease_manager?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=utf8}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:123456}
```

Nếu mật khẩu MySQL của máy khác `123456`, có thể đổi trực tiếp trong `application.properties` hoặc chạy bằng biến môi trường `DB_PASSWORD`.

## Cách chạy backend với MySQL

Từ thư mục root dự án:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager"
.\dev.cmd -Profile mysql
```

Hoặc chạy riêng backend:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
.\mvnw.cmd spring-boot:run
```
