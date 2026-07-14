# Day 15 Completion Checklist

## Muc tieu

Them trang tong quan rieng cho khach thue. Truoc Day 15, tenant phai vao tung trang rieng nhu ho so, hop dong, thanh toan, thong bao. Sau Day 15, tenant co mot man hinh dau tien de xem nhanh tinh trang ho so, hop dong, cong no va viec can xu ly.

## Backend da lam

### API tong quan tenant

Da them API:

```http
GET /api/tenant/dashboard/summary
```

Endpoint nay duoc bao ve boi rule `/api/tenant/**`, nen chi tai khoan da dang nhap voi role `USER`, `ADMIN` hoac `STAFF` moi goi duoc.

### Du lieu API tra ve

API tong hop cac nhom du lieu sau:

- Ho so tenant.
- So giay to da upload.
- So hop dong dang hieu luc.
- So hop dong sap het han.
- So don thue dang cho xu ly.
- So don thue dang cho dat coc.
- So hoa don chua thanh toan.
- So hoa don qua han.
- Tong tien chua thanh toan.
- Tong tien qua han.
- Tong tien thue thang cua hop dong dang hieu luc.
- So thong bao chua doc.
- Hop dong hien tai.
- Hoa don gan nhat can thanh toan.
- Danh sach viec can lam cua tenant.

### Viec can lam cua tenant

Backend tu sinh cac action:

- Hoan thien ho so.
- Tai giay to ho so.
- Thanh toan dat coc.
- Thanh toan hoa don tien thue.
- Theo doi hop dong sap het han.
- Doc thong bao moi.

## Frontend da lam

### Trang `/tenant`

Da them trang moi:

```text
/tenant
```

Trang nay gom:

- Header chao khach thue.
- The tinh trang ho so.
- KPI hop dong hieu luc.
- KPI tien can thanh toan.
- KPI thong bao moi.
- KPI giay to ho so.
- Panel `Viec can lam`.
- Snapshot hop dong hien tai.
- Snapshot hoa don gan nhat.
- Cum lien ket nhanh toi ho so, don thue, thanh toan va thong bao.

### Dieu huong

Da them menu:

```text
Tong quan
```

Khi user dang nhap thanh cong voi role `USER`, he thong chuyen ve:

```text
/tenant
```

Thay vi vao thang `/tenant/profile` nhu truoc.

## Database

Day 15 khong can them bang moi.

Ly do: dashboard tenant chi tong hop tu cac bang da co:

- `tenant_profiles`
- `tenant_documents`
- `lease_applications`
- `lease_contracts`
- `payment_transactions`
- `notifications`

## Kiem thu

Da chay:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Tenant tao don thue.
2. Staff duyet don va tao hop dong.
3. Staff tao hoa don tien thue.
4. Tenant goi API `/api/tenant/dashboard/summary`.
5. He thong tra dung profile tenant.
6. Dashboard co hop dong active.
7. Dashboard co hoa don chua thanh toan.
8. Dashboard co action loai `RENT`.

## Demo flow Day 15

1. Chay backend va frontend.
2. Dang nhap bang tai khoan tenant.
3. Mo `/tenant`.
4. Xem KPI tong quan.
5. Xem viec can lam.
6. Bam `Xu ly` de di den trang lien quan.
7. Kiem tra hop dong hien tai va hoa don gan nhat.

## Viec tiep theo cho Day 16

- Them bo loc va lich su xu ly rieng cho tenant.
- Hoac them tinh nang danh gia/phan hoi cua tenant sau khi thue gian.
