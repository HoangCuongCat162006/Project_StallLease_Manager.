Bạn là senior full-stack engineer, BA, UI/UX designer và technical lead. Hãy giúp tôi xây dựng hoàn chỉnh dự án demo tên “StallLease Manager” từ đầu đến cuối.

Bối cảnh dự án:
StallLease Manager là hệ thống quản lý thuê gian hàng cho một khu du lịch/thương mại cao cấp, có food court, kiosk dịch vụ, quầy lưu niệm và khu bán hàng theo gian. Hệ thống phục vụ ban quản lý khu thương mại, nhân viên vận hành, khách thuê gian hàng và khách tham quan.

Mục tiêu:
Tạo một dự án code đầy đủ, chạy demo local, giao diện đẹp, hiện đại, sang trọng, đủ sâu nghiệp vụ để demo trực tiếp với giảng viên. Ưu tiên code chạy tốt trước, tài liệu SRS và kế hoạch sẽ làm sau.

Công nghệ:
Backend: Java 17, Spring Boot 3, Spring Security, JWT, BCrypt, Spring Data JPA, MySQL, Java Mail Sender, validation, Lombok.
Frontend: React + Vite, TypeScript nếu phù hợp, Tailwind CSS, shadcn/ui, lucide-react, recharts, axios, react-router-dom.
Database: MySQL, dùng spring.jpa.hibernate.ddl-auto=update trong giai đoạn demo.
Chạy local: backend localhost:8080, frontend localhost:5173.
Repo tổ chức thành 2 thư mục: backend và frontend.

Vai trò người dùng:
1. Visitor: không đăng nhập, xem trang giới thiệu, xem danh sách/khu vực/gian hàng có thể thuê, gửi đơn đăng ký thuê, chat nhanh với bot tư vấn.
2. Tenant/User: tự đăng ký, xác thực email/OTP, đăng nhập để xem hồ sơ, đơn thuê, hợp đồng, hóa đơn, thanh toán, tải hợp đồng/hóa đơn, upload giấy tờ.
3. Staff: duyệt hồ sơ, quản lý gian hàng, khách thuê, đơn đăng ký, hợp đồng, hóa đơn, thanh toán, tài liệu, yêu cầu hỗ trợ.
4. Admin: toàn quyền, quản lý user, phân quyền, cấu hình hệ thống, dashboard tổng, báo cáo.

Quy trình thuê gian hàng thực tế:
Visitor/User gửi đơn đăng ký thuê gian hàng.
User phải có tài khoản và xác thực email.
User upload giấy tờ: CCCD/đăng ký kinh doanh/giấy phép ngành hàng nếu có.
Staff kiểm tra hồ sơ và duyệt/từ chối/yêu cầu bổ sung.
Nếu hồ sơ được duyệt, hệ thống tạo yêu cầu đặt cọc giữ chỗ trong thời hạn nhất định.
User thanh toán cọc qua VNPay sandbox trước; MoMo có thể làm mock/sandbox nếu chưa có key.
Sau khi cọc thành công, Staff tạo hợp đồng thuê.
Tenant có thể xem, tải hợp đồng PDF, xem hóa đơn, thanh toán phí thuê.
Nếu quá hạn thanh toán, hóa đơn chuyển trạng thái overdue.
Hợp đồng gần hết hạn phải hiện cảnh báo trên dashboard.

