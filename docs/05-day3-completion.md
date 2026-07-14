# Day 3 Completion Checklist

## Muc tieu

Mo rong module Area/Stall va public listing thanh mot catalog co kha nang loc tot hon va goi y gian hang phu hop voi nhu cau thue.

## Da hoan thanh

- Giu nguyen API public catalog da co tu Day 1:
  - `GET /api/public/areas`
  - `GET /api/public/stalls`
  - `GET /api/public/stalls/{id}`
- Bo sung filter theo loai gian tren frontend:
  - Food court
  - Kiosk dich vu
  - Luu niem
  - Ban le
- Bo sung API goi y gian hang:
  - `POST /api/public/stalls/recommendations`
- Tao DTO backend:
  - `StallMatchRequest`
  - `StallRecommendationResponse`
- Logic goi y dua tren:
  - Nganh hang
  - Ngan sach thue thang
  - Dien tich toi thieu
  - Khu uu tien
  - Uu tien khu dong khach
  - Co xem gian dang giu cho hay khong
- Ket qua goi y co:
  - Diem phu hop 0-100
  - Nhan xet muc do phu hop
  - Ly do phu hop
  - Canh bao/rui ro neu co
  - Thong tin gian hang day du
- Nang cap trang `/stalls`:
  - Form goi y gian phu hop
  - Danh sach ket qua goi y co diem va ly do
  - Bo loc tim kiem/khu/trang thai/loai gian
  - Thong ke nhanh so gian dang hien thi, so gian san sang, gia thap nhat
- Nang cap trang chi tiet gian hang:
  - Sua text tieng Viet co dau
  - Them thong tin vi tri luoi va ghi chu so sanh ngan sach/dien tich

## API mau

```http
POST /api/public/stalls/recommendations
Content-Type: application/json

{
  "businessLine": "Ẩm thực",
  "maxMonthlyBudget": 22000000,
  "minSizeM2": 18,
  "preferredAreaCode": "A",
  "highTrafficPriority": true,
  "includeReserved": false
}
```

Ket qua mau:

```text
Top recommendation: A-01
Match score: 100
```

## Ket qua kiem thu

Backend:

```text
.\mvnw.cmd test
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Frontend:

```text
npm run build
Build success
```

Demo API:

```text
POST /api/public/stalls/recommendations -> 6 recommendations
TopCode = A-01
TopScore = 100
```

Frontend:

```text
GET http://127.0.0.1:5173/stalls -> 200
```

## Dang chay local

- Backend: `http://localhost:8080`
- Frontend: `http://127.0.0.1:5173`

## Demo flow

1. Mo `http://127.0.0.1:5173/stalls`.
2. O khoi goi y, nhap:
   - Nganh hang: `Ẩm thực`
   - Ngan sach: `22000000`
   - Dien tich: `18`
   - Khu uu tien: `Khu A Food Court`
3. Bam `Tìm gợi ý`.
4. Xem cac gian duoc xep hang theo diem phu hop.
5. Bam mot ket qua de vao trang chi tiet gian hang.
6. Thu bo loc khu/trang thai/loai gian o danh sach ben duoi.

## Luu y

- Day 3 chua tao form gui don thue. Nut `Đăng ký thuê gian này` hien la CTA cho Day 6.
- Logic goi y hien la rule-based de demo on dinh; sau nay co the nang cap thanh AI/API recommendation.
- Public endpoint recommendation khong can dang nhap, vi day la chuc nang tu van ban dau cho visitor.

## Viec tiep theo cho Day 4

- Admin UI quan ly gian hang.
- Cap nhat trang thai gian hang tu dashboard.
- Floor map co tuong tac tot hon cho staff/admin.
