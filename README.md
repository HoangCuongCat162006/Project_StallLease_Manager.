# StallLease Manager

Demo full-stack cho he thong quan ly thue gian hang.

## Cau truc

```text
backend/   Spring Boot 3, Java 17, JPA
frontend/  React, Vite, TypeScript
docs/      Blueprint va huong dan theo ngay
```

## Database design

Thiet ke database MySQL nam tai:

```text
docs/12-database-design.md
backend/database/stalllease_manager_mysql_day16.sql
```

## Day 1

Day 1 da co:

- Area/Stall entity
- Seed 3 khu va 30 gian hang
- API public catalog
- API dashboard summary
- Landing page
- Stall listing va detail
- Admin dashboard skeleton va floor map

Doc chay chi tiet:

```text
docs/02-day1-run-guide.md
```

## Day 2

Day 2 da co:

- AppUser/Role entity
- BCrypt password
- JWT login/register
- Role-based authorization
- Forgot password OTP
- Demo accounts:
  - `admin@gmail.com / 123456`
  - `staff@gmail.com / 123456`
  - `user@gmail.com / 123456`
- Frontend login/register/forgot password
- Protected route cho `/admin`

Doc hoan thanh:

```text
docs/04-day2-completion.md
```

## Day 3

Day 3 da co:

- Public catalog nang cao
- Loc gian hang theo khu/trang thai/loai gian/tu khoa
- API goi y gian hang phu hop
- Diem phu hop 0-100 kem ly do va canh bao
- UI goi y gian hang tren `/stalls`
- Trang chi tiet gian hang duoc bo sung thong tin van hanh

Doc hoan thanh:

```text
docs/05-day3-completion.md
```

## Day 4

Day 4 da co:

- API admin quan ly gian hang
- Bang quan ly gian hang trong `/admin`
- So do mat bang co the bam chon tung gian
- Cap nhat trang thai gian hang tu bang hoac floor map
- KPI dashboard cap nhat theo trang thai moi

Doc hoan thanh:

```text
docs/06-day4-completion.md
```

## Day 5

Day 5 da co:

- Ho so khach thue
- Cap nhat thong tin ca nhan/doanh nghiep
- Upload giay to vao backend/uploads
- Danh sach tai lieu da upload
- Trang `/tenant/profile`

Doc hoan thanh:

```text
docs/07-day5-completion.md
```

## Day 6

Day 6 da co:

- Form dang ky thue gian cho khach thue
- API tao va xem don thue cua chinh minh
- API admin/staff xem, loc va duyet don thue
- Trang `/tenant/applications/new`
- Nut `Dang ky thue gian nay` trong trang chi tiet gian
- Tab `Don thue` trong `/admin`
- Khi staff duyet don, gian hang tu chuyen sang `RESERVED`

Doc hoan thanh:

```text
docs/08-day6-completion.md
```

## Day 7

Day 7 da co:

- Module payment va bang giao dich dat coc
- Staff duyet don se tao yeu cau dat coc giu cho
- Don duyet chuyen sang `DEPOSIT_PENDING`
- Tenant thanh toan coc demo bang endpoint mock
- Don da coc chuyen sang `DEPOSIT_PAID`
- Trang tenant hien timeline ho so thue, han coc, trang thai coc va ma giao dich
- Dashboard admin hien KPI cho dat coc va chi tiet coc trong panel duyet don

Doc hoan thanh:

```text
docs/09-day7-completion.md
```

## Day 8

Day 8 da co:

- Module hop dong thue
- Staff/admin tao hop dong tu don da dat coc
- Hop dong co ma `HD-yyyyMMdd-xxxxx` va trang thai `ACTIVE`
- Gian hang chuyen sang `OCCUPIED` sau khi tao hop dong
- Admin dashboard co tab `Hop dong` va bo loc trang thai
- Tenant co trang `/tenant/contracts`
- Tenant xem va tai hop dong demo ve may

Doc hoan thanh:

```text
docs/10-day8-completion.md
```

## Day 9

Day 9 da co:

- Module hoa don tien thue theo thang
- Admin/staff tao hoa don tu hop dong dang hieu luc
- Admin/staff sinh hoa don thang hien tai cho toan bo hop dong active
- Tab `Cong no` trong `/admin`
- Loc hoa don theo trang thai va ky `yyyy-MM`
- Tenant co trang `/tenant/payments`
- Tenant xem va thanh toan demo hoa don tien thue
- Dashboard co KPI cong no thue, qua han va da thu

Doc hoan thanh:

```text
docs/11-day9-completion.md
```

## Day 10

Day 10 da co:

- Bao cao doanh thu theo thang cho admin/staff
- API `GET /api/admin/reports/revenue`
- KPI tong hoa don, da thu, con phai thu, ty le thu
- Bieu do va bang chi tiet doanh thu theo ky
- Xuat CSV cong no tien thue tu tab `Cong no`
- Hoan thien them Day 5: tenant co nut tai lai giay to da upload

Doc hoan thanh:

```text
docs/13-day10-completion.md
```

## Day 11

