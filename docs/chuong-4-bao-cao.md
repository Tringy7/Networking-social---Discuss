# CHƯƠNG 4. THIẾT KẾ HỆ THỐNG

> **Mục tiêu chương:** Đáp ứng tiêu chí **TC2.1** (ít nhất 4 loại sơ đồ thiết kế riêng biệt có tên, chú giải, được dẫn chiếu trong nội dung và **khớp 100% với mã nguồn thực tế** của repository `Networking-social---Discuss`).

---

## 4.1. SƠ ĐỒ NGỮ CẢNH

Hệ thống **DISCUSS** phục vụ 4 nhóm tác nhân chính: **Khách (Guest)**, **Thành viên (Member)**, **Quản trị cộng đồng (Owner/Moderator)** và **Quản trị hệ thống (System Admin)**. Ngoài ra, hệ thống tích hợp với 3 dịch vụ bên ngoài/hạ tầng chuyên biệt: **Google OAuth2** (xác thực đăng nhập nhanh), **SMTP Mail Server** (gửi mã xác minh OTP) và **MinIO Object Storage** (lưu trữ tệp đa phương tiện). Mối quan hệ tổng thể được thể hiện ở **Hình 4.1**.

```mermaid
flowchart LR
    Guest["Khách (Guest)"] -->|Xem công khai, Đăng ký, Đăng nhập| Discuss["Hệ thống DISCUSS\n(Frontend SPA + Backend API)"]
    Member["Thành viên (Member)"] -->|Đăng bài, Bình luận, Vote, Chat 1-1, Báo cáo| Discuss
    Mod["Owner / Moderator"] -->|Duyệt thành viên, Kiểm duyệt nhóm| Discuss
    Admin["System Admin"] -->|Quản trị người dùng, Danh mục, Báo cáo, Audit Log| Discuss

    Discuss -->|Xác thực OAuth2| Google["Google OAuth2"]
    Discuss -->|Gửi email OTP| SMTP["SMTP Mail Server"]
    Discuss -->|Lưu/đọc ảnh profiles, communities, posts| MinIO["MinIO Object Storage"]
```

**Hình 4.1.** Sơ đồ ngữ cảnh của hệ thống mạng xã hội thảo luận DISCUSS

---

## 4.2. KIẾN TRÚC VÀ SƠ ĐỒ THÀNH PHẦN

Hệ thống áp dụng kiến trúc **3 lớp phân tách độc lập** (*Decoupled SPA Architecture*):
- **Tầng giao diện (Frontend):** Xây dựng bằng **React 19 + Vite 8 + Zustand + Tailwind CSS**, tổ chức theo các trang nghiệp vụ (`frontend/src/pages/`), tầng gọi API (`services/`) và quản lý trạng thái (`store/`).
- **Tầng nghiệp vụ (Backend):** Xây dựng bằng **Java 21 LTS + Spring Boot 4.1.1** theo mô hình **Modular Monolith** gồm **9 mô-đun nghiệp vụ** (`auth`, `user`, `community`, `post`, `comment`, `chat`, `notification`, `report`, `admin`). Mỗi mô-đun được phân lớp rõ ràng (`controller → service → repository → entity`).
- **Tầng dữ liệu và lưu trữ:** Gồm **MySQL 8.4** (lưu dữ liệu quan hệ), **Redis 7** (lưu OTP có TTL & rate limit) và **MinIO** (lưu trữ ảnh theo 3 phân vùng `profiles/*`, `communities/*`, `posts/*`).

Cấu trúc các thành phần và kết nối giữa chúng được minh họa tại **Hình 4.2**.

```mermaid
flowchart TB
    subgraph FE["Frontend SPA (React 19 + Vite 8)"]
        Pages["Pages & Components\n(auth, home, community, post, messages, admin)"]
        Store["Zustand Store\n(useAuthStore, useChatStore, useNotificationStore)"]
        Services["API & WebSocket Client\n(services/)"]
        Pages --> Store --> Services
    end

    subgraph BE["Backend API (Spring Boot 4.1.1 / Java 21)"]
        Sec["Spring Security\n(JWT + HttpOnly Cookie + OAuth2 + RBAC)"]
        ModCore["Mô-đun Cốt lõi\n(auth, user, community, post, comment)"]
        ModRT["Mô-đun Thời gian thực & Kiểm duyệt\n(chat, notification, report, admin)"]
        Outbox["Outbox Worker & WebSocket\n(schedule/, config/)"]
        Sec --> ModCore
        Sec --> ModRT
        ModCore --> Outbox
        ModRT --> Outbox
    end

    subgraph DATA["Tầng Dữ liệu & Lưu trữ"]
        MySQL[("MySQL 8.4\n(37 Entities)")]
        Redis[("Redis 7\n(OTP TTL / Rate Limit)")]
        MinIO[("MinIO S3\n(discuss-media)")]
    end

    Services -->|REST JSON / WebSocket| Sec
    ModCore --> MySQL
    ModCore --> Redis
    ModCore --> MinIO
    ModRT --> MySQL
    Outbox --> MySQL
```

