# LowLands Coffee Deployment Guide

Huong dan nay danh cho viec dua LowLands Coffee len production that:

- Frontend Next.js deploy tren Vercel.
- Backend Spring Boot deploy tren Railway.
- PostgreSQL production dung Railway PostgreSQL.
- Frontend production goi backend production qua public URL.

Tham khao chinh thuc:

- Railway monorepo root directory: https://docs.railway.com/deployments/monorepo
- Railway variables: https://docs.railway.com/variables
- Railway PostgreSQL variables: https://docs.railway.com/databases/postgresql
- Railway public domain: https://docs.railway.com/networking/public-networking
- Railway GitHub autodeploy: https://docs.railway.com/deployments/github-autodeploys
- Vercel environment variables: https://vercel.com/docs/environment-variables
- Vercel project settings: https://vercel.com/docs/project-configuration/project-settings

## Deployment Audit Report

Frontend thuc te nam o `code/frontend`, dung Next.js 16, lenh build la `npm run build`.

Backend thuc te nam o `code/backend`, dung Spring Boot 4.1.0, Java 21, Maven wrapper `./mvnw`, lenh build la `./mvnw clean package`.

Database dung PostgreSQL va Flyway migration trong `code/backend/src/main/resources/db/migration`. App giu `spring.jpa.hibernate.ddl-auto=validate`, khong tu tao/xoa schema bang Hibernate.

Nhung diem da chuan bi cho production:

- Backend doc duoc `PORT` cua Railway va van ho tro `SERVER_PORT` local.
- Backend doc duoc `DB_URL` dang JDBC hoac `DATABASE_URL` dang `postgresql://...` cua Railway.
- CORS doc `FRONTEND_URL` hoac `APP_CORS_ALLOWED_ORIGINS`.
- Frontend goi API qua `NEXT_PUBLIC_API_URL`.
- Backend co Dockerfile rieng tai `code/backend/Dockerfile` de pin Java 21 tren Railway.
- Storage upload anh co the chay che do `disabled` neu chua co MinIO/S3, backend khong bi chet luc khoi dong.

Rui ro can nho:

- Neu quen `FRONTEND_URL`, Vercel se bi CORS khi goi Railway.
- Neu quen `NEXT_PUBLIC_API_URL`, frontend production co the goi sai backend.
- Neu dung VNPay that/sandbox, `VNPAY_RETURN_URL` phai la public backend URL cua Railway.
- Neu can upload anh san pham, phai cau hinh MinIO/S3-compatible storage.
- Khong dua `.env` that, secret, password DB, VNPay Hash Secret len GitHub.

## Truoc Khi Deploy

Ban can co:

- GitHub repository chua source code LowLands Coffee.
- Tai khoan Railway.
- Tai khoan Vercel.
- Branch deploy chinh, thuong la `main`.
- VNPay sandbox merchant neu muon test thanh toan VNPay.

Lenh kiem tra local nen chay truoc:

```bash
cd code/backend
./mvnw clean package

cd ../frontend
npm run build
```

## PHAN A - Push Code Len GitHub

Neu ban chua commit code, chay tu thu muc goc `LowLands_Coffee/`:

```bash
git status
git add .
git commit -m "chore: prepare production deployment"
git push origin main
```

Kiem tra tren GitHub:

- Mo repository cua ban.
- Chon branch `main`.
- Dam bao cac file sau co tren GitHub:
  - `code/backend/Dockerfile`
  - `code/backend/src/main/resources/application.properties`
  - `code/frontend/next.config.ts`
  - `.env.example`
  - `docs/DEPLOYMENT-GUIDE.md`

Tuyet doi khong push file `.env` that.

## PHAN B - Tao Railway Project

