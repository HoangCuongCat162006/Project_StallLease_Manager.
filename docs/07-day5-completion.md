# Day 5 Completion Checklist

## Muc tieu

Hoan thanh vertical slice ho so khach thue: User dang nhap -> xem/cap nhat ho so -> upload giay to -> danh sach tai lieu hien thi tu backend.

## Da hoan thanh

- Them module `tenant`.
- Them entity:
  - `TenantProfile`
  - `TenantDocument`
- Them enum:
  - `TenantType`: `INDIVIDUAL`, `BUSINESS`
  - `TenantVerificationStatus`: `DRAFT`, `PENDING_REVIEW`, `VERIFIED`, `NEED_MORE_INFO`, `REJECTED`
  - `TenantDocumentType`: `ID_CARD`, `BUSINESS_LICENSE`, `INDUSTRY_LICENSE`, `OTHER`
- Them repository:
  - `TenantProfileRepository`
  - `TenantDocumentRepository`
- Them API tenant:
  - `GET /api/tenant/profile`
  - `PUT /api/tenant/profile`
  - `GET /api/tenant/documents`
  - `POST /api/tenant/documents`
  - `GET /api/tenant/documents/{id}/download`
- API tenant yeu cau JWT va chi thao tac tren ho so cua user dang dang nhap.
- File upload luu local vao:

```text
backend/uploads/tenant-documents/{tenantProfileId}/
```

- Cau hinh upload:
  - `app.upload.dir`
  - `spring.servlet.multipart.max-file-size=10MB`
  - `spring.servlet.multipart.max-request-size=12MB`
- Seed ho so mau cho `user@gmail.com`.
- Sua sach seed data tieng Viet trong backend.

## Frontend da hoan thanh

- Them route:

```text
/tenant/profile
```

- Header co nut `Ho so thue` khi da dang nhap.
- User demo dang nhap se duoc dua ve trang ho so thue.
- Trang ho so thue co:
  - Form loai khach thue ca nhan/doanh nghiep.
  - Ten hien thi.
  - So dien thoai.
  - Dia chi.
  - Ten doanh nghiep.
  - Ma so thue.
  - Nganh hang.
  - Ghi chu ho so.
  - Trang thai xet duyet.
  - Upload giay to.
  - Checklist loai giay to da co.
  - Danh sach tai lieu da upload.

## Ket qua kiem thu

Backend:

```text
.\mvnw.cmd test
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

API demo that:

```text
POST /api/auth/login user@gmail.com / 123456 -> co JWT
GET /api/tenant/profile -> doc duoc ho so user
PUT /api/tenant/profile -> cap nhat duoc ho so, status = PENDING_REVIEW
POST /api/tenant/documents -> upload duoc file
GET /api/tenant/documents -> tra ve danh sach tai lieu
GET http://127.0.0.1:5173/tenant/profile -> 200
```

## Dang chay local

- Backend: `http://localhost:8080`
- Frontend: `http://127.0.0.1:5173`

## Demo flow

1. Mo `http://127.0.0.1:5173/login`.
2. Dang nhap:
   - Email: `user@gmail.com`
   - Password: `123456`
3. He thong vao `/tenant/profile`.
4. Sua thong tin ho so.
5. Bam `Luu ho so`.
6. Chon loai giay to `CCCD/Ho chieu`.
7. Chon file bat ky.
8. Bam `Upload giay to`.
9. Kiem tra tai lieu moi xuat hien trong danh sach.

## Luu y

- Upload dang luu local de demo on dinh.
- H2 demo la in-memory, du lieu database reset khi backend restart; file upload tren o dia van con.
- Download file da co API backend, UI hien tai moi hien danh sach file. Neu can, Day sau co the them nut tai file.

## Viec tiep theo cho Day 6

- Form dang ky thue gian.
- Tenant chon gian hang mong muon va gui don.
- Staff xem, duyet, tu choi hoac yeu cau bo sung ho so.
