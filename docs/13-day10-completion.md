# Day 10 Completion Checklist

## Muc tieu

Hoan thien lop bao cao sau khi da co hoa don va thanh toan Day 9: admin/staff xem duoc doanh thu theo thang, theo doi ty le thu tien, va xuat file CSV cong no de nop bao cao hoac doi soat.

## Backend da lam

### Bao cao doanh thu

Da them API:

```http
GET /api/admin/reports/revenue
GET /api/admin/reports/revenue?from=2026-02&to=2026-07
```

Mac dinh neu khong truyen `from`/`to`, he thong lay 6 thang gan nhat.

Bao cao tra ve:

- Tong so hoa don.
- So hoa don da thu.
- So hoa don chua thu.
- So hoa don qua han.
- Tong doanh thu ghi nhan.
- Tong tien da thu.
- Tong tien con phai thu.
- Ty le thu tien.
- Bang chi tiet tung ky `yyyy-MM`.

### Xuat CSV cong no

Da them API:

```http
GET /api/admin/rent-invoices/export.csv
GET /api/admin/rent-invoices/export.csv?status=PAID&billingPeriod=2026-07
```

File CSV gom:

- Ma hoa don.
- Ky hoa don.
- Trang thai.
- Khach thue.
- Email.
- Gian hang.
- Khu.
- Hop dong.
- So tien.
- Han thanh toan.
- Ngay thanh toan.
- Phuong thuc.
- Ma giao dich.
- Ghi chu.

Endpoint nay dung lai bo loc cua tab cong no.

## Frontend da lam

### Admin dashboard

Da them tab moi:

```text
Báo cáo
```

Trong tab nay admin/staff co the:

- Chon khoang thang bang `Tu thang` va `Den thang`.
- Xem KPI tong hoa don, da thu, con phai thu, ty le thu.
- Xem bieu do doanh thu theo thang.
- Xem bang chi tiet tung thang.

### Tab Cong no

Da them nut:

```text
Xuất CSV
```

Nut nay xuat danh sach hoa don theo dung bo loc hien tai.

## Hoan thien them tu ngay cu

Day 5 truoc do backend da co API tai giay to, nhung UI moi hien danh sach file. Day 10 da bo sung nut tai file trong trang:

```text
/tenant/profile
```

Tenant co the tai lai giay to da upload.

## Kiem thu

Da chay:

```text
Backend: ./mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Tao hoa don tien thue.
2. Tenant thanh toan hoa don.
3. Admin goi bao cao doanh thu theo ky.
4. Bao cao co tien da thu.
5. Admin xuat CSV cong no.
6. CSV co ma giao dich hoa don da thanh toan.

## Demo flow Day 10

1. Chay backend va frontend.
2. Tao hop dong active va hoa don tien thue nhu Day 9.
3. Tenant thanh toan demo hoa don.
4. Admin vao `/admin`.
5. Mo tab `Báo cáo`.
6. Chon khoang thang can xem.
7. Mo tab `Công nợ`, bam `Xuất CSV`.

## Viec tiep theo cho Day 11

- Nhac han thanh toan cho tenant.
- Loc hop dong sap het han.
- Bao cao top gian hang doanh thu cao.
- Trang lich su thong bao/admin notification.
