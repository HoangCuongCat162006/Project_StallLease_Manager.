# Day 11 Completion Checklist

## Muc tieu

Hoan thien lop quan ly vong doi hop dong: admin/staff theo doi hop dong sap het han, loc nhanh hop dong can xu ly va gia han hop dong truc tiep tren giao dien.

## Backend da lam

### Canh bao hop dong sap het han

Da bo sung du lieu tra ve trong `LeaseContractResponse`:

- `daysUntilEnd`: so ngay con lai den ngay ket thuc hop dong.
- `expiringSoon`: `true` khi hop dong dang `ACTIVE` va con tu 0 den 30 ngay.

Da mo rong API:

```http
GET /api/admin/contracts?expiringWithinDays=30
GET /api/admin/contracts?expiringWithinDays=365
GET /api/admin/contracts?status=EXPIRED
```

Khi admin/staff xem danh sach hop dong, he thong tu cap nhat hop dong `ACTIVE` da qua ngay ket thuc sang `EXPIRED`.

### Gia han hop dong

Da them API:

```http
PATCH /api/admin/contracts/{contractId}/renew
```

Body:

```json
{
  "newEndDate": "2027-01-31",
  "monthlyRent": 15000000,
  "terms": "Gia han them 1 thang theo phu luc hop dong."
}
```

Quy tac xu ly:

- Khong gia han hop dong da `TERMINATED`.
- Ngay ket thuc moi phai sau ngay ket thuc hien tai.
- Neu khong nhap gia thue moi, he thong giu gia thue cu.
- Hop dong het han khi gia han se quay lai `ACTIVE`.
- Gian hang gan voi hop dong duoc chuyen ve `OCCUPIED`.
- Ghi chu gia han duoc noi vao dieu khoan hop dong nhu phu luc.

### Dashboard

Da them KPI:

- `expiringSoonContracts`: so hop dong active sap het han trong 30 ngay.
- `expiredContracts`: so hop dong da het han.

## Frontend da lam

### Tab Hop dong trong admin

Da nang cap tab `Hop dong`:

- Co bo loc theo trang thai hop dong.
- Co bo loc theo thoi han:
  - Tat ca thoi han.
  - Sap het han 30 ngay.
  - Da het han.
- Moi hop dong hien so ngay con lai.
- Hop dong sap het han co canh bao truc quan.
- Co nut `Gia han` cho hop dong `ACTIVE` va `EXPIRED`.

### Hop thoai gia han

Admin/staff co the nhap:

- Ngay ket thuc moi.
- Gia thue thang moi.
- Ghi chu phu luc gia han.

Sau khi luu, giao dien cap nhat lai hop dong va KPI dashboard.

## Kiem thu

Da chay:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Tao hop dong tu don thue da dat coc.
2. Goi API loc hop dong sap het han trong 365 ngay.
3. Gia han hop dong them 1 thang.
4. Kiem tra ngay ket thuc moi, gia thue moi va ghi chu phu luc.
5. Tiep tuc tao hoa don tien thue va thanh toan nhu luong Day 9/10.

## Demo flow Day 11

1. Chay backend va frontend.
2. Dang nhap admin/staff.
3. Vao `/admin`, mo tab `Hop dong`.
4. Chon bo loc `Sap het han 30 ngay` hoac `Da het han`.
5. Bam `Gia han`.
6. Nhap ngay ket thuc moi, gia thue moi va ghi chu.
7. Luu gia han va quan sat hop dong/KPI duoc cap nhat.

## Ghi chu database

Day 11 khong can them bang MySQL moi. Chuc nang gia han dung lai bang `lease_contracts` hien co bang cach cap nhat:

- `end_date`
- `monthly_rent`
- `terms`
- `status`

## Viec tiep theo cho Day 12

- Them lich su thong bao/nhac han cho tenant.
- Tao thong bao admin khi hop dong sap het han.
- Xuat bao cao hop dong sap het han ra CSV.
- Them trang lich lam viec cho staff theo ngay.
