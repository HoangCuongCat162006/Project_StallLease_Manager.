# StallLease Manager - Project Blueprint

Tai lieu nay la buoc dau tien cua du an: de xuat cau truc thu muc, database schema, entity list, API list va UI routes. Muc tieu la giu cho qua trinh code theo tung vertical slice: database -> backend API -> frontend UI -> demo flow.

## 1. Cau truc thu muc de xuat

Repo hien tai dang la mot Spring Boot project o thu muc goc. Theo Note, du an nen tach thanh 2 phan ro rang:

```text
StallLease Manager/
  backend/
    pom.xml
    mvnw
    mvnw.cmd
    src/
      main/
        java/com/stalllease/manager/
          StallLeaseManagerApplication.java
          common/
            config/
            exception/
            response/
            security/
          auth/
            controller/
            dto/
            service/
          user/
            entity/
            repository/
            service/
            controller/
          area/
            entity/
            repository/
            service/
            controller/
          stall/
            entity/
            repository/
            service/
            controller/
          tenant/
            entity/
            repository/
            service/
            controller/
          leaseapplication/
            entity/
            repository/
            service/
            controller/
          contract/
            entity/
            repository/
            service/
            controller/
          invoice/
            entity/
            repository/
            service/
            controller/
          payment/
            entity/
            repository/
            service/
            controller/
          document/
            entity/
            repository/
            service/
            controller/
          notification/
            entity/
            repository/
            service/
            controller/
          dashboard/
            controller/
            dto/
            service/
          report/
            controller/
            dto/
            service/
          chatbot/
            controller/
            dto/
            service/
          seed/
        resources/
          application.properties
      test/
    uploads/

  frontend/
    package.json
    vite.config.ts
    index.html
    src/
      main.tsx
      App.tsx
      assets/
      components/
        ui/
        layout/
        shared/
      lib/
        api.ts
        auth.ts
        utils.ts
      routes/
        PublicRoutes.tsx
        AdminRoutes.tsx
        TenantRoutes.tsx
      pages/
        public/
        auth/
        admin/
        staff/
        tenant/
      hooks/
      types/
      styles/

  docs/
    01-project-blueprint.md
```

Giai doan dau nen uu tien backend va frontend chay duoc truoc. Sau do moi them payment sandbox, PDF, upload nang cao va polish UI.

## 2. Database schema de xuat

Database name:

```sql
CREATE DATABASE stalllease_manager
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Bang chinh

#### users

Dung cho Admin, Staff va Tenant/User.

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| full_name | VARCHAR(120) | Ten hien thi |
| email | VARCHAR(160) UNIQUE | Dang nhap |
| password_hash | VARCHAR(255) | BCrypt |
| phone | VARCHAR(30) | Optional |
| role | VARCHAR(30) | ADMIN, STAFF, TENANT |
| status | VARCHAR(30) | ACTIVE, INACTIVE, PENDING_VERIFY |
| email_verified | BOOLEAN | Xac thuc email |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### password_reset_otps

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| user_id | BIGINT FK users.id | Tai khoan |
| otp_hash | VARCHAR(255) | Khong luu OTP plain text |
| expires_at | DATETIME | Het han |
| used | BOOLEAN | Da dung |
| attempt_count | INT | Gioi han so lan thu |
| created_at | DATETIME | Audit |

#### areas

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| code | VARCHAR(30) UNIQUE | A, B, C |
| name | VARCHAR(120) | Khu A Food Court |
| description | TEXT | Mo ta |
| floor_label | VARCHAR(60) | Tang/day |
| display_order | INT | Sap xep UI |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### stalls

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| area_id | BIGINT FK areas.id | Khu |
| code | VARCHAR(40) UNIQUE | A-01 |
| name | VARCHAR(120) | Ten hien thi |
| type | VARCHAR(40) | FOOD_COURT, KIOSK, SOUVENIR, RETAIL |
| size_m2 | DECIMAL(10,2) | Dien tich |
| monthly_price | DECIMAL(15,2) | Gia thue thang |
| deposit_amount | DECIMAL(15,2) | Tien coc |
| status | VARCHAR(40) | AVAILABLE, RESERVED, OCCUPIED, MAINTENANCE |
| description | TEXT | Mo ta |
| image_url | VARCHAR(255) | Anh demo |
| grid_row | INT | Floor map |
| grid_col | INT | Floor map |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### tenants

Ho so khach thue, lien ket voi user role TENANT.

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| user_id | BIGINT FK users.id | Tai khoan |
| tenant_type | VARCHAR(30) | INDIVIDUAL, BUSINESS |
| business_name | VARCHAR(160) | Neu doanh nghiep |
| tax_code | VARCHAR(60) | Optional |
| industry | VARCHAR(120) | Nganh hang |
| representative_name | VARCHAR(120) | Dai dien |
| address | VARCHAR(255) | Dia chi |
| verification_status | VARCHAR(40) | UNVERIFIED, PENDING, VERIFIED, REJECTED |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### lease_applications

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| tenant_id | BIGINT FK tenants.id | Nguoi nop |
| stall_id | BIGINT FK stalls.id | Gian mong muon |
| desired_start_date | DATE | Ngay bat dau |
| desired_end_date | DATE | Ngay ket thuc |
| business_line | VARCHAR(160) | Nganh hang |
| note | TEXT | Ghi chu |
| status | VARCHAR(40) | PENDING, NEED_MORE_INFO, APPROVED, REJECTED, DEPOSIT_PENDING, DEPOSIT_PAID |
| staff_note | TEXT | Ly do/yeu cau bo sung |
| reviewed_by | BIGINT FK users.id | Staff/Admin |
| reviewed_at | DATETIME | Thoi diem duyet |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### contracts

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| contract_no | VARCHAR(60) UNIQUE | Ma hop dong |
| application_id | BIGINT FK lease_applications.id | Don goc |
| tenant_id | BIGINT FK tenants.id | Khach thue |
| stall_id | BIGINT FK stalls.id | Gian thue |
| start_date | DATE | Bat dau |
| end_date | DATE | Ket thuc |
| deposit_amount | DECIMAL(15,2) | Tien coc |
| monthly_rent | DECIMAL(15,2) | Phi thue thang |
| terms | TEXT | Dieu khoan |
| status | VARCHAR(40) | DRAFT, ACTIVE, EXPIRED, TERMINATED |
| pdf_path | VARCHAR(255) | File PDF sau nay |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### invoices

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| invoice_no | VARCHAR(60) UNIQUE | Ma hoa don |
| contract_id | BIGINT FK contracts.id | Hop dong |
| tenant_id | BIGINT FK tenants.id | Khach thue |
| type | VARCHAR(40) | DEPOSIT, MONTHLY_RENT, SERVICE_FEE |
| amount | DECIMAL(15,2) | So tien |
| due_date | DATE | Han thanh toan |
| paid_at | DATETIME | Da thanh toan luc |
| status | VARCHAR(40) | UNPAID, PAID, OVERDUE, CANCELLED |
| created_at | DATETIME | Audit |
| updated_at | DATETIME | Audit |

#### payments

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| invoice_id | BIGINT FK invoices.id | Hoa don |
| amount | DECIMAL(15,2) | So tien |
| provider | VARCHAR(40) | VNPAY, MOMO, MOCK |
| transaction_ref | VARCHAR(120) | Ma giao dich |
| status | VARCHAR(40) | INIT, SUCCESS, FAILED, CANCELLED |
| payment_url | TEXT | Link thanh toan neu co |
| paid_at | DATETIME | Thoi diem thanh cong |
| raw_response | TEXT | Luu response sandbox |
| created_at | DATETIME | Audit |

#### documents

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| tenant_id | BIGINT FK tenants.id | Chu so huu |
| application_id | BIGINT FK lease_applications.id NULL | Gan voi don neu co |
| type | VARCHAR(40) | ID_CARD, BUSINESS_LICENSE, PERMIT, CONTRACT_SCAN, STALL_IMAGE |
| file_name | VARCHAR(255) | Ten file goc |
| file_path | VARCHAR(255) | Luu local uploads |
| content_type | VARCHAR(120) | MIME |
| size_bytes | BIGINT | Dung luong |
| uploaded_by | BIGINT FK users.id | Nguoi upload |
| created_at | DATETIME | Audit |

#### notifications

| Column | Type | Ghi chu |
| --- | --- | --- |
| id | BIGINT PK | Auto increment |
| user_id | BIGINT FK users.id | Nguoi nhan |
| title | VARCHAR(160) | Tieu de |
| message | TEXT | Noi dung |
| type | VARCHAR(40) | APPLICATION, PAYMENT, CONTRACT, SYSTEM |
| read_at | DATETIME NULL | Da doc |
| created_at | DATETIME | Audit |

## 3. Entity list

### Core entities ngay nen co

- User
- PasswordResetOtp
- Area
- Stall
- Tenant
- LeaseApplication
- Contract
- Invoice
- Payment
- Document
- Notification

### Enums nen tach rieng

- Role: ADMIN, STAFF, TENANT
- UserStatus: ACTIVE, INACTIVE, PENDING_VERIFY
- StallType: FOOD_COURT, KIOSK, SOUVENIR, RETAIL
- StallStatus: AVAILABLE, RESERVED, OCCUPIED, MAINTENANCE
- TenantType: INDIVIDUAL, BUSINESS
- VerificationStatus: UNVERIFIED, PENDING, VERIFIED, REJECTED
- LeaseApplicationStatus: PENDING, NEED_MORE_INFO, APPROVED, REJECTED, DEPOSIT_PENDING, DEPOSIT_PAID
- ContractStatus: DRAFT, ACTIVE, EXPIRED, TERMINATED
- InvoiceType: DEPOSIT, MONTHLY_RENT, SERVICE_FEE
- InvoiceStatus: UNPAID, PAID, OVERDUE, CANCELLED
- PaymentProvider: VNPAY, MOMO, MOCK
- PaymentStatus: INIT, SUCCESS, FAILED, CANCELLED
- DocumentType: ID_CARD, BUSINESS_LICENSE, PERMIT, CONTRACT_SCAN, STALL_IMAGE
- NotificationType: APPLICATION, PAYMENT, CONTRACT, SYSTEM

## 4. API list de xuat

Base URL backend: `http://localhost:8080/api`