**Hình 4.2.** Sơ đồ thành phần của hệ thống DISCUSS

---

## 4.3. THIẾT KẾ DỮ LIỆU

Cơ sở dữ liệu quan hệ được triển khai trên **MySQL 8.4** với **37 lớp thực thể JPA** nằm tại `backend/src/main/java/com/discuss/discuss/entity/`, chia thành 6 nhóm dữ liệu chính:
1. **Người dùng & phiên:** `User`, `UserProfile`, `UserPrivacySettings`, `UserFollow`, `UserBlock`, `AuthSession`, `RefreshToken`, `BanHistory`.
2. **Cộng đồng:** `Category`, `Community`, `CommunityInfo`, `CommunityMember`, `CommunityJoinRequest`, `CommunityNotificationPreference`.
3. **Bài viết & bình luận:** `Post`, `PostContent`, `PostMedia`, `PostVote`, `PostSave`, `Comment`, `CommentAttachment`, `CommentVote`.
4. **Nhắn tin thời gian thực:** `Conversation`, `ConversationMember`, `ChatRequest`, `Message`, `MessageAttachment`, `MessageReaction`.
5. **Thông báo & Outbox:** `Notification`, `UserNotificationPreference`, `OutboxEvent`.
6. **Báo cáo & quản trị:** `PostReport`, `CommentReport`, `CommunityReport`, `ChatMessageReport`, `ReputationSettings`, `AdminActivityLog`.

Mối quan hệ giữa các thực thể cốt lõi được thể hiện trong **Hình 4.3**.

```mermaid
erDiagram
    USER ||--|| USER_PROFILE : has
    USER ||--o{ AUTH_SESSION : opens
    USER ||--o{ REFRESH_TOKEN : owns
    USER ||--o{ COMMUNITY : owns
    USER ||--o{ COMMUNITY_MEMBER : joins
    COMMUNITY ||--o{ COMMUNITY_MEMBER : contains
    CATEGORY ||--o{ COMMUNITY : classifies
    COMMUNITY ||--o{ POST : contains
    USER ||--o{ POST : writes
    POST ||--o{ POST_MEDIA : attaches
    POST ||--o{ POST_VOTE : receives
    POST ||--o{ COMMENT : has
    USER ||--o{ COMMENT : writes
    COMMENT ||--o{ COMMENT : replies_to
    USER ||--o{ CONVERSATION_MEMBER : participates
    CONVERSATION ||--o{ CONVERSATION_MEMBER : includes
    CONVERSATION ||--o{ MESSAGE : stores
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ POST_REPORT : submits
    USER ||--o{ ADMIN_ACTIVITY_LOG : records
```

**Hình 4.3.** Sơ đồ thực thể kết hợp (ERD) các thực thể cốt lõi của hệ thống DISCUSS

---

## 4.4. SƠ ĐỒ TUẦN TỰ CỦA LUỒNG CHÍNH

**Hình 4.4** mô tả luồng tuần tự tiêu biểu của hệ thống: **Thành viên tạo bài viết có đính kèm ảnh và hệ thống đẩy thông báo thời gian thực** thông qua cơ chế **Transactional Outbox** kết hợp **WebSocket**.

```mermaid
sequenceDiagram
    actor Member as Thành viên
    participant FE as Frontend (React)
    participant API as PostController / PostService
    participant MinIO as MinIO (discuss-media)
    participant DB as MySQL 8.4
    participant Worker as Outbox Worker / WebSocket

    Member->>FE: Nhập tiêu đề, Markdown & chọn ảnh
    FE->>API: POST /api/posts (JWT Cookie + Multipart)
    API->>API: Xác thực JWT, quyền thành viên & định dạng ảnh
    API->>MinIO: Lưu ảnh vào posts/*
    MinIO-->>API: Trả về URL ảnh
    API->>DB: BEGIN TX -> Lưu Post, PostContent, PostMedia & OutboxEvent -> COMMIT
    DB-->>API: Lưu thành công
    API-->>FE: 201 Created (PostDTO)
    FE-->>Member: Hiển thị bài viết mới trên bảng tin

    loop Định kỳ (Scheduled Worker)
        Worker->>DB: Đọc OutboxEvent chưa xử lý
        Worker->>DB: Tạo bản ghi Notification & đánh dấu đã xử lý
        Worker-->>FE: Đẩy thông báo realtime qua WebSocket
    end
```

**Hình 4.4.** Sơ đồ tuần tự luồng đăng bài viết kèm media và phát thông báo thời gian thực

