# Hướng dẫn Triển khai Hệ thống DISCUSS (Self-Hosting & CI/CD)

Tài liệu này hướng dẫn cách cài đặt, cấu hình và triển khai hệ thống **DISCUSS** (gồm 5 dịch vụ: `frontend`, `backend`, `mysql`, `redis`, `minio`) trên máy cục bộ hoặc máy chủ VPS bằng **Docker Compose** và **GitHub Actions**.

> **Tài liệu liên quan:** [Trang chủ dự án (README)](../README.md) · [Hướng dẫn sử dụng & Tài khoản dùng thử](user-guide.md) · [Đặc tả luồng nghiệp vụ chính](dac-ta-chuc-nang-luong-chinh.md) · [Kiến trúc hệ thống](backend/architecture/SYSTEM_ARCHITECTURE.md)

---

## 1. Yêu cầu môi trường

- **Hệ điều hành:** Ubuntu 22.04+ / Linux (VPS) hoặc Windows 10/11 / macOS (Local)
- **Phần mềm:** Docker ≥ 24.x, Docker Compose v2, Git
- **Tài nguyên tối thiểu:** 4 GB RAM, 2 vCPU, 20 GB ổ cứng trống
- **Cổng mạng mặc định:**
  - `3000` (Frontend – Nginx)
  - `8080` (Backend – Spring Boot API & WebSocket)
  - `3306` (MySQL 8.4)
  - `6379` (Redis 7)
  - `9000` / `9001` (MinIO API & Console)

---

## 2. Triển khai bằng Docker Compose

### Bước 1: Tải mã nguồn
```bash
git clone https://github.com/Tringy7/Networking-social---Discuss.git
cd Networking-social---Discuss
```

### Bước 2: Cấu hình biến môi trường (`.env`)
Tạo tệp `.env` tại thư mục gốc dự án (tham khảo `.env.example` và điền thông tin thực tế, tuyệt đối không commit tệp `.env` lên Git):

```env
# Database (MySQL 8.4)
MYSQL_DATABASE=db_discuss
MYSQL_USER=discuss
MYSQL_PASSWORD=<mat_khau_db_manh>
MYSQL_ROOT_PASSWORD=<mat_khau_root_manh>

# Redis 7
REDIS_PASSWORD=<mat_khau_redis_manh>

# MinIO Object Storage
MINIO_ROOT_USER=<minio_admin>
MINIO_ROOT_PASSWORD=<minio_secret_manh>
MINIO_PUBLIC_BASE_URL=https://discuss-web.duckdns.org/minio/discuss-media

# Frontend & CORS
VITE_API_URL=https://discuss-web.duckdns.org/api
VITE_GOOGLE_CLIENT_ID=<google_oauth_client_id>
VITE_MINIO_ENDPOINT=https://discuss-web.duckdns.org/minio
VITE_MINIO_BUCKET=discuss-media
APP_CORS_ALLOWED_ORIGINS=https://discuss-web.duckdns.org

# JWT, OAuth2 & SMTP (cho Backend)
JWT_SECRET=<chuoi_bi_mat_toi_thieu_32_ky_tu>
MAIL_USERNAME=<smtp_email>
MAIL_PASSWORD=<smtp_app_password>
```

### Bước 3: Khởi chạy toàn bộ 5 dịch vụ
```bash
docker compose up -d --build --remove-orphans
```

### Bước 4: Kiểm tra trạng thái dịch vụ
```bash
docker compose ps
docker compose logs -f backend
```
Khi `discuss-mysql` đạt trạng thái `healthy` và `discuss-backend`, `discuss-frontend` ở trạng thái `Up`, hệ thống đã sẵn sàng truy cập.

---

## 3. Cấu hình Triển khai Tự động (CI/CD trên GitHub Actions)

Pipeline tại `.github/workflows/ci-cd.yml` tự động build, kiểm thử, đóng gói Docker image lên **GitHub Container Registry (GHCR)** và SSH triển khai lên VPS khi có `push` vào nhánh `main`/`master`.

Khai báo các **GitHub Actions Secrets** tại *Settings → Secrets and variables → Actions*:

| Tên Secret | Mô tả |
|---|---|
| `SSH_HOST` | Địa chỉ IP hoặc tên miền của VPS Staging |
| `SSH_PORT` | Cổng SSH (mặc định `22`) |
| `SSH_USER` | Tài khoản SSH trên VPS |
| `SSH_PRIVATE_KEY` | Khóa riêng tư SSH dùng để kết nối VPS |
| `DEPLOY_PATH` | Đường dẫn thư mục dự án trên VPS (chứa `docker-compose.yml` và `.env`) |
| `SONAR_TOKEN` *(tùy chọn)* | Token phân tích tĩnh SonarQube |
| `SONAR_HOST_URL` *(tùy chọn)* | Địa chỉ máy chủ SonarQube |

---

## 4. Vận hành, Sao lưu & Rollback

- **Xem nhật ký vận hành theo dịch vụ:**
  ```bash
  docker compose logs -f --tail=100 backend frontend
  ```
- **Dọn dẹp image cũ sau triển khai:**
  ```bash
  docker image prune -f
  ```
- **Khôi phục phiên bản trước (Rollback):**
  Do toàn bộ dữ liệu được tách riêng tại `./storage/mysql`, `./storage/minio`, `./storage/redis`, khi cần quay về phiên bản ổn định trước đó chỉ cần chạy:
  ```bash
  git checkout <previous_stable_commit_sha>
  docker compose up -d --build
  ```

---

## 5. Chạy kiểm thử cục bộ (Development)

- **Backend (Java 21 + Maven):**
  ```bash
  cd backend
  mvn test
  ```
- **Frontend (Node.js 22 + Vitest):**
  ```bash
  cd frontend
  npm ci
  npm run lint
  npm test
  npm run build
  ```