1. Vao https://railway.com hoac https://railway.app va dang nhap.
2. Bam `New Project`.
3. Chon `Deploy from GitHub repo`.
4. Chon repository LowLands Coffee cua ban.
5. Khi Railway tao service tu repo, dat ten service backend la `lowlands-backend`.
6. Mo service `lowlands-backend`.
7. Vao `Settings`.
8. Tim `Root Directory`.
9. Nhap chinh xac:

```text
code/backend
```

10. Luu lai.

Voi root directory nay, Railway se build backend rieng, khong lay frontend vao image backend. Dockerfile nam trong `code/backend/Dockerfile`, nen Railway co the build bang Dockerfile.

Neu Railway hoi build/start command:

- Build command: de trong neu Railway dung Dockerfile.
- Start command: de trong neu Railway dung Dockerfile.
- Dockerfile path: `Dockerfile` neu Root Directory da la `code/backend`.

## PHAN C - Tao PostgreSQL Railway

1. Trong Railway project, bam `New`.
2. Chon `Database`.
3. Chon `Add PostgreSQL`.
4. Doi ten database service thanh `Postgres` neu Railway cho phep. Neu ten khac, nho dung dung ten service do khi reference variables.
5. Mo service PostgreSQL.
6. Vao tab `Variables`.
7. Ban se thay cac bien Railway PostgreSQL nhu:
   - `PGHOST`
   - `PGPORT`
   - `PGUSER`
   - `PGPASSWORD`
   - `PGDATABASE`
   - `DATABASE_URL`

Backend LowLands co the doc truc tiep `DATABASE_URL`. Neu muon dung convention cu cua project, ban cung co the tao:

```text
DB_URL=jdbc:postgresql://<host>:<port>/<database>?sslmode=require
DB_USERNAME=<username>
DB_PASSWORD=<password>
```

Khuyen nghi tren Railway:

- Dung `DATABASE_URL` bang reference variable toi Postgres.
- Khong can tao `DB_USERNAME/DB_PASSWORD` neu `DATABASE_URL` da chua user/password.

Trong service `lowlands-backend`, vao `Variables`, bam `New Variable` hoac `RAW Editor`, them:

```text
DATABASE_URL=${{Postgres.DATABASE_URL}}
```

Neu PostgreSQL service khong ten la `Postgres`, chon bang autocomplete cua Railway hoac thay `Postgres` bang dung ten service, vi Railway dung cu phap `${{SERVICE_NAME.VAR}}`.

## PHAN D - Deploy Spring Boot Tren Railway

Trong service `lowlands-backend`, vao tab `Variables` va them cac bien sau.

Bat buoc:

```text
DATABASE_URL=${{Postgres.DATABASE_URL}}
JWT_SECRET=<chuoi-random-dai-it-nhat-32-ky-tu>
FRONTEND_URL=<se-cap-nhat-sau-khi-co-vercel-url>
STORAGE_PROVIDER=disabled
```

Tao JWT secret tren may cua ban:

```bash
openssl rand -base64 48
```

Neu muon dung VNPay sandbox:

```text
VNPAY_TMN_CODE=<tmn-code-tu-vnpay-sandbox>
VNPAY_HASH_SECRET=<hash-secret-tu-vnpay-sandbox>
VNPAY_PAYMENT_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
VNPAY_RETURN_URL=https://<railway-backend-domain>/api/v1/payment/vnpay/return
FRONTEND_PAYMENT_RESULT_URL=https://<vercel-frontend-domain>/vi/payment/result
VNPAY_LOCALE=vn
```

Neu chua co domain Railway/Vercel, tam thoi co the de trong VNPay, deploy backend truoc, roi cap nhat sau.

Neu can upload anh san pham:

```text
STORAGE_PROVIDER=minio
MINIO_ENDPOINT=<https-endpoint-cua-minio-hoac-s3-compatible>
MINIO_ACCESS_KEY=<access-key>
MINIO_SECRET_KEY=<secret-key>
MINIO_BUCKET=lowlands
MINIO_PUBLIC_BASE_URL=<public-url-cua-bucket>
STORAGE_MAX_FILE_SIZE=5242880
```