Module bắt buộc:
1. Auth: đăng ký, đăng nhập, JWT, phân quyền route, quên mật khẩu bằng OTP gửi email, reset mật khẩu.
2. Public site: landing page sang trọng, danh sách gian hàng trống, chi tiết gian hàng, form đăng ký thuê, chatbot tư vấn nhanh.
3. Dashboard Admin/Staff: KPI tổng gian hàng, gian trống, đang thuê, chờ duyệt, doanh thu tháng, công nợ, hợp đồng sắp hết hạn, biểu đồ doanh thu 6 tháng.
4. Area/Stall management: khu vực, dãy/tầng, mã gian, loại gian, diện tích, giá thuê, tiền cọc, trạng thái AVAILABLE/RESERVED/OCCUPIED/MAINTENANCE.
5. Tenant management: hồ sơ khách thuê, loại cá nhân/doanh nghiệp, ngành hàng, thông tin liên hệ, trạng thái xác minh.
6. Lease application: đơn đăng ký thuê, gian hàng mong muốn, thời hạn thuê, ngành hàng, ghi chú, trạng thái PENDING/NEED_MORE_INFO/APPROVED/REJECTED/DEPOSIT_PENDING/DEPOSIT_PAID.
7. Contract management: hợp đồng, ngày bắt đầu/kết thúc, tiền cọc, phí thuê tháng, điều khoản, trạng thái DRAFT/ACTIVE/EXPIRED/TERMINATED, xuất PDF.
8. Invoice/payment: hóa đơn thuê, tiền cọc, phí tháng, trạng thái UNPAID/PAID/OVERDUE/CANCELLED, thanh toán VNPay sandbox, ghi nhận giao dịch.
9. Document upload: upload CCCD, giấy phép, hợp đồng scan, ảnh gian hàng; trước mắt lưu local trong thư mục uploads.
10. Floor map: sơ đồ mặt bằng dạng grid đẹp theo khu A/B/C, màu theo trạng thái gian hàng.
11. Notification: thông báo trong hệ thống cho hồ sơ cần bổ sung, cọc đến hạn, hóa đơn quá hạn, hợp đồng sắp hết hạn.
12. Reports: báo cáo doanh thu, công nợ, tỷ lệ lấp đầy, danh sách hợp đồng, danh sách đơn thuê.

Yêu cầu UI/UX:
Giao diện phải thật đẹp, hiện đại, sang trọng, giống SaaS dashboard cao cấp.
Tone màu: charcoal, white, champagne gold, emerald accent.
Không làm giao diện sơ sài. Có sidebar, topbar, cards KPI, bảng dữ liệu đẹp, filter, search, status badge, empty state, loading state, toast notification.
Public landing page phải có hero đẹp, danh sách gian hàng, CTA rõ ràng.
Dashboard phải ưu tiên thông tin quan trọng, không nhồi quá nhiều dữ liệu.
Responsive tốt trên laptop và mobile.

AI chatbot:
Tạo chatbot tư vấn nhanh ở public site. Bản đầu có thể dùng rule-based FAQ, trả lời về quy trình thuê, giấy tờ, đặt cọc, thanh toán, thời hạn hợp đồng. Thiết kế code sao cho sau này có thể thay bằng AI API thật.

Yêu cầu bảo mật:
Dùng JWT, BCrypt, role-based authorization.
Tenant chỉ xem dữ liệu của chính mình.
Staff/Admin xem dữ liệu quản trị.
OTP quên mật khẩu gửi qua email, có thời gian hết hạn và giới hạn số lần thử.
Validate input đầy đủ.
Không hardcode secret trong code; dùng application.properties hoặc env config.

Dữ liệu mẫu:
Tạo seed data đẹp để demo:
Khu A Food Court, Khu B Kiosk Dịch vụ, Khu C Lưu niệm.
Khoảng 30 gian hàng với trạng thái khác nhau.
8 tenant mẫu, 10 hợp đồng, nhiều hóa đơn paid/unpaid/overdue.
Có dữ liệu dashboard đủ đẹp để trình bày.

Lộ trình làm:
Ngày 1: phân tích yêu cầu, setup project, database, layout, route skeleton và public catalog.
Ngày 2: auth hoàn chỉnh gồm login/register/JWT/role/forgot password OTP; bổ sung lọc và gợi ý gian hàng.
Ngày 3: quản trị gian hàng/floor map, tenant profile, upload giấy tờ và đơn thuê.
Ngày 4: staff duyệt đơn, đặt cọc mock/giữ chỗ, tạo và tải hợp đồng.
Ngày 5: hóa đơn tháng, công nợ, thanh toán mock, lịch sử giao dịch và báo cáo doanh thu/CSV.
Ngày 6: gia hạn hợp đồng, notification và task vận hành.
Ngày 7: dashboard Admin/Tenant, chuẩn hóa ERD, MySQL và cấu hình môi trường.
Ngày 8: xác minh tenant, polish UI, seed data, smoke test và kiểm tra luồng demo.
Ngày 9: cập nhật SRS, kế hoạch/README, dọn file sinh tự động và chuẩn bị bộ bàn giao.

