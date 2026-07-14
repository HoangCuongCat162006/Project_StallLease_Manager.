# Day 2 Completion Checklist

## Muc tieu

Hoan thanh vertical slice Auth: database/entity -> backend API -> JWT security -> frontend UI -> demo flow.

## Da hoan thanh

- Tao `AppUser` entity luu tai khoan he thong.
- Tao `UserRole` voi 3 vai tro:
  - `ADMIN`
  - `STAFF`
  - `USER`
- Tao `PasswordResetOtp` entity cho quen mat khau bang OTP.
- Tao repository:
  - `UserRepository`
  - `PasswordResetOtpRepository`
- Them BCrypt `PasswordEncoder`.
- Them JWT service va JWT authentication filter.
- Chuyen security tu permit-all sang phan quyen:
  - Public: `/api/public/**`
  - Auth: `/api/auth/login`, `/api/auth/register`, `/api/auth/forgot-password`, `/api/auth/reset-password`
  - Protected: `/api/auth/me`
  - Admin/Staff: `/api/admin/**`
- Seed 3 tai khoan demo, mat khau duoc ma hoa BCrypt:
  - `admin@gmail.com / 123456`
  - `staff@gmail.com / 123456`
  - `user@gmail.com / 123456`
- Tao API auth:
  - `POST /api/auth/login`
  - `POST /api/auth/register`
  - `GET /api/auth/me`
  - `POST /api/auth/forgot-password`
  - `POST /api/auth/reset-password`
- Quen mat khau co OTP het han sau 10 phut.
- Neu chua cau hinh SMTP, API tra `demoOtp` de test local.
- Frontend co:
  - `/login`
  - `/register`
  - `/forgot-password`
  - protected route cho `/admin`
  - auth context luu token/user trong localStorage
  - axios tu gan `Authorization: Bearer <token>`
  - nut dang xuat o header va dashboard
- Demo profile da doi sang H2 in-memory de tranh loi khoa file database local.

## Ket qua kiem thu

Backend:

```text
.\mvnw.cmd test
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

API demo da test:

```text
POST /api/auth/login admin@gmail.com / 123456 -> co JWT
GET /api/admin/dashboard/summary co Bearer token -> totalStalls = 30
GET /api/admin/dashboard/summary khong token -> 401
```

## Cach chay demo ngay

Backend khong can MySQL:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
$env:SPRING_PROFILES_ACTIVE="demo"
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\frontend"
npm run dev
```

Mo trinh duyet:

```text
http://127.0.0.1:5173
```

## Demo flow

1. Mo `/login`.
2. Bam tai khoan demo Admin hoac nhap:
   - Email: `admin@gmail.com`
   - Password: `123456`
3. Sau khi dang nhap, vao `/admin`.
4. Dashboard goi API quan tri bang JWT.
5. Bam dang xuat.
6. Thu vao `/admin` khi chua dang nhap se bi dua ve `/login`.
7. Mo `/forgot-password`, nhap `user@gmail.com`, lay OTP demo va dat lai mat khau.

## Luu y

- H2 demo dang dung in-memory, nen du lieu se reset moi lan backend restart. Day la chu y de demo on dinh, khong bi khoa file `.mv.db`.
- MySQL that van nam trong `application.properties`. Khi muon dung MySQL, chay khong set profile `demo`.
- Can cau hinh SMTP sau neu muon OTP gui email that; hien tai local se tra OTP demo.
- Frontend build co warning chunk lon do Recharts, khong lam hong demo.

## Viec tiep theo cho Day 3

- Mo rong Area/Stall management hoac public stall listing nang cao theo lo trinh.
- Co the bat dau them form dang ky thue gian hang cho visitor/user.
- Co the them Smart Stall Matching neu muon tao diem rieng cho project.
