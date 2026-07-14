# Day 14 Completion Checklist

## Muc tieu

Nang cap tab `Viec can lam` de admin/staff loc viec nhanh hon va xuat danh sach viec ra file CSV. Phan nay giup du an co tinh van hanh thuc te hon: nhan vien co the xem dung nhom viec can xu ly trong ngay va gui/luu bao cao cong viec.

## Backend da lam

### Loc viec can lam

Da nang cap API:

```http
GET /api/admin/tasks
```

API ho tro them query optional:

```http
GET /api/admin/tasks?type=RENT_DUE_SOON&priority=HIGH
```

Tham so ho tro:

- `type`: loai viec, vi du `LEASE_APPLICATION_REVIEW`, `DEPOSIT_FOLLOW_UP`, `CONTRACT_EXPIRING`, `CONTRACT_EXPIRED`, `RENT_DUE_SOON`, `RENT_OVERDUE`.
- `priority`: muc uu tien, gom `LOW`, `MEDIUM`, `HIGH`, `URGENT`.

### Xuat CSV viec can lam

Da them API:

```http
GET /api/admin/tasks/export.csv
```

API cung ho tro filter:

```http
GET /api/admin/tasks/export.csv?type=RENT_DUE_SOON&priority=HIGH
```

File CSV co cac cot:

- Ma viec
- Loai
- Uu tien
- Tieu de
- Khach thue
- Ma lien quan
- So tien
- Han xu ly
- Noi dung

CSV duoc tao bang UTF-8 BOM de Excel doc tieng Viet on dinh hon.

## Frontend da lam

### Thanh loc task

Trong tab `Viec can lam`, da them 2 bo loc:

- Loc theo loai viec.
- Loc theo muc uu tien.

Khi admin/staff doi bo loc, frontend goi lai API `/api/admin/tasks` voi query tuong ung.

### Nut xuat CSV

Trong tab `Viec can lam`, da them nut:

```text
Xuat CSV
```

Nut nay tai file theo bo loc dang chon, vi du:

```text
viec-can-lam-RENT_DUE_SOON-HIGH.csv
```

Neu khong chon filter, file mac dinh la:

```text
viec-can-lam-tat-ca.csv
```

## Database

Day 14 khong can them bang moi.

Ly do: `Viec can lam` van duoc sinh dong tu du lieu da co:

- `lease_applications`
- `lease_contracts`
- `payment_transactions`

Nen file SQL hien tai khong can sua schema cho ngay nay.

## Kiem thu

Da chay:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Goi API `/api/admin/tasks?type=RENT_DUE_SOON&priority=HIGH`.
2. Dam bao cac task tra ve dung loai `RENT_DUE_SOON`.
3. Dam bao cac task tra ve dung muc uu tien `HIGH`.
4. Goi API `/api/admin/tasks/export.csv?type=RENT_DUE_SOON`.
5. Dam bao file CSV co header va noi dung task phu hop.

## Demo flow Day 14

1. Chay backend va frontend.
2. Dang nhap bang tai khoan admin/staff.
3. Mo `/admin`.
4. Chon tab `Viec can lam`.
5. Chon loai viec hoac muc uu tien can xem.
6. Bam `Xuat CSV`.
7. Mo file CSV vua tai ve de xem danh sach viec.

## Viec tiep theo cho Day 15

- Them trang dashboard rieng cho tenant xem hop dong, hoa don va ho so.
- Hoac them phan ghi chu xu ly task neu muon tap trung nang cap van hanh noi bo.