Deploy backend:

1. Mo service `lowlands-backend`.
2. Vao `Deployments`.
3. Bam `Deploy Latest Commit` neu Railway chua tu deploy.
4. Cho build xong.
5. Vao `Logs` kiem tra khong co loi datasource, Flyway, JWT, MinIO.

Tao public domain backend:

1. Mo service `lowlands-backend`.
2. Vao `Settings`.
3. Tim `Networking` -> `Public Networking`.
4. Bam `Generate Domain`.
5. Copy domain, vi du:

```text
https://lowlands-backend-production.up.railway.app
```

Kiem tra backend:

```text
https://<railway-backend-domain>/api-docs
https://<railway-backend-domain>/swagger-ui.html
https://<railway-backend-domain>/api/v1/menu
https://<railway-backend-domain>/api/v1/products
```

Neu Swagger redirect sang `/swagger-ui/index.html` thi van binh thuong.

Sau khi co Railway backend domain, quay lai `Variables` cua backend va dat:

```text
VNPAY_RETURN_URL=https://<railway-backend-domain>/api/v1/payment/vnpay/return
```

Sau moi lan sua variables tren Railway, bam `Deploy`/`Redeploy` de bien moi co hieu luc.

## PHAN E - Deploy Next.js Len Vercel

1. Vao https://vercel.com va dang nhap.
2. Bam `Add New` -> `Project`.
3. Import GitHub repository LowLands Coffee.
4. O buoc cau hinh project, dat:

```text
Framework Preset: Next.js
Root Directory: code/frontend
Install Command: npm install
Build Command: npm run build
Output Directory: de trong
```

5. Mo `Environment Variables`, them:

```text
NEXT_PUBLIC_API_URL=https://<railway-backend-domain>/api/v1
NEXT_PUBLIC_APP_URL=https://<vercel-frontend-domain>
```

Lan deploy dau tien, neu chua biet `NEXT_PUBLIC_APP_URL`, co the de tam:

```text
NEXT_PUBLIC_APP_URL=https://<ten-project-vercel>.vercel.app
```

Sau khi Vercel deploy xong, copy production domain that cua Vercel va cap nhat lai bien nay neu can.

6. Bam `Deploy`.
7. Cho build xong.
8. Mo production URL, vi du:

```text
https://lowlands-coffee.vercel.app/vi
```

## PHAN F - Ket Noi Frontend Va Backend

Sau khi co Vercel production URL, quay lai Railway backend:

1. Mo service `lowlands-backend`.
2. Vao `Variables`.
3. Dat:

```text
FRONTEND_URL=https://<vercel-frontend-domain>
FRONTEND_PAYMENT_RESULT_URL=https://<vercel-frontend-domain>/vi/payment/result
```

4. Neu co nhieu domain frontend, dung:

```text
APP_CORS_ALLOWED_ORIGINS=https://<vercel-frontend-domain>,https://<custom-domain>
```

5. Bam `Redeploy`.

Sau do quay lai Vercel:

1. Mo project frontend.
2. Vao `Settings` -> `Environment Variables`.
3. Dam bao:

```text
NEXT_PUBLIC_API_URL=https://<railway-backend-domain>/api/v1
NEXT_PUBLIC_APP_URL=https://<vercel-frontend-domain>
```

4. Vao `Deployments`.
5. Bam menu cua deployment moi nhat -> `Redeploy`.

Kiem tra CORS:

- Mo website Vercel.
- Mo DevTools -> Network.
- Reload trang `/vi/menu`.
- Request toi `https://<railway-backend-domain>/api/v1/products` phai tra `200`.
- Neu loi CORS, kiem tra `FRONTEND_URL` tren Railway co dung origin khong. Origin chi gom protocol + domain, khong co path. Dung: `https://abc.vercel.app`. Sai: `https://abc.vercel.app/vi`.

