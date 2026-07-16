# StallLease Manager

Hệ thống full-stack quản lý vòng đời thuê gian hàng: công bố gian hàng, hồ sơ khách thuê, đơn thuê, đặt cọc, hợp đồng, hóa đơn, thanh toán, báo cáo và tác vụ vận hành.

## Công nghệ

- Backend: Java 17, Spring Boot 3.5, Spring Security, JWT, Spring Data JPA.
- Frontend: React 19, TypeScript, Vite, Axios, React Router, Recharts.
- Database: MySQL cho môi trường chính; H2 in-memory cho demo và kiểm thử.

## Phạm vi triển khai trong 9 ngày

| Ngày | Thời gian | Nội dung chính |
|---|---|---|
| 1 | 07/07/2026 | Phân tích yêu cầu, kiến trúc, database, khởi tạo dự án, Area/Stall và public catalog. |
| 2 | 08/07/2026 | Đăng ký/đăng nhập JWT, phân quyền, OTP và catalog nâng cao/gợi ý gian hàng. |
| 3 | 09/07/2026 | Quản trị gian hàng, floor map, hồ sơ khách thuê, giấy tờ và đơn đăng ký thuê. |
| 4 | 10/07/2026 | Đặt cọc mock, giữ chỗ, tạo và tải hợp đồng thuê. |
| 5 | 11/07/2026 | Hóa đơn tháng, công nợ, thanh toán mock, báo cáo doanh thu và xuất CSV. |
| 6 | 12/07/2026 | Gia hạn hợp đồng, thông báo, task vận hành, bộ lọc và xuất CSV. |
| 7 | 13/07/2026 | Dashboard tenant, chuẩn hóa database, ERD và script import MySQL. |
| 8 | 14/07/2026 | Quản trị/xác minh hồ sơ tenant, rà soát luồng demo, smoke test backend và lint/build frontend. |
| 9 | 15/07/2026 | Kiểm thử hồi quy toàn hệ thống, tái kiểm thử lỗi đã sửa và xác nhận điều kiện nghiệm thu cuối. |

Chi tiết: [Kế hoạch và tiến độ 9 ngày](docs/02-ke-hoach-tien-do-9-ngay.md).

## Cấu trúc quan trọng

```text
backend/                  Spring Boot API, database và smoke test
frontend/                 React application
docs/                     SRS, tiến độ 9 ngày và thiết kế database
tools/                    Script chạy full-stack
README.md                 Hướng dẫn chính
dev.cmd / dev.ps1         Chạy backend và frontend cùng lúc
```

## Chạy nhanh bằng H2 demo

Từ thư mục gốc dự án:

```powershell
.\dev.cmd
```

Hoặc chạy từng phần:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="demo"
.\mvnw.cmd spring-boot:run
```

```powershell
cd frontend
npm ci
npm run dev
```

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- Health check: `http://localhost:8080/actuator/health`

## Chạy với MySQL

File database chính:

```text
backend/database/stalllease_manager_mysql.sql
```

Import bằng PowerShell:

```powershell
cd backend/database
.\import-mysql.ps1
```

Sau đó chạy từ thư mục gốc:

```powershell
.\dev.cmd -Profile mysql
```

Các biến môi trường có thể cấu hình: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `UPLOAD_DIR`.

## Cấu hình VNPay sandbox

Ứng dụng giữ nút thanh toán mock để kiểm thử nội bộ. Để bật nút chuyển sang cổng VNPay sandbox, cấu hình các biến sau trước khi chạy backend:

```powershell
$env:VNPAY_ENABLED="true"
$env:VNPAY_TMN_CODE="ma-website-do-vnpay-cap"
$env:VNPAY_HASH_SECRET="chuoi-bi-mat-do-vnpay-cap"
$env:VNPAY_RETURN_URL="http://localhost:8080/api/payments/vnpay/return"
$env:VNPAY_FRONTEND_RETURN_URL="http://localhost:5173/payment/vnpay/return"
```