Day 11 da co:

- Canh bao hop dong sap het han trong 30 ngay
- API `GET /api/admin/contracts?expiringWithinDays=30`
- API gia han hop dong `PATCH /api/admin/contracts/{contractId}/renew`
- KPI dashboard cho hop dong sap het han va da het han
- Bo loc thoi han hop dong trong tab `Hop dong`
- Nut `Gia han` va hop thoai nhap ngay ket thuc moi, gia thue moi, ghi chu phu luc
- Smoke test backend kiem tra luong gia han hop dong

Doc hoan thanh:

```text
docs/14-day11-completion.md
```

## Day 12

Day 12 da co:

- Module thong bao va bang `notifications`
- API `GET /api/notifications`
- API dem thong bao chua doc `GET /api/notifications/unread-count`
- API danh dau da doc tung thong bao hoac tat ca thong bao
- Admin/staff co popup thong bao khi bam icon chuong trong `/admin`
- Tenant co trang `/tenant/notifications`
- He thong tu sinh nhac han hop dong sap het han/da het han cho admin
- He thong tu sinh nhac han hoa don sap den han/qua han cho tenant
- Cap nhat file SQL MySQL va tai lieu database

Doc hoan thanh:

```text
docs/15-day12-completion.md
```

## Day 13

Day 13 da co:

- Module `task` tong hop viec can lam cho admin/staff
- API `GET /api/admin/tasks`
- Task tu don thue cho duyet, dat coc chua thanh toan, hop dong sap het han/da het han, hoa don sap den han/qua han
- Muc uu tien `LOW`, `MEDIUM`, `HIGH`, `URGENT`
- Tab `Viec can lam` trong `/admin`
- KPI `Viec gap` tren dashboard admin
- Smoke test backend kiem tra task don thue va task hoa don sap den han

Doc hoan thanh:

```text
docs/16-day13-completion.md
```

## Day 14

Day 14 da co:

- Loc `Viec can lam` theo loai viec
- Loc `Viec can lam` theo muc uu tien
- API `GET /api/admin/tasks?type=...&priority=...`
- API xuat CSV `GET /api/admin/tasks/export.csv`
- Nut `Xuat CSV` trong tab `Viec can lam`
- Smoke test backend kiem tra filter task va export CSV

Doc hoan thanh:

```text
docs/17-day14-completion.md
```

## Day 15

Day 15 da co:

- API tong quan tenant `GET /api/tenant/dashboard/summary`
- Trang tong quan khach thue `/tenant`
- KPI ho so, hop dong, cong no, thong bao
- Panel `Viec can lam` rieng cho tenant
- Snapshot hop dong hien tai va hoa don gan nhat
- Menu `Tong quan` tren thanh dieu huong
- Sau khi tenant dang nhap se vao `/tenant`
- Smoke test backend kiem tra dashboard tenant

Doc hoan thanh:

```text
docs/18-day15-completion.md
```

## Day 16

Day 16 da co:

- Ra soat lai database theo cac module da lam den Day 15
- Tao file SQL MySQL moi `stalllease_manager_mysql_day16.sql`
- Tao script import `import-day16.ps1`
- Viet lai tai lieu thiet ke database co ERD, bang, quan he, trang thai nghiep vu
- Chinh cau hinh MySQL de co the doi username/password bang bien moi truong

Doc hoan thanh:

```text
docs/19-day16-completion.md
```

## Day 17

Day 17 da co:

- API admin/staff quan ly ho so khach thue
- Loc ho so theo trang thai xac minh va tu khoa
- API xem danh sach giay to cua tung khach thue
- API tai giay to khach thue cho staff/admin kiem tra
- API cap nhat trang thai xac minh ho so
- Tab `Khach thue` trong `/admin`
- Panel chi tiet ho so, giay to va nut `Xac minh`, `Bo sung`, `Tu choi`
- Smoke test backend cho luong staff xac minh ho so khach thue

Doc hoan thanh:

```text
docs/20-day17-completion.md
```

## Chay nhanh backend demo

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
$env:SPRING_PROFILES_ACTIVE="demo"
.\mvnw.cmd spring-boot:run
```

## Chay frontend

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\frontend"
npm run dev
```

## Chay full-stack mot lenh

Tu thu muc root cua du an:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager"
.\dev.cmd
```

Lenh tren chay backend bang profile `demo` va frontend Vite cung luc. De dung ca hai, bam `Ctrl+C`.

Neu muon chay backend voi MySQL thay vi H2 demo:

```powershell
.\dev.cmd -Profile mysql
```

Neu can import database MySQL truoc khi chay:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend\database"
.\import-day16.ps1
```

## Chay bang nut tam giac trong IntelliJ

Mo file `package.json` o root du an, khong phai file trong `frontend/`, roi bam nut tam giac canh script:

```text
dev
```

Script `dev` se chay ca backend va frontend. Neu bam tam giac trong `StallLeaseManagerApplication.java` thi chi chay backend. Neu bam tam giac trong `frontend/package.json` canh `dev` thi chi chay frontend.
