# Day 12 Completion Checklist

## Muc tieu

Hoan thien trung tam thong bao va nhac han: admin/staff nhan canh bao hop dong sap het han/da het han, tenant nhan nhac han hoa don tien thue sap den han/qua han.

## Backend da lam

### Module notification

Da them module `notification` gom:

- `Notification`
- `NotificationType`
- `NotificationSeverity`
- `NotificationRepository`
- `NotificationService`
- `NotificationController`
- `NotificationResponse`

Bang moi:

```text
notifications
```

Bang nay luu:

- Nguoi nhan thong bao.
- Loai thong bao.
- Muc do uu tien.
- Tieu de/noi dung.
- Link hanh dong.
- Trang thai da doc/chua doc.

### API thong bao

Da them cac API:

```http
GET /api/notifications
GET /api/notifications/unread-count
PATCH /api/notifications/{notificationId}/read
PATCH /api/notifications/read-all
```

Tat ca endpoint yeu cau dang nhap.

### Dong bo nhac han tu du lieu that

Khi user goi API thong bao, he thong tu dong tao/cap nhat thong bao:

- Admin/staff:
  - Hop dong sap het han trong 30 ngay.
  - Hop dong da het han.
- Tenant:
  - Hoa don tien thue sap den han trong 7 ngay.
  - Hoa don tien thue qua han.

He thong dung `notification_key` de tranh tao trung thong bao cho cung mot su kien.

## Frontend da lam

### Admin

Da nang cap nut chuong tren `/admin`:

- Hien badge so thong bao chua doc.
- Bam chuong de mo popover thong bao.
- Xem danh sach nhac viec van hanh.
- Bam tung thong bao de danh dau da doc va di den trang lien quan.
- Co nut `Doc tat ca`.

### Tenant

Da them trang moi:

```text
/tenant/notifications
```

Tenant co the:

- Xem thong bao hoa don sap den han/qua han.
- Xem so thong bao chua doc.
- Bam `Mo` de sang trang thanh toan.
- Danh dau tung thong bao da doc.
- Danh dau tat ca da doc.

Da them link `Thong bao` vao thanh dieu huong sau khi dang nhap.

## Database

Da cap nhat:

```text
backend/database/stalllease_manager_mysql_day9.sql
docs/12-database-design.md
```

Bang moi `notifications` co khoa ngoai den `app_users`.

## Kiem thu

Da chay:

```text
Backend: .\mvnw.cmd test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

Frontend: npm run build
Build thanh cong
```

Smoke test backend da kiem tra them:

1. Tao hop dong va hoa don tien thue.
2. Tenant goi API thong bao.
3. He thong sinh thong bao `RENT_DUE_SOON`.
4. Tenant danh dau thong bao da doc.

## Demo flow Day 12

1. Chay backend va frontend.
2. Tao hop dong active va hoa don tien thue nhu Day 9.
3. Dang nhap tenant.
4. Mo `Thong bao`.
5. Bam `Mo` de sang trang thanh toan.
6. Dang nhap admin/staff, mo `/admin`, bam icon chuong de xem nhac viec hop dong.

## Viec tiep theo cho Day 13

- Them trang lich lam viec cho staff.
- Them bo loc/thong ke thong bao theo loai.
- Them xuat CSV danh sach thong bao/hop dong sap het han.
- Them mau email demo cho nhac han thanh toan.
