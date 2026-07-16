# StallLease Manager Frontend

Frontend Day 1 dung React, TypeScript, Vite, Tailwind CSS, lucide-react, Recharts, Axios va React Router.

## Chay local

```powershell
cd "C:\Java\Project_StallLease_Manager\StallLease Manager\frontend"
npm install
npm run dev
```

URL:

```text
http://localhost:5173
```

## Ket noi backend

Khi chay `npm run dev`, frontend mac dinh goi qua Vite proxy:

```text
/api -> http://localhost:8080/api
```

Neu can doi API base URL, tao file `.env.local`:

```properties
VITE_API_BASE_URL=http://localhost:8080/api
```

Chi can dat `VITE_API_BASE_URL` khi frontend production va backend chay tren hai domain khac nhau.

## Routes Day 1

- `/` landing page
- `/stalls` public stall catalog
- `/stalls/:id` stall detail
- `/admin` admin dashboard skeleton va floor map

## Kiem tra build

```powershell
npm run build
```