---

## 4.5. SƠ ĐỒ TRIỂN KHAI

Hệ thống được container hóa hoàn toàn bằng Docker và điều phối qua tệp `docker-compose.yml` gồm 5 dịch vụ độc lập (`frontend`, `backend`, `mysql`, `redis`, `minio`), thể hiện ở **Hình 4.5**.

```mermaid
flowchart TB
    Browser["Trình duyệt người dùng\n(Web Client)"] -->|HTTP/HTTPS| Frontend["Container: frontend\n(Nginx + React 19 Static Build)"]
    Frontend -->|/api & /ws| Backend["Container: backend\n(Java 21 + Spring Boot 4.1.1)"]

    subgraph DockerNet["Docker Network (docker-compose.yml)"]
        Frontend
        Backend
        MySQL["Container: mysql\n(mysql:8.4)"]
        Redis["Container: redis\n(redis:7-alpine)"]
        MinIO["Container: minio\n(cgr.dev/chainguard/minio:latest)"]
    end

    Backend -->|JDBC| MySQL
    Backend -->|TCP| Redis
    Backend -->|S3 API| MinIO
```

**Hình 4.5.** Sơ đồ triển khai hệ thống DISCUSS trên môi trường Docker / Staging

---

## 4.6. QUYẾT ĐỊNH THIẾT KẾ VÀ ĐÁNH ĐỔI

**Bảng 4.1. Các quyết định kiến trúc chính và đánh đổi chấp nhận**

| Quyết định thiết kế | Phương án đã cân nhắc | Lý do lựa chọn | Đánh đổi chấp nhận |
| :--- | :--- | :--- | :--- |
| **Modular Monolith** (1 ứng dụng Spring Boot chia 9 mô-đun rõ ràng) | Microservices tách từng dịch vụ | Quy mô nhóm nhỏ, thời gian 14 tuần; dễ phát triển, debug, kiểm thử tích hợp và triển khai bằng 1 `docker-compose.yml`. | Không thể scale độc lập từng mô-đun (ví dụ tách riêng Chat) khi tải rất lớn. |
| **Transactional Outbox Pattern** cho thông báo | Gửi trực tiếp WebSocket ngay trong request HTTP | Đảm bảo nhất quán dữ liệu giữa hành động nghiệp vụ và thông báo trong cùng 1 transaction MySQL, không làm chậm API chính. | Thông báo có độ trễ rất nhỏ theo chu kỳ quét của Scheduled Worker. |
| **JWT Stateless + Refresh Token Rotation trong `HttpOnly` Cookie** | Lưu JWT trong `localStorage` hoặc Session RAM | Chống đánh cắp token qua XSS (`HttpOnly`), vẫn hỗ trợ thu hồi phiên đa thiết bị (`AuthSession`, `RefreshToken`). | Cấu hình CORS và thuộc tính `SameSite`/`Secure` phức tạp hơn khi chạy khác domain. |
| **Lưu media trên MinIO S3-compatible** (phân vùng `profiles/*`, `communities/*`, `posts/*`) | Lưu tệp trực tiếp trên ổ đĩa server Backend hoặc BLOB trong MySQL | Tách biệt lưu trữ tệp khỏi CSDL quan hệ, dễ mở rộng và tương thích chuẩn Amazon S3 khi chuyển lên cloud. | Cần vận hành thêm 1 container MinIO và cấu hình Bucket Policy chính xác. |

---

## 4.7. ĐỐI CHIẾU THIẾT KẾ VỚI MÃ NGUỒN

**Bảng 4.2. Ma trận đối chiếu sơ đồ thiết kế với mã nguồn thực tế**

| Sơ đồ thiết kế | Vị trí tương ứng trong mã nguồn |
| :--- | :--- |
| Sơ đồ ngữ cảnh (**Hình 4.1**) | `backend/src/main/resources/application.properties` (Google OAuth2, Mail, MinIO), `frontend/src/routes/` |
| Sơ đồ thành phần (**Hình 4.2**) | `frontend/src/{pages,components,services,store}` và `backend/src/main/java/com/discuss/discuss/controller/{admin,auth,chat,comment,community,notification,post,report,user}` |
| Sơ đồ thực thể kết hợp ERD (**Hình 4.3**) | `backend/src/main/java/com/discuss/discuss/entity/` (37 lớp `@Entity`) |
| Sơ đồ tuần tự (**Hình 4.4**) | `backend/src/main/java/com/discuss/discuss/controller/post/`, `service/post/`, `service/media/`, `entity/OutboxEvent.java`, `schedule/` |
| Sơ đồ triển khai (**Hình 4.5**) | `docker-compose.yml`, `backend/Dockerfile`, `frontend/Dockerfile`, `frontend/nginx.conf` |
