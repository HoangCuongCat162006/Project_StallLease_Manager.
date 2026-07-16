# Day 1 Run Guide

Day 1 da co vertical slice dau tien:

- Backend Spring Boot trong `backend/`
- Frontend React/Vite trong `frontend/`
- Entity/API cho Area va Stall
- Seed 3 khu va 30 gian hang
- Public catalog va admin dashboard skeleton dung API that

## 1. Chay backend cach nhanh nhat

Neu chua biet mat khau MySQL, chay backend bang demo profile:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Demo profile dùng H2 in-memory, tự tạo lại bảng và seed 30 gian hàng mỗi lần khởi động; không cần giữ file database trong repository.

Backend se chay o:

```text
http://localhost:8080
```

## 2. Chay backend voi MySQL

Backend dung MySQL mac dinh khi khong bat profile `demo`. Cau hinh nam o:

```text
backend/src/main/resources/application.properties
```

Mac dinh:

```properties
DB_URL=jdbc:mysql://localhost:3306/stalllease_manager?createDatabaseIfNotExist=true...
DB_USERNAME=root
DB_PASSWORD=
```

Neu muon tao database bang file SQL truoc, dung file:

```text
backend/database/stalllease_manager_day1.sql
```

Chay bang PowerShell:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend\database"
.\import-day1.ps1
```

Hoac chay bang `cmd`:

```cmd
mysql -u root -p < "C:\Java\Project_StallLease_Manager\StallLease Manager\backend\database\stalllease_manager_day1.sql"
```

Luu y: lenh dung dau `<` phai chay trong `cmd`, khong chay truc tiep trong PowerShell.

Neu PowerShell bao khong tim thay `mysql`, hay dung duong dan day du, vi du:

```powershell
.\import-day1.ps1 -MysqlPath "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
```

Neu MySQL cua ban co mat khau root, chay PowerShell nhu sau:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="mat_khau_mysql_cua_ban"
.\mvnw.cmd spring-boot:run
```

Neu dung user MySQL khac:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
$env:DB_USERNAME="ten_user_mysql"
$env:DB_PASSWORD="mat_khau_mysql"
.\mvnw.cmd spring-boot:run
```

API can test:

```text
http://localhost:8080/api/public/areas
http://localhost:8080/api/public/stalls
http://localhost:8080/api/admin/dashboard/summary
```

## 3. Chay frontend

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\frontend"
npm run dev
```

Frontend chay o:

```text
http://localhost:5173
```

Routes Day 1:

```text
/
/stalls
/stalls/:id
/admin
```

## 4. Lenh kiem tra

Backend:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\backend"
.\mvnw.cmd test
```

Frontend:

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\frontend"
npm run build
```

## 5. Trang thai hien tai

- Backend compile va test pass.
- API smoke test pass voi H2 test profile: `/api/public/stalls` tra seed A/B/C, dashboard co `totalStalls = 30`.
- Frontend build pass.
- MySQL local dang mo port 3306, nhung user `root` khong cho dang nhap bang mat khau rong. Khi chay backend MySQL, can set dung `DB_PASSWORD`.
- Neu can demo ngay, dung backend profile `demo`.

## 6. Demo flow Day 1

1. Chay backend bang MySQL credential hoac profile `demo`.
2. Mo `/api/public/stalls` de kiem tra seed data.
3. Chay frontend.
4. Mo `http://localhost:5173/stalls` de xem catalog lay data tu backend.
5. Mo `http://localhost:5173/admin` de xem KPI va floor map skeleton.

## 7. Viec ngay tiep theo

Day 2 se lam auth:

- User entity va demo account BCrypt
- Register/login
- JWT
- Role ADMIN/STAFF/TENANT
- Protected route frontend
- Forgot password OTP skeleton
