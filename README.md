# DISCUSS — Mạng xã hội thảo luận theo cộng đồng

[![React](https://img.shields.io/badge/React-19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge)](https://openjdk.org/projects/jdk/21/)
[![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white)](https://redis.io/)

**DISCUSS** là ứng dụng web giúp người dùng kết nối theo chủ đề, xây dựng cộng đồng, chia sẻ bài viết và trao đổi qua bình luận. Dự án gồm frontend React và backend Spring Boot, kết hợp REST API, WebSocket, phân quyền cộng đồng và quản lý đăng nhập trên nhiều thiết bị.

[Repository](https://github.com/Tringy7/Networking-social---Discuss) · [Staging](https://discuss-web.duckdns.org/) · [Hướng dẫn triển khai](docs/self-hosting.md) · [Hướng dẫn sử dụng](docs/user-guide.md) · [CI/CD](.github/workflows/ci-cd.yml) · [Tài liệu kỹ thuật](docs/README.md) · [Kiểm thử](#kiểm-thử)

## Chức năng chính

| Nhóm | Chức năng |
| --- | --- |
| Tài khoản | Đăng ký, xác minh email bằng OTP, đăng nhập local/Google, đổi và khôi phục mật khẩu |
| Hồ sơ cá nhân | Cập nhật thông tin, quyền riêng tư, ảnh đại diện và ảnh bìa |
| Cộng đồng | Khám phá, tìm kiếm, tạo cộng đồng, tham gia/rời; gửi và duyệt yêu cầu tham gia cộng đồng riêng tư |
| Quản lý cộng đồng | Chỉnh sửa nội quy, quản lý thành viên, bổ nhiệm moderator và chuyển quyền chủ |
| Bài viết | Tạo/sửa/xóa mềm/khôi phục bài, Markdown, media, ghim, bình chọn, lưu bài và bảng tin Trending |
| Bình luận | Bình luận, trả lời theo luồng, đính kèm ảnh và bình chọn |
| Báo cáo | Báo cáo bài viết, bình luận, cộng đồng hoặc tin nhắn; owner/moderator/admin xử lý theo quyền |
| Thông báo | Danh sách, bộ đếm chưa đọc, đánh dấu đã đọc; transactional outbox và tín hiệu WebSocket |
| Chat | Hội thoại riêng 1–1, văn bản qua WebSocket, tệp qua REST, trạng thái đọc, reaction, chặn và thu hồi tin |
| Uy tín | Tổng hợp điểm từ vote hợp lệ, phân hạng và cấu hình ngưỡng uy tín |
| Quản trị | Thống kê, quản lý người dùng/cộng đồng/bài viết/danh mục/báo cáo và nhật ký hoạt động |
| Bảo mật | Cookie HttpOnly, refresh token rotation, xem và đăng xuất từng thiết bị |
| Giao diện | Hỗ trợ sáng/tối, trình xem ảnh và bố cục phù hợp nhiều kích thước màn hình |

> **Phạm vi hiện tại:** các chức năng trên đã có mã triển khai trong nhánh này. Trạng thái và giới hạn từng module được ghi trong [tài liệu kỹ thuật](docs/README.md); kết quả kiểm thử cần đối chiếu với lần chạy thực tế.

## Công nghệ sử dụng

| Thành phần | Công nghệ |
| --- | --- |
| Frontend | React 19, TypeScript/JavaScript, Vite 8, React Router, Zustand |
| Giao diện | Tailwind CSS 4, shadcn/ui, Base UI, Lucide React, Framer Motion |
| Backend | Java 21, Spring Boot 4.1.1, Spring Security |
| Dữ liệu | MySQL, Spring Data JPA / Hibernate |
| Xác thực | JWT, cookie HttpOnly, Google Sign-In, OTP qua email |
| Hạ tầng | Redis, MinIO, SMTP |
| Realtime và xử lý sự kiện | Spring WebSocket, transactional outbox, worker thông báo sau commit và lịch recovery |
| Kiểm thử | JUnit, Mockito, Testcontainers, JaCoCo; Vitest, Testing Library, Playwright |
| Công cụ | Maven Wrapper, npm, Docker Compose |

## Kiến trúc và cấu trúc thư mục

```mermaid
flowchart LR
    UI[React SPA] -->|REST JSON và multipart| API[Spring Boot API]
    UI <-->|WebSocket chat và notification| WS[WebSocket handlers]
    API --> S[Service nghiệp vụ]
    WS --> S
    S --> DB[(MySQL: dữ liệu, phiên và outbox)]
    S --> R[(Redis: OTP và token xác minh)]
    S --> M[(MinIO: media và attachment)]
    S --> E[SMTP: email xác minh]
    DB --> W[Notification outbox worker]
    W -->|Sau commit| WS
```

Backend là một ứng dụng Spring Boot phân chia trách nhiệm theo miền nghiệp vụ. REST cung cấp dữ liệu bền vững; WebSocket hỗ trợ gửi văn bản chat và báo thay đổi để giao diện đồng bộ. Sự kiện thông báo được lưu cùng transaction với dữ liệu nghiệp vụ trước khi worker xử lý. Xem [kiến trúc hệ thống](docs/backend/architecture/SYSTEM_ARCHITECTURE.md) và [dòng dữ liệu](docs/backend/architecture/DATA_FLOW.md).

```text
.
├── backend/
│   ├── src/main/java/com/discuss/discuss/
│   │   ├── config/         # Cấu hình bảo mật và hạ tầng
│   │   ├── controller/     # REST API
│   │   ├── service/        # Xử lý nghiệp vụ
│   │   ├── repository/     # Truy vấn dữ liệu
│   │   ├── entity/         # Mô hình database
│   │   ├── dto/            # Request / response
│   │   └── exception/      # Xử lý lỗi
│   ├── src/main/resources/application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/     # Thành phần giao diện
│   │   ├── pages/          # Các trang chức năng
│   │   ├── layouts/        # Bố cục dùng chung
│   │   ├── routes/         # Điều hướng
│   │   ├── services/       # Gọi API
│   │   └── store/          # Quản lý trạng thái
│   └── package.json
├── docs/
│   ├── backend/            # Kiến trúc, dữ liệu, bảo mật và module backend
│   ├── frontend/           # Component, state và module frontend
│   ├── integration/        # Hợp đồng API, realtime, luồng xuyên module
│   └── utils/              # Quy ước phát triển
├── data/                   # SQL dữ liệu mẫu
├── tools/                  # Runner và công cụ tổng hợp kiểm thử
├── storage/                # Dữ liệu local và báo cáo sinh tự động
├── docker-compose.yml
├── .env.example
└── README.md
```

## Tài liệu kỹ thuật

Bắt đầu tại [docs/README.md](docs/README.md). Tài liệu giải thích trách nhiệm, cách triển khai và tương tác giữa các thành phần, kèm sơ đồ kiến trúc, sequence, dòng dữ liệu và mô hình quan hệ.

| Nội dung | Tài liệu |
| --- | --- |
| Kiến trúc toàn hệ thống | [System Architecture](docs/backend/architecture/SYSTEM_ARCHITECTURE.md) |
| Backend và ranh giới xử lý | [Backend Architecture](docs/backend/architecture/BACKEND_ARCHITECTURE.md), [Data Flow](docs/backend/architecture/DATA_FLOW.md) |
| Dữ liệu, bảo mật và lỗi | [Database](docs/backend/DATABASE_DESIGN.md), [Security](docs/backend/SECURITY_DESIGN.md), [Error Handling](docs/backend/ERROR_HANDLING.md) |
| Frontend và routing | [Frontend Architecture](docs/frontend/architecture/FRONTEND_ARCHITECTURE.md) |
| Component và state | [Component Architecture](docs/frontend/architecture/COMPONENT_ARCHITECTURE.md), [State Management](docs/frontend/architecture/STATE_MANAGEMENT.md) |
| Giao diện và quy ước | [UI/UX](docs/frontend/UI_UX_GUIDELINES.md), [Quy ước phát triển](docs/utils/README.md) |
| Hợp đồng HTTP | [API Contract](docs/integration/API_CONTRACT.md) |
| Tương tác giữa module | [Module Interaction](docs/integration/MODULE_INTERACTION.md), [Cross-module Workflows](docs/integration/CROSS_MODULE_WORKFLOWS.md) |
| WebSocket và outbox | [Realtime Communication](docs/integration/REALTIME_COMMUNICATION.md) |
| Kiểm thử | [Backend](docs/backend/TESTING_GUIDELINES.md), [Frontend](docs/frontend/TESTING_GUIDELINES.md) |

### Module và API

Mỗi tài liệu module backend có mục **8. Tích hợp API**, gồm bảng phương thức, endpoint và chức năng. Các tài liệu frontend mô tả page, component, store/hook và service tương ứng.

| Module | Trách nhiệm | Backend và bảng API | Frontend |
| --- | --- | --- | --- |
| AUTH | Xác thực, OTP, token và phiên | [AUTH](docs/backend/modules/AUTH.md) | [AUTH](docs/frontend/modules/AUTH.md) |
| ACCOUNT | Hồ sơ và quyền riêng tư | [ACCOUNT](docs/backend/modules/ACCOUNT.md) | [ACCOUNT](docs/frontend/modules/ACCOUNT.md) |
| COMMUNITY | Cộng đồng, thành viên và quyền quản lý | [COMMUNITY](docs/backend/modules/COMMUNITY.md) | [COMMUNITY](docs/frontend/modules/COMMUNITY.md) |
| POST | Bài viết, bảng tin, Trending, lưu và ghim | [POST](docs/backend/modules/POST.md) | [POST](docs/frontend/modules/POST.md) |
| COMMENT | Bình luận và trả lời theo luồng | [COMMENT](docs/backend/modules/COMMENT.md) | [COMMENT](docs/frontend/modules/COMMENT.md) |
| VOTE | Bình chọn bài viết/bình luận | [VOTE](docs/backend/modules/VOTE.md) | Trong POST/COMMENT |
| REPORT | Báo cáo và quyết định kiểm duyệt | [REPORT](docs/backend/modules/REPORT.md) | Trong các luồng báo cáo, COMMUNITY và ADMIN |
| NOTIFICATION | Thông báo, outbox và đồng bộ realtime | [NOTIFICATION](docs/backend/modules/NOTIFICATION.md) | [NOTIFICATION](docs/frontend/modules/NOTIFICATION.md) |
| CHAT | Hội thoại 1–1, tin nhắn và attachment | [CHAT](docs/backend/modules/CHAT.md) | [CHAT](docs/frontend/modules/CHAT.md) |
| SEARCH | Tìm người dùng, bài viết và cộng đồng | [SEARCH](docs/backend/modules/SEARCH.md) | [SEARCH](docs/frontend/modules/SEARCH.md) |
| REPUTATION | Tổng hợp điểm và ngưỡng hạng uy tín | [REPUTATION](docs/backend/modules/REPUTATION.md) | Trong ACCOUNT và ADMIN |
| ADMIN | Quản trị toàn hệ thống | [ADMIN](docs/backend/modules/ADMIN.md) | [ADMIN](docs/frontend/modules/ADMIN.md) |
| MEDIA | Xử lý ảnh/video và lưu object | [MEDIA](docs/backend/modules/MEDIA.md) | Trong các form upload và chat |
| AUDIT_LOG | Nhật ký thao tác quản trị/kiểm duyệt | [AUDIT_LOG](docs/backend/modules/AUDIT_LOG.md) | Trong ADMIN |

## Cài đặt và chạy dự án

### 1. Yêu cầu

- **JDK 21**.
- **Node.js** tương thích Vite: nhánh 20 từ `20.19`, hoặc `22.12` trở lên.
- **MySQL**, **Redis**, **MinIO** và tài khoản **SMTP**.
- **Docker Compose** nếu chạy MinIO bằng cấu hình có sẵn.
- Thông tin **Google OAuth** nếu sử dụng đăng nhập Google.

Dự án có Maven Wrapper nên không bắt buộc cài Maven riêng.

### 2. Clone repository

```bash
git clone https://github.com/Tringy7/Networking-social---Discuss.git
cd Networking-social---Discuss
```

Chọn nhánh phát triển phù hợp nếu các tính năng chưa được merge vào `main`.

### 3. Khởi chạy nhanh bằng Docker Compose (Khuyên dùng)

`docker-compose.yml` đã đóng gói đầy đủ **5 dịch vụ** (`frontend`, `backend`, `mysql`, `redis`, `minio`). Tạo tệp `.env` ở thư mục gốc theo `.env.example`, sau đó chạy:

```bash
docker compose up -d --build
```

Xem hướng dẫn cấu hình chi tiết, biến môi trường, CI/CD và Rollback tại [docs/self-hosting.md](docs/self-hosting.md).

Nếu muốn chạy riêng lẻ ở chế độ phát triển (Local Dev), chỉ cần khởi động các dịch vụ hạ tầng:

```bash
docker compose up -d mysql redis minio
```

### 4. Cấu hình môi trường

Tạo **`backend/.env`**:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/discuss?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=your_database_user
DB_PASSWORD=your_database_password

JWT_SECRET=your_base64_encoded_random_secret

MAIL_HOST=smtp.example.com
MAIL_PORT=587
MAIL_USERNAME=your_smtp_username
MAIL_PASSWORD=your_smtp_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=your_minio_access_key
MINIO_SECRET_KEY=your_minio_secret_key
MINIO_BUCKET=discuss-media
```

`JWT_SECRET` phải là chuỗi Base64 của ít nhất 32 byte ngẫu nhiên. Thay toàn bộ giá trị mẫu bằng cấu hình thực tế. Backend đọc `.env` theo thư mục làm việc, vì vậy chạy BE từ `backend/`.

Tạo **`frontend/.env`**:

```dotenv
VITE_API_URL=http://localhost:8080
VITE_GOOGLE_CLIENT_ID=your_google_client_id
```

Client ID Google ở FE và BE phải khớp. Không đặt mật khẩu hoặc client secret vào biến `VITE_*` vì các biến này xuất hiện trong bundle frontend. Không commit `.env`.

### 5. Chạy backend

Mở terminal thứ nhất:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Trên macOS/Linux, dùng `./mvnw spring-boot:run`.

### 6. Chạy frontend

Mở terminal thứ hai từ gốc repository:

```bash
cd frontend
npm ci
npm run dev
```

| Dịch vụ | Địa chỉ local |
| --- | --- |
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| MinIO API | http://localhost:9000 |
| MinIO Console | http://localhost:9001 |

Dùng thống nhất `localhost`. CORS hiện cho phép frontend tại `http://localhost:5173`; đổi domain/port cần cập nhật `SecurityConfiguration`. Cookie mặc định có `Secure=true`: nếu trình duyệt không nhận cookie qua HTTP local, ghi đè `APP_COOKIE_SECURE=false` cho môi trường local; khi triển khai HTTPS giữ `true`.

## Hướng dẫn sử dụng

1. **Tạo tài khoản:** đăng ký, nhận OTP qua email và xác minh trước khi đăng nhập bằng username/mật khẩu.
2. **Tham gia thảo luận:** khám phá cộng đồng tại `/explore`, mở hoặc tạo cộng đồng, đăng bài và bình luận theo quyền.
3. **Lưu nội dung:** bình chọn, lưu bài và xem lại tại `/saved`.
4. **Quản lý cộng đồng:** chủ cộng đồng mở cài đặt để chỉnh nội quy, quản lý thành viên và chuyển quyền.
5. **Báo cáo vi phạm:** chọn báo cáo ở bài viết, bình luận, trang cộng đồng hoặc tin nhắn; bổ sung mô tả nếu chọn lý do khác.
6. **Thông báo và chat:** xem `/notifications`, mở `/messages` để trao đổi riêng hoặc quản lý trạng thái đọc/chặn người dùng.
7. **Quản trị:** tài khoản ADMIN truy cập khu quản trị để quản lý dữ liệu, xử lý báo cáo và tra cứu nhật ký.
8. **Quản lý thiết bị:** mở **Cài đặt → Tài khoản & Bảo mật** (`/settings/account`) để xem và đăng xuất từng phiên.

Cộng đồng công khai cho phép người đã đăng nhập bình luận dù chưa tham gia, miễn không bị ban. Cộng đồng riêng tư yêu cầu thành viên hợp lệ; thao tác tham gia tạo yêu cầu chờ owner/moderator duyệt trước khi có quyền thành viên.

Mỗi lần đăng nhập tạo phiên riêng cho thiết bị/trình duyệt. Refresh giữ nguyên phiên đó; đăng xuất một phiên không ảnh hưởng các phiên khác. Đổi/reset mật khẩu thu hồi toàn bộ phiên của tài khoản.

## Build

**Backend**, từ `backend/`:

```powershell
.\mvnw.cmd package
```

**Frontend**, từ `frontend/`:

```bash
npm run build
npm run preview
```

Frontend build vào `frontend/dist/`. Chi tiết lệnh frontend tại [frontend/README.md](frontend/README.md).

## Kiểm thử

Test được chia thành unit, integration và E2E cho backend; frontend có unit, integration và browser E2E. Hướng dẫn chi tiết về cấu trúc, phạm vi, môi trường, lệnh chạy và báo cáo nằm ở [kiểm thử backend](docs/backend/TESTING_GUIDELINES.md) và [kiểm thử frontend](docs/frontend/TESTING_GUIDELINES.md).

| Phạm vi | Thư mục chạy | Lệnh |
| --- | --- | --- |
| Backend unit | `backend` | ` .\mvnw.cmd test` |
| Backend integration | `backend` | ` .\mvnw.cmd verify -Pintegration` |
| Backend E2E | `backend` | ` .\mvnw.cmd verify -Pe2e` |
| Tất cả tầng backend, coverage mới | `backend` | ` .\mvnw.cmd clean verify -Pall-tests` |
| Frontend unit | `frontend` | `npm run test:unit` |
| Frontend integration | `frontend` | `npm run test:integration` |
| Frontend unit + integration | `frontend` | `npm test` |
| Frontend coverage | `frontend` | `npm run test:coverage` |
| Frontend browser E2E | `frontend` | `npm run test:e2e` |
| Toàn bộ frontend | `frontend` | `npm run test:all` |
| Lint frontend | `frontend` | `npm run lint` |
| Backend + frontend và tổng hợp báo cáo | repository root | `powershell -ExecutionPolicy Bypass -File tools/run-tests.ps1 -Level all` |

Runner ở root nhận các mức `unit`, `integration`, `e2e` và `all`; runner chạy tầng tương ứng cho cả hai ứng dụng rồi tổng hợp kết quả vào `storage/testing/`. Integration và E2E cần hạ tầng của test harness; backend workflow cần Docker và image MinIO phù hợp, browser E2E cần Chromium (`npx playwright install chromium`). Trên PowerShell có thể dùng `npm.cmd`/`npx.cmd` nếu chính sách chặn script launcher. Mã test hoặc báo cáo cũ không chứng minh lần chạy hiện tại đã thành công.
## Lưu ý

- Backend dùng `ddl-auto=update` trong môi trường phát triển và có dữ liệu khởi tạo danh mục/cộng đồng. Kiểm tra cấu hình trước khi dùng database thật.
- MinIO phải kết nối được khi BE khởi động; SMTP và Redis cần cho các luồng OTP.
- Các token cũ không có thông tin phiên hợp lệ cần đăng nhập lại sau khi cập nhật bảo mật.
- Khi triển khai, cấu hình HTTPS, cookie, CORS, secret và migration phù hợp; compose hiện chưa đóng gói toàn hệ thống.

## Hướng phát triển

Các mục dưới đây là định hướng tiếp theo, chưa phải cam kết đã triển khai:

- [ ] Chuẩn hóa migration database và cấu hình triển khai toàn hệ thống.
- [ ] Bổ sung truyền sự kiện realtime giữa nhiều instance backend.
- [ ] Đánh giá hiệu năng truy vấn feed, tìm kiếm và tổng hợp reputation khi dữ liệu tăng.
- [ ] Mở rộng cá nhân hóa bảng tin; tab `for-you` hiện chưa có mô hình học máy.
- [ ] Tiếp tục mở rộng kiểm thử các luồng quyền, đồng thời, retry và reconnect.

## Tác giả

**Nguyễn Hữu Trí** — [GitHub](https://github.com/Tringy7).
