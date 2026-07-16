# Kế hoạch và tiến độ 9 ngày - StallLease Manager

## Mục đích

Tài liệu này là nguồn tiến độ chính của dự án. Các mốc phát triển trước đây được gộp lại thành đúng 9 ngày làm việc từ 07/07/2026 đến 15/07/2026. Việc gộp chỉ thay đổi cách báo cáo, không loại bỏ chức năng đã hoàn thành.

## Ngày 1 - 07/07/2026

**Chủ đề:** Phân tích yêu cầu, nền tảng và public catalog.

- Xác định vai trò Public, Tenant, Staff và Admin.
- Phác thảo phạm vi SRS, kiến trúc backend/frontend, database, API và route.
- Khởi tạo Spring Boot, React/TypeScript và cấu trúc dự án.
- Xây dựng Area/Stall, seed 3 khu và 30 gian hàng.
- Hoàn thành API public catalog, dashboard summary, landing page, danh sách/chi tiết gian hàng, form yêu cầu thuê, chatbot FAQ và khung admin.

**Đối chiếu:** `backend/src/main`, `frontend/src`, `docs/01-project-blueprint.md`.

## Ngày 2 - 08/07/2026

**Chủ đề:** Xác thực, phân quyền và catalog nâng cao.

- Đăng ký, xác thực email bằng OTP, đăng nhập JWT, mã hóa BCrypt và lấy thông tin tài khoản hiện tại.
- Phân quyền ADMIN, STAFF và USER; bảo vệ route backend/frontend.
- Quên/đặt lại mật khẩu bằng OTP có thời hạn và giới hạn số lần thử.
- Lọc gian theo khu, trạng thái, loại, từ khóa; gợi ý gian hàng theo mức phù hợp.

**Đối chiếu:** `backend/src/main/java/com/stalllease/manager/auth`, `publicsite`, các trang auth/public của frontend.

## Ngày 3 - 09/07/2026

**Chủ đề:** Quản trị gian hàng, hồ sơ tenant và đơn thuê.

- CRUD khu vực/gian hàng, quản trị trạng thái, floor map tương tác và KPI liên quan.
- Tenant cập nhật hồ sơ cá nhân/doanh nghiệp, upload, liệt kê và tải giấy tờ.
- Tenant tạo/xem đơn đăng ký thuê.
- Admin/Staff lọc, xét duyệt, yêu cầu bổ sung hoặc từ chối đơn; gian được duyệt chuyển sang `RESERVED`.

**Đối chiếu:** các module `stall`, `tenant`, `lease` và giao diện Admin/Tenant.

## Ngày 4 - 10/07/2026

**Chủ đề:** Đặt cọc, giữ chỗ và hợp đồng.

- Tạo giao dịch cọc khi đơn được duyệt.
- Thanh toán cọc mock; cập nhật `DEPOSIT_PENDING` và `DEPOSIT_PAID`.
- Tạo hợp đồng `ACTIVE` từ đơn đã cọc; chuyển gian sang `OCCUPIED`.
- Admin quản lý/gia hạn; tenant xem và tải hợp đồng demo.

**Đối chiếu:** các module `payment`, `contract`, `lease` và giao diện hợp đồng.

## Ngày 5 - 11/07/2026

**Chủ đề:** Hóa đơn, công nợ và doanh thu.

- Sinh hóa đơn thuê theo tháng cho hợp đồng đang hiệu lực.
- Lọc công nợ theo kỳ/trạng thái và thanh toán mock phía tenant.
- KPI tổng hóa đơn, đã thu, còn phải thu và quá hạn.
- Báo cáo doanh thu theo kỳ, biểu đồ và xuất CSV.

**Đối chiếu:** các module `billing`, `payment`, API báo cáo và giao diện thanh toán.

## Ngày 6 - 12/07/2026

**Chủ đề:** Vận hành, thông báo và việc cần làm.

- Cảnh báo hợp đồng sắp hết hạn và luồng gia hạn.
- Thông báo cho người dùng; đếm chưa đọc, đọc từng thông báo hoặc đọc tất cả.
- Tổng hợp task động cho Admin/Staff từ đơn thuê, cọc, hợp đồng và hóa đơn.
- Lọc task theo loại/ưu tiên và xuất CSV.