## PHAN G - Test Website Tu May Khac

Dung dien thoai bat 4G/5G, khong dung chung Wi-Fi voi may dev.

Test customer:

1. Mo:

```text
https://<vercel-frontend-domain>/vi
```

2. Vao `Thuc don`.
3. Mo chi tiet san pham.
4. Them vao gio hang.
5. Hover/click gio hang neu dung desktop.
6. Vao checkout.
7. Dat don COD.
8. Neu test VNPay, chon VNPay va dam bao trang chuyen sang cong VNPay.
9. Sau khi thanh toan/test callback, quay ve trang ket qua thanh toan.

Test auth:

1. Dang ky tai khoan moi.
2. Dang nhap.
3. Kiem tra trang tai khoan.
4. Dat don khi da dang nhap.
5. Sau khi don hoan tat, vao chi tiet san pham de danh gia.

Test admin/manager/staff:

1. Mo:

```text
https://<vercel-frontend-domain>/vi/portal/login
```

2. Dang nhap bang admin/staff demo neu da seed.
3. Vao dashboard.
4. Vao san pham, don hang, POS.
5. Tao don test.
6. Chuyen trang thai don: xac nhan -> pha che -> san sang -> hoan tat.

Test backend truc tiep:

```text
https://<railway-backend-domain>/api/v1/products
https://<railway-backend-domain>/api/v1/menu
```

Neu endpoint public tra JSON la backend da public thanh cong.

## PHAN H - Cap Nhat Code Sau Nay

Khi ban sua code sau nay:

```bash
git status
git add .
git commit -m "update"
git push origin main
```

Vercel:

- Neu project da ket noi GitHub va branch production la `main`, Vercel se tu build lai frontend khi push len `main`.
- Neu chi sua backend, Vercel co the van tao deployment neu repo chung monorepo. Co the cau hinh ignored build step sau nay neu muon toi uu.

Railway:

- Service `lowlands-backend` ket noi GitHub se auto deploy khi co commit moi tren branch da cau hinh.
- Nen dat Watch Paths cho backend la:

```text
/code/backend/**
/.env.example
/docs/**
```

De tranh backend rebuild khi chi sua frontend.

Neu Railway khong auto deploy:

1. Mo service backend.
2. Vao `Deployments`.
3. Bam `Deploy Latest Commit`.

## Troubleshooting Nhanh

Loi CORS:

- `FRONTEND_URL` tren Railway sai hoac thieu.
- Gia tri dung phai la `https://<vercel-domain>`, khong co `/vi`.
- Sau khi sua variable phai redeploy Railway.

Frontend van goi localhost:

- Vercel thieu `NEXT_PUBLIC_API_URL`.
- Sau khi sua env tren Vercel phai redeploy frontend.

Backend khong start vi datasource:

- Kiem tra Railway backend variable `DATABASE_URL`.
- Neu dung `DB_URL`, phai la `jdbc:postgresql://...`.
- Neu dung `DATABASE_URL`, co the la `postgresql://...`, backend da tu convert.

VNPay khong quay ve app:

- `VNPAY_RETURN_URL` phai la Railway backend public URL.
- `FRONTEND_PAYMENT_RESULT_URL` phai la Vercel frontend URL.
- Merchant VNPay sandbox phai khai bao website URL hop le, vi du `https://lowlands-coffee.vercel.app`.

Upload anh san pham loi:

- Neu `STORAGE_PROVIDER=disabled`, upload anh se bao chua cau hinh storage.
- Neu can upload, cau hinh `STORAGE_PROVIDER=minio` va day du `MINIO_*`.

Migration loi:

- Khong sua migration cu da chay.
- Neu DB production moi, Flyway se chay tu `V1` toi migration moi nhat.
- Neu migration fail, doc log Railway, sua bang migration moi, khong edit migration da apply tren DB production.
