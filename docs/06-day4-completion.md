# Day 4 Completion Checklist

## Muc tieu

Hoan thanh vertical slice quan tri gian hang: Admin/Staff dang nhap -> goi API quan tri -> xem bang gian hang -> cap nhat trang thai -> dashboard/floor map cap nhat theo du lieu that.

## Da hoan thanh

- Them API admin cho module gian hang:
  - `GET /api/admin/stalls`
  - `PATCH /api/admin/stalls/{id}/status`
- API admin co ho tro filter:
  - `areaId`
  - `status`
  - `type`
  - `search`
- Them DTO backend:
  - `StallStatusUpdateRequest`
- Mo rong `StallService`:
  - Tim danh sach gian cho admin.
  - Cap nhat trang thai gian hang.
  - Dung lai logic sort theo khu, hang, cot.
- Sua sach cac chuoi tieng Viet trong backend recommendation.
- Them smoke test:
  - Admin login.
  - Goi danh sach `/api/admin/stalls`.
  - Doi trang thai A-01.
  - Xac nhan API tra trang thai moi.

## Frontend da hoan thanh

- Nang cap `/admin` thanh 3 khu vuc:
  - Dashboard tong quan.
  - So do mat bang.
  - Quan ly gian hang.
- Them bo loc admin:
  - Tim kiem.
  - Loc theo khu.
  - Loc theo trang thai.
  - Loc theo loai gian.
- Them bang quan ly gian hang:
  - Ma gian.
  - Ten gian.
  - Khu.
  - Loai.
  - Dien tich.
  - Gia thue.
  - Trang thai.
- Admin/Staff co the doi trang thai ngay trong bang.
- So do mat bang co the bam vao tung gian.
- Panel dieu phoi cho phep doi nhanh:
  - San sang
  - Dang giu cho
  - Dang thue
  - Bao tri
- Sau khi doi trang thai, KPI dashboard duoc cap nhat lai tu backend.

## Ket qua kiem thu

Backend:

```text
.\mvnw.cmd test
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

Demo API that:

```text
POST /api/auth/login admin@gmail.com / 123456 -> co JWT
GET /api/admin/stalls?search=A-01 -> tim duoc A-01
PATCH /api/admin/stalls/{id}/status -> cap nhat duoc trang thai
GET /api/admin/dashboard/summary -> KPI thay doi theo trang thai moi
```

Frontend:

```text
GET http://127.0.0.1:5173/admin -> 200
```

## Dang chay local

- Backend: `http://localhost:8080`
- Frontend: `http://127.0.0.1:5173`

## Demo flow

1. Mo `http://127.0.0.1:5173/login`.
2. Dang nhap:
   - Email: `admin@gmail.com`
   - Password: `123456`
3. Vao `http://127.0.0.1:5173/admin`.
4. Chon tab `Gian hang`.
5. Doi trang thai mot gian bat ky trong bang.
6. Chon tab `So do mat bang`.
7. Bam vao mot o gian hang va doi trang thai trong panel ben phai.
8. Quay lai `Dashboard`, KPI trang thai da cap nhat.

## Luu y

- Day 4 moi cap nhat trang thai gian hang. Chua tao form them/sua/xoa gian hang day du.
- H2 demo la in-memory nen du lieu se reset moi khi backend restart.
- API admin yeu cau JWT va vai tro `ADMIN` hoac `STAFF`.

## Viec tiep theo cho Day 5

- Tenant profile.
- Ho so khach thue.
- Upload giay to demo vao backend/uploads.
