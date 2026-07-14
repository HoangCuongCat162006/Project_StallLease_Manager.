# Day 16 Completion Checklist

## Mục tiêu

Hoàn thiện phần database để dự án có thể nộp, trình bày và chạy MySQL rõ ràng hơn. Day 16 tập trung vào việc chuẩn hóa tài liệu CSDL, tạo file SQL mới đúng tiến độ hiện tại và hướng dẫn import dễ làm theo trong PowerShell/MySQL Workbench.

## Đã rà soát

- Backend hiện có các nhóm entity chính: tài khoản, hồ sơ khách thuê, giấy tờ, khu, gian hàng, đơn thuê, hợp đồng, thanh toán/hóa đơn và thông báo.
- File SQL cũ đã có schema tương ứng nhưng tên `day9` dễ gây nhầm vì dự án đã đi tới Day 15.
- Chức năng `Việc cần làm` không cần bảng riêng vì đang được tổng hợp động từ dữ liệu đơn thuê, hợp đồng, thanh toán và thông báo.
- Cấu hình MySQL nên dùng biến môi trường để dễ đổi tài khoản/mật khẩu trên máy khác.

## Backend/database đã làm

### File SQL Day 16

Đã thêm file:

```text
backend/database/stalllease_manager_mysql_day16.sql
```

File này dùng để nộp và import MySQL hiện tại. Nội dung gồm:

- Reset database demo `stalllease_manager`.
- Tạo database với charset `utf8mb4`.
- Tạo toàn bộ bảng chính.
- Tạo khóa chính, khóa ngoại, unique key, index và check constraint.
- Seed tài khoản demo, hồ sơ khách thuê mẫu, khu và gian hàng mẫu.

### Script import Day 16

Đã thêm script:

```text
backend/database/import-day16.ps1
```

Cách chạy:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend\database"
.\import-day16.ps1
```

Nếu MySQL không nằm trong PATH:

```powershell
.\import-day16.ps1 -MysqlPath "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
```

### Cấu hình MySQL linh hoạt hơn

Đã chỉnh:

```text
backend/src/main/resources/application.properties
```

`DB_USERNAME` và `DB_PASSWORD` có thể truyền từ môi trường, mặc định vẫn phù hợp máy hiện tại:

```properties
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:123456}
```

## Tài liệu đã làm

Đã viết lại:

```text
docs/12-database-design.md
```

Tài liệu này có:

- Mục tiêu thiết kế database.
- ERD tổng quan bằng Mermaid.
- Danh sách bảng và mục đích từng bảng.
- Quan hệ chính.
- Trạng thái nghiệp vụ.
- Lý do thiết kế.
- Hướng dẫn import SQL bằng PowerShell.
- Hướng dẫn chạy backend với MySQL.

## Tài khoản demo

```text
admin@gmail.com / 123456
staff@gmail.com / 123456
user@gmail.com / 123456
```

## Ghi chú khi thuyết trình

Nếu thầy hỏi vì sao không có bảng `tasks`, trả lời:

```text
Việc cần làm được tổng hợp động từ các bảng nghiệp vụ như đơn thuê, hợp đồng, thanh toán và thông báo. Vì vậy không lưu task thành bảng riêng để tránh dữ liệu bị trùng hoặc sai lệch.
```

## Việc tiếp theo cho Day 17

- Hoàn thiện tài liệu báo cáo đồ án: mục tiêu, phân tích yêu cầu, thiết kế hệ thống, thiết kế database, luồng nghiệp vụ và ảnh giao diện.
- Hoặc làm thêm module quản lý khách thuê cho admin/staff để dự án có đủ CRUD nghiệp vụ hơn.