Trên trang quản trị merchant VNPay, cấu hình IPN URL trỏ tới `http://localhost:8080/api/payments/vnpay/ipn` hoặc URL backend công khai tương ứng. Khi triển khai thật, backend phải có HTTPS và truy cập được từ Internet để nhận IPN. Không commit `VNPAY_HASH_SECRET` vào Git.

Hợp đồng và hóa đơn của tenant được tải dưới dạng PDF A4 tại màn hình hợp đồng và thanh toán. Hai bản mẫu đã kiểm tra render nằm trong `output/pdf`.

## Tài khoản demo

| Vai trò | Email | Mật khẩu demo |
|---|---|---|
| Admin | `admin@gmail.com` | `123456` |
| Staff | `staff@gmail.com` | `123456` |
| Tenant | `user@gmail.com` | `123456` |

Chỉ dùng các mật khẩu trên cho môi trường demo; phải đổi khi triển khai thật.

## Kiểm tra dự án

Backend:

```powershell
cd backend
.\mvnw.cmd test
```

Frontend:

```powershell
cd frontend
npm run lint
npm run build
```

### Nghiệm thu Task 12 - Responsive UI/UX

Task 12 đã hoàn tất việc rà soát giao diện cho Visitor, Tenant, Staff và Admin:

- Chuẩn hóa breakpoint cho mobile, tablet và desktop; loại bỏ tràn ngang ngoài ý muốn.
- Chuyển điều hướng Admin/Staff trên màn hình nhỏ thành drawer có backdrop, hỗ trợ đóng bằng phím `Escape`.
- Chuẩn hóa bảng dữ liệu cuộn trong khung, form một cột trên mobile, vùng chạm tối thiểu và cỡ chữ input phù hợp thiết bị cảm ứng.
- Giới hạn popover, dialog, chatbot và menu theo chiều cao viewport; hỗ trợ safe area và reduced motion.
- Đã kiểm tra trực quan tại các độ rộng 320px, 390px, 768px và 1440px.

Kết quả nghiệm thu gần nhất ngày 16/07/2026:

- Backend: `20` test đạt, không có failure/error/skipped.
- Frontend: `npm run lint` đạt.
- Frontend: `npm run build` đạt.
- Source không còn marker `TODO`, `FIXME` hoặc `HACK`.

## Tài liệu chính

- [Kế hoạch và tiến độ 9 ngày](docs/02-ke-hoach-tien-do-9-ngay.md)
- [Thiết kế database](docs/12-database-design.md)
- [SRS StallLease Manager bản 9 ngày](docs/SRS_StallLease_Manager_9_Days.docx)

## Đưa code lên GitHub để kiểm tra tiến độ

Không đưa `node_modules`, `target`, `dist`, `.idea`, file log, database H2 hoặc thư mục upload lên GitHub. Sau khi kiểm tra danh sách file:

```powershell
git add .
git status
git commit -m "docs: consolidate StallLease project into 9-day progress"
git push -u origin main
```

## Dữ liệu trình diễn và vận hành

Khi chạy `demo` bằng `./dev.cmd`, backend tự tạo 8 tenant, 10 hợp đồng và 30 hóa đơn với nhiều trạng thái để dashboard có dữ liệu trình bày. Các tài khoản `tenant01@stalllease.demo` đến `tenant07@stalllease.demo` đều dùng mật khẩu demo `123456`.

Các luồng vận hành bổ sung:

- Admin/Staff chấm dứt hợp đồng đang hiệu lực; gian hàng được trả về trạng thái sẵn sàng và công nợ chưa thanh toán của hợp đồng được hủy.
- Admin/Staff hủy từng hóa đơn chưa thanh toán và lưu đầy đủ thời điểm, lý do hủy.
- Tenant gửi/theo dõi phiếu tại `/tenant/support`; Admin/Staff xử lý tại `/admin/support`.
- Dữ liệu nghiệp vụ mẫu mặc định tắt ngoài profile `demo`; có thể bật có chủ đích bằng `APP_SEED_DEMO_BUSINESS_DATA=true`.

Luôn xem lại `git status` trước khi commit để bảo đảm không có file bí mật hoặc file sinh tự động.