Cách làm việc:
Đầu tiên hãy đề xuất cấu trúc thư mục, database schema, entity list, API list và UI routes.
Sau đó triển khai từng phần theo thứ tự, không nhảy cóc.
Mỗi bước phải có code cụ thể, tên file rõ ràng, hướng dẫn chạy rõ ràng.
Nếu tạo backend, hãy đảm bảo compile được.
Nếu tạo frontend, hãy đảm bảo npm install/npm run dev chạy được.
Khi có lỗi, hãy phân tích và sửa triệt để.
Không viết code giả. Không bỏ qua chức năng quan trọng.
Ưu tiên bản chạy được, sau đó nâng cấp UI và tính năng.
Khi xuất file code, hãy viết rõ tên folder và tên file để tôi có thể biết được để ở đâu.
Chia cấu trúc thư mục chính xác rõ ràng, gọn gàng


Quy trình triển khai bắt buộc:
Dự án phải được làm song song backend và frontend theo từng ngày. Không được làm backend toàn bộ rồi mới làm frontend, cũng không được làm giao diện mock không có API.

Mỗi ngày phải hoàn thành một lát cắt chức năng chạy được từ database -> backend API -> frontend UI -> demo flow.

Với mỗi ngày, hãy chia công việc thành:
1. Mục tiêu trong ngày.
2. Database/entity cần tạo hoặc chỉnh.
3. API backend cần có.
4. Màn hình frontend cần có.
5. Luồng test cuối ngày.
6. Tiêu chí hoàn thành.

Giao diện phải phản ánh đúng chức năng. Không làm UI trang trí rỗng. Mỗi bảng, form, button, badge, dashboard card đều phải có dữ liệu thật hoặc dữ liệu seed hợp lý từ backend.

Cuối mỗi ngày phải có checklist kiểm thử và trạng thái hoàn thành.

Quy tắc ưu tiên:
Không cố làm toàn bộ tính năng cùng lúc. Luôn làm theo vertical slice: một chức năng phải đi từ database -> backend -> frontend -> test demo. Nếu một tính năng quá lớn, hãy chia thành bản MVP trước, sau đó nâng cấp.

Definition of Done cho mỗi ngày:
Một ngày chỉ được xem là hoàn thành khi:
- Backend compile không lỗi.
- Frontend chạy không lỗi.
- API đã được test bằng Postman/Swagger hoặc frontend.
- UI đã nối dữ liệu thật từ backend hoặc seed data.
- Có ít nhất một luồng demo rõ ràng.
- Có ghi chú các lỗi còn lại và việc cần làm ngày tiếp theo.

Tài khoản demo bắt buộc:
Hãy tạo sẵn tài khoản seed:
- admin@gmail.com / 123456
- staff@gmail.com / 123456
- user@gmail.com / 123456
  Mật khẩu trong database phải được mã hóa bằng BCrypt.

Quy tắc thanh toán:
VNPay sandbox là ưu tiên chính. Nếu chưa có đầy đủ key hoặc callback khó test local, hãy tạo mock payment mode để demo flow thanh toán vẫn chạy được. Tuyệt đối không để luồng thanh toán làm chặn toàn bộ dự án.

Quy tắc export PDF/upload:
PDF export và upload file phải làm theo hướng demo ổn định trước. File upload có thể lưu local trong thư mục backend/uploads. PDF hợp đồng/hóa đơn có thể dùng template đơn giản nhưng phải tải được.

Quy tắc demo cuối cùng:
Cuối dự án phải có demo script gồm các bước:
1. Visitor xem landing page và gian hàng trống.
2. User đăng ký, xác thực/đăng nhập.
3. User gửi đơn thuê và upload giấy tờ.
4. Staff duyệt hồ sơ.
5. User thanh toán cọc.
6. Staff tạo hợp đồng.
7. Tenant xem/tải hợp đồng và hóa đơn.
8. Admin xem dashboard, báo cáo, floor map.

