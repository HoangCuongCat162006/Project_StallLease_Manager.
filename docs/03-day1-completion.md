# Day 1 Completion Checklist

## Muc tieu

Hoan thanh vertical slice dau tien: database seed -> backend API -> frontend UI -> demo flow.

## Da hoan thanh

- Tach repo thanh `backend/`, `frontend/`, `docs/`.
- Backend Spring Boot compile duoc voi Java 17.
- Cau hinh MySQL mac dinh trong `backend/src/main/resources/application.properties`.
- Them `demo` profile H2 trong `backend/src/main/resources/application-demo.properties` de chay demo ngay.
- Tao Area entity/repository/service/API.
- Tao Stall entity/repository/service/API.
- Seed 3 khu va 30 gian hang.
- Tao API public:
  - `GET /api/public/areas`
  - `GET /api/public/stalls`
  - `GET /api/public/stalls/{id}`
- Tao API dashboard:
  - `GET /api/admin/dashboard/summary`
- Tao frontend React/Vite:
  - `/`
  - `/stalls`
  - `/stalls/:id`
  - `/admin`
- UI co landing page, stall catalog, detail page, dashboard KPI, chart va floor map skeleton.
- Frontend lay du lieu that tu backend API.

## Ket qua kiem thu

Backend:

```text
.\mvnw.cmd test
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

API demo profile:

```text
GET /api/public/stalls -> 30 stalls
GET /api/admin/dashboard/summary -> total=30, available=12, occupied=9
```

Frontend dev server:

```text
http://127.0.0.1:5173/ -> 200
http://127.0.0.1:5173/admin -> 200
```

## Dang chay local

- Backend demo: `http://localhost:8080`
- Frontend: `http://127.0.0.1:5173`

## Luu y

- MySQL local co mo port 3306, nhung user `root` khong dang nhap duoc voi mat khau rong. Khi chay backend MySQL that, can set `DB_PASSWORD`.
- Day 1 tam permit all API de tap trung flow data/UI. Day 2 se them JWT va role.
- Spring Security hien warning generated password vi Day 2 chua tao auth/user details. Warning nay khong chan Day 1.

## Viec tiep theo cho Day 2

- User entity va Role enum.
- BCrypt password seed cho:
  - `admin@gmail.com / 123456`
  - `staff@gmail.com / 123456`
  - `user@gmail.com / 123456`
- Login/register API.
- JWT service/filter.
- Role-based authorization.
- Frontend login/register/protected layout.