### Public APIs

| Method | Endpoint | Chuc nang |
| --- | --- | --- |
| GET | /public/areas | Danh sach khu |
| GET | /public/stalls | Danh sach gian, filter theo area/status/type |
| GET | /public/stalls/{id} | Chi tiet gian |
| POST | /public/lease-inquiries | Visitor gui yeu cau tu van thue |
| POST | /public/chatbot/messages | Chatbot FAQ rule-based |

### Auth APIs

| Method | Endpoint | Chuc nang |
| --- | --- | --- |
| POST | /auth/register | Dang ky tenant |
| POST | /auth/login | Dang nhap, tra JWT |
| POST | /auth/forgot-password | Gui OTP email |
| POST | /auth/reset-password | Reset bang OTP |
| POST | /auth/verify-email | Xac thuc email dang ky bang OTP |
| POST | /auth/resend-verification | Gui lai OTP xac thuc email co gioi han |
| GET | /auth/me | Lay thong tin user dang nhap |

### Admin/Staff APIs

| Method | Endpoint | Chuc nang |
| --- | --- | --- |
| GET | /admin/dashboard/summary | KPI tong quan |
| GET | /admin/dashboard/revenue | Chart doanh thu |
| GET | /admin/users | Quan ly user |
| POST | /admin/users | Admin tao tai khoan |
| PUT | /admin/users/{id} | Cap nhat role, khoa/mo va xac thuc email |
| GET | /admin/settings | Lay cau hinh he thong |
| PUT | /admin/settings/{key} | Cap nhat cau hinh he thong |
| GET | /admin/public-inquiries | Danh sach yeu cau tu van public |
| PATCH | /admin/public-inquiries/{id} | Cap nhat trang thai/ghi chu tu van |
| GET | /admin/areas | Danh sach khu |
| POST | /admin/areas | Tao khu |
| PUT | /admin/areas/{id} | Cap nhat khu |
| DELETE | /admin/areas/{id} | Xoa khu neu hop le |
| GET | /admin/stalls | Danh sach gian |
| POST | /admin/stalls | Tao gian |
| PUT | /admin/stalls/{id} | Cap nhat gian |
| DELETE | /admin/stalls/{id} | Xoa gian chua phat sinh nghiep vu |
| PATCH | /admin/stalls/{id}/status | Doi trang thai gian |
| GET | /admin/tenants | Danh sach tenant |
| GET | /admin/lease-applications | Danh sach don thue |
| GET | /admin/lease-applications/{id} | Chi tiet don |
| PATCH | /admin/lease-applications/{id}/review | Duyet/tu choi/yeu cau bo sung |
| GET | /admin/contracts | Danh sach hop dong |
| POST | /admin/contracts | Tao hop dong tu don da duyet |
| PATCH | /admin/contracts/{id}/status | Doi trang thai |
| GET | /admin/invoices | Danh sach hoa don |
| POST | /admin/invoices | Tao hoa don |
| GET | /admin/payments | Lich su thanh toan |
| GET | /admin/reports/revenue | Bao cao doanh thu |
| GET | /admin/reports/debt | Bao cao cong no |
| GET | /admin/notifications | Thong bao quan tri |

### Tenant APIs

| Method | Endpoint | Chuc nang |
| --- | --- | --- |
| GET | /tenant/profile | Xem ho so |
| PUT | /tenant/profile | Cap nhat ho so |
| POST | /tenant/documents | Upload giay to |
| GET | /tenant/documents | Tai lieu cua toi |
| GET | /tenant/lease-applications | Don thue cua toi |
| POST | /tenant/lease-applications | Gui don thue khi da dang nhap |
| GET | /tenant/contracts | Hop dong cua toi |
| GET | /tenant/contracts/{id}/download | Tai PDF hop dong |
| GET | /tenant/invoices | Hoa don cua toi |
| POST | /tenant/invoices/{id}/payments/mock | Thanh toan mock de demo |
| POST | /tenant/invoices/{id}/payments/vnpay | Tao URL VNPay sandbox |
| GET | /tenant/notifications | Thong bao cua toi |
| PATCH | /tenant/notifications/{id}/read | Danh dau da doc |