**Đối chiếu:** các module `contract`, `notification`, `task` và tab quản trị.

## Ngày 7 - 13/07/2026

**Chủ đề:** Dashboard tenant và chuẩn hóa dữ liệu.

- Dashboard tenant gồm hồ sơ, hợp đồng, công nợ, thông báo và việc cần làm.
- Rà soát entity, quan hệ, trạng thái nghiệp vụ và ERD.
- Chuẩn hóa file SQL MySQL, script import và cấu hình credential qua biến môi trường.

**Đối chiếu:** module `tenant/dashboard`, `docs/12-database-design.md`, `backend/database/stalllease_manager_mysql.sql`.

## Ngày 8 - 14/07/2026

**Chủ đề:** Hoàn thiện chức năng và kiểm thử.

- Admin/Staff lọc hồ sơ tenant, xem/tải giấy tờ và cập nhật trạng thái xác minh.
- Admin quản lý tài khoản, phân quyền và các cấu hình vận hành lưu trong database.
- Rà soát smoke test backend, lint/build frontend và luồng demo.
- Khắc phục lỗi chặn demo và xác nhận các tiêu chí nghiệm thu chức năng.

**Đối chiếu:** `backend/src/test`, `frontend/package.json` và các luồng Admin/Tenant.

## Ngày 9 - 15/07/2026

**Chủ đề:** Kiểm thử hồi quy và tái kiểm thử cuối cùng.

- Kiểm thử hồi quy các luồng Public, Tenant, Staff và Admin trên toàn hệ thống.
- Kiểm tra luồng end-to-end từ catalog, hồ sơ, đơn thuê, đặt cọc, hợp đồng, hóa đơn đến báo cáo/vận hành.
- Kiểm tra phân quyền, chuyển trạng thái nghiệp vụ, upload/download và các chức năng xuất dữ liệu.
- Sửa lỗi blocker/critical phát hiện trong quá trình kiểm thử và tái kiểm thử cho đến khi đạt tiêu chí nghiệm thu.
- Chỉ đồng bộ hồ sơ bàn giao và chốt trạng thái dự án sau khi vòng kiểm thử cuối thành công.

**Đối chiếu:** `backend/src/test`, `frontend/package.json`, ma trận phân quyền, luồng demo end-to-end và SRS phiên bản 2.0.

## Trạng thái tổng kết

- Phạm vi dự án được cố định trong 9 ngày; Ngày 9 là ngày kiểm thử lại cuối cùng và chỉ chốt nghiệm thu sau khi không còn lỗi blocker/critical.
- Luồng nghiệp vụ chính: catalog -> hồ sơ -> đơn thuê -> cọc -> hợp đồng -> hóa đơn -> báo cáo/vận hành.
- Thanh toán hiện là mock/demo, chưa tích hợp cổng thanh toán thật.
- Ký số hợp đồng và triển khai production nằm ngoài phạm vi bản demo.

## Bổ sung nghiệm thu Task 12 - Responsive UI/UX

Task 12 được thực hiện sau vòng hoàn thiện chức năng để rà soát giao diện trên toàn bộ vai trò Visitor, Tenant, Staff và Admin. Phạm vi gồm navigation, dashboard, bảng dữ liệu, biểu mẫu, card, popover, dialog và chatbot tại các breakpoint mobile, tablet và desktop.

Kết quả nghiệm thu ngày 16/07/2026:

- Không còn tràn ngang ở cấp trang trong các viewport đã kiểm tra.
- Điều hướng Admin/Staff trên mobile dùng drawer, có backdrop và hỗ trợ phím `Escape`.
- Bảng CRUD giữ cấu trúc dữ liệu và cuộn ngang bên trong khung trên màn hình nhỏ.
- Form, card và action tự chuyển số cột; input mobile dùng kích thước phù hợp để tránh zoom ngoài ý muốn.
- Frontend lint/build thành công; backend đạt `20/20` test.
- Không phát hiện lỗi console trong các màn hình được kiểm tra trực quan.
