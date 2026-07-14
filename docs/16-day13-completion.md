# Day 13 Completion Checklist

## Muc tieu

Bien cac du lieu van hanh thanh bang viec can lam cho admin/staff. Thay vi phai vao tung tab rieng le, nhan vien co the mo mot man hinh uu tien de biet viec nao can xu ly truoc.

## Backend da lam

### Module admin task

Da them module `task` gom:

- `AdminTaskType`
- `AdminTaskPriority`
- `AdminTaskResponse`
- `AdminTaskService`
- `AdminTaskController`

### API viec can lam

Da them API:

```http
GET /api/admin/tasks
```

Endpoint nay duoc bao ve boi rule `/api/admin/**`, chi `ADMIN` va `STAFF` goi duoc.

### Nguon sinh task

He thong tu tong hop viec can lam tu du lieu that:

- Don thue moi dang `PENDING`.
- Don da duyet nhung khach chua dat coc.
- Hop dong sap het han trong 30 ngay.
- Hop dong da het han.
- Hoa don tien thue sap den han trong 7 ngay.
- Hoa don tien thue qua han.

Task co:

- Loai viec.
- Muc uu tien `LOW`, `MEDIUM`, `HIGH`, `URGENT`.
- Tieu de/noi dung.
- Ma lien quan.
- Khach thue lien quan.
- So tien neu co.
- Han xu ly.
- Link thao tac.

## Frontend da lam

### Admin dashboard

Da them tab moi:

```text
Viec can lam
```

Trong tab nay admin/staff co the:

- Xem tong so viec.
- Xem viec khan cap.
- Xem viec uu tien cao.
- Xem viec lien quan hop dong.
- Xem danh sach task theo muc uu tien.
- Bam `Mo xu ly` de quay ve khu admin thao tac.

### Dashboard KPI

Da them KPI:

```text
Viec gap
```

KPI nay dem cac task `URGENT` va `HIGH`.

## Database

Day 13 khong can them bang moi. Cac task duoc sinh dong tu:

- `lease_applications`
- `lease_contracts`
- `payment_transactions`

## Kiem thu

Da chay:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Tenant tao don thue moi.
2. Staff goi API `/api/admin/tasks`.
3. He thong tra task `LEASE_APPLICATION_REVIEW`.
4. Tao hop dong va hoa don tien thue.
5. Staff goi lai API `/api/admin/tasks`.
6. He thong tra task `RENT_DUE_SOON`.

## Demo flow Day 13

1. Chay backend va frontend.
2. Dang nhap admin/staff.
3. Mo `/admin`.
4. Chon tab `Viec can lam`.
5. Xem danh sach viec uu tien theo don thue, hop dong va cong no.
6. Bam `Mo xu ly` de quay ve man hinh admin lien quan.

## Viec tiep theo cho Day 14

- Them loc task theo loai va muc uu tien.
- Cho staff gan nguoi phu trach task.
- Them ghi chu xu ly task.
- Them xuat CSV danh sach viec can lam.