## 5. UI routes de xuat

Frontend URL: `http://localhost:5173`

### Public routes

| Route | Man hinh |
| --- | --- |
| / | Landing page |
| /stalls | Danh sach gian trong |
| /stalls/:id | Chi tiet gian |
| /lease-inquiry | Form yeu cau tu van thue |
| /login | Dang nhap |
| /register | Dang ky |
| /forgot-password | Quen mat khau |
| /reset-password | Reset mat khau |
| /verify-email | Xac thuc email dang ky |

### Tenant routes

| Route | Man hinh |
| --- | --- |
| /tenant | Tenant dashboard |
| /tenant/profile | Ho so khach thue |
| /tenant/documents | Tai lieu |
| /tenant/applications | Don thue cua toi |
| /tenant/contracts | Hop dong |
| /tenant/invoices | Hoa don |
| /tenant/payments | Lich su thanh toan |
| /tenant/notifications | Thong bao |

### Staff/Admin routes

Dung chung layout dashboard. Admin co them user/system settings.

| Route | Man hinh |
| --- | --- |
| /admin/inquiries | Xu ly yeu cau tu van public |
| /admin/catalog | CRUD khu vuc va gian hang |
| /admin/system | Quan ly user va cau hinh (Admin only) |

| Route | Man hinh |
| --- | --- |
| /admin | Dashboard tong quan |
| /admin/floor-map | So do mat bang |
| /admin/areas | Quan ly khu |
| /admin/stalls | Quan ly gian hang |
| /admin/tenants | Quan ly tenant |
| /admin/applications | Duyet don thue |
| /admin/contracts | Quan ly hop dong |
| /admin/invoices | Quan ly hoa don |
| /admin/payments | Giao dich |
| /admin/reports | Bao cao |
| /admin/notifications | Thong bao |
| /admin/users | Quan ly user, chi Admin |
| /admin/settings | Cau hinh, chi Admin |

## 6. Ke hoach Day 1 - vertical slice dau tien

Day 1 khong nen lam het auth/payment. Muc tieu la co skeleton chay duoc, ket noi database, seed du lieu co ban, backend API public tra danh sach stall, frontend landing/listing lay du lieu that tu API.

### Muc tieu trong ngay

- Tach project thanh `backend/` va `frontend/`.
- Backend Spring Boot compile duoc.
- Ket noi MySQL bang `stalllease_manager`.
- Tao entity/repository/service/controller cho Area va Stall.
- Seed 3 khu va khoang 30 gian hang.
- Frontend Vite React chay duoc.
- UI co landing page, danh sach gian, admin layout skeleton.
- Trang `/stalls` goi API backend that.

### Database/entity can tao trong Day 1

- Area
- Stall
- Enums: StallType, StallStatus
- Base audit fields: createdAt, updatedAt

### Backend API can co trong Day 1

- `GET /api/public/areas`
- `GET /api/public/stalls`
- `GET /api/public/stalls/{id}`
- `GET /api/admin/dashboard/summary` ban dau co the tra KPI tu stalls

### Frontend man hinh can co trong Day 1

- `/` Landing page
- `/stalls` Stall listing co filter/search co ban
- `/stalls/:id` Stall detail co CTA dang ky thue
- `/admin` Dashboard skeleton co KPI tu backend

### Luong test cuoi ngay

1. Chay MySQL va tao database `stalllease_manager`.
2. Chay backend o `http://localhost:8080`.
3. Mo `http://localhost:8080/api/public/stalls` va thay danh sach gian seed.
4. Chay frontend o `http://localhost:5173`.
5. Mo `/stalls`, thay du lieu gian hang lay tu backend.
6. Mo `/admin`, thay KPI tong so gian, gian trong, dang thue, bao tri.

### Tieu chi hoan thanh Day 1

- Backend compile khong loi.
- Frontend install va dev server chay khong loi.
- API public stalls tra du lieu that tu database.
- UI khong la mock rong: it nhat danh sach stall va KPI lay tu backend.
- Co README ngan ve cach chay local.

## 7. Thu tu lam tiep theo

1. Day 1: setup project + database + Area/Stall + public listing + dashboard skeleton.
2. Day 2: auth JWT + role + demo accounts BCrypt.
3. Day 3: public application form gan voi tenant/user.
4. Day 4: admin/staff stall management va floor map.
5. Day 5: tenant profile va document upload.

Quy tac lam viec: moi ngay phai co mot flow demo chay duoc, khong chi code backend rieng va khong chi lam UI mock rieng.
