# 4.2. KIẾN TRÚC VÀ SƠ ĐỒ THÀNH PHẦN

Hệ thống **DISCUSS** được thiết kế theo kiến trúc **3 lớp phân tách độc lập (*Decoupled SPA Architecture*)**, gồm tầng giao diện **React 19**, tầng dịch vụ nghiệp vụ **Spring Boot 4.1.1** theo mô hình **Modular Monolith** và tầng dữ liệu kết hợp **MySQL 8.4**, **Redis 7** cùng **MinIO Object Storage**. Kiến trúc tổng thể được trình bày tại **Hình 4.2a** và cấu trúc chi tiết 9 mô-đun bên trong dịch vụ Backend được minh họa tại **Hình 4.2b**.

### 4.2.1. Kiến trúc tổng thể 3 lớp

```mermaid
flowchart TB
    subgraph FE["1. Tầng Giao diện — Frontend SPA (React 19 + Vite 8)"]
        UI["Pages & Components (14 miền chức năng)"]
        Store["Zustand Global Store\n(useAuthStore, useChatStore, useNotificationStore)"]
        Client["API & WebSocket Client (services/)"]
        UI --> Store --> Client
    end

    subgraph BE["2. Tầng Nghiệp vụ — Backend API (Java 21 + Spring Boot 4.1.1)"]
        Sec["Spring Security\n(JWT Stateless + HttpOnly Cookie + Google OAuth2 + RBAC)"]
        App["9 Mô-đun Nghiệp vụ\n(auth, user, community, post, comment,\nchat, notification, report, admin)"]
        RT["Transactional Outbox Worker & Spring WebSocket"]
        Sec --> App --> RT
    end

    subgraph DATA["3. Tầng Dữ liệu và Hạ tầng Lưu trữ"]
        MySQL[("MySQL 8.4\n(38 bảng 3NF)")]
        Redis[("Redis 7\n(OTP TTL / Rate Limit)")]
        MinIO[("MinIO S3\n(discuss-media)")]
    end

    Client <-->|RESTful JSON / WebSocket| Sec
    App --> MySQL
    App --> Redis
    App --> MinIO
    RT --> MySQL
    RT -.->|Đẩy sự kiện Realtime| Client
```

**Hình 4.2a.** Sơ đồ kiến trúc tổng thể 3 lớp của hệ thống DISCUSS

---

### 4.2.2. Sơ đồ chi tiết các mô-đun nghiệp vụ Backend

```mermaid
flowchart TB
    Req["HTTP Request / WebSocket Frame"] --> Sec["Spring Security Filter Chain\n(JWT + OAuth2 + RBAC)"]

    subgraph Core["Nhóm Mô-đun Cốt lõi"]
        Auth["auth\n(AuthController → Service → Repo)"]
        User["user\n(UserController, Follow, Setting)"]
        Comm["community\n(Community, Member, JoinRequest)"]
        Post["post\n(PostController, QueryService)"]
        Cmt["comment\n(CommentController → Service → Repo)"]
    end

    subgraph RealtimeAdmin["Nhóm Thời gian thực & Kiểm duyệt"]
        Chat["chat\n(ChatMessageController, ChatUpdates)"]
        Notif["notification\n(NotificationController → Service)"]
        Report["report\n(Post/Comment/Community/Chat Report)"]
        Admin["admin\n(Dashboard, Reputation, AuditLog)"]
    end

    Outbox["Transactional Outbox Worker (schedule/)\n& Spring WebSocket Broker (config/)"]
    Err["GlobalExceptionHandler (exception/)"]

    Sec --> Auth & User & Comm & Post & Cmt
    Sec --> Chat & Notif & Report & Admin
    Comm & Post & Cmt & Chat & Report --> Outbox
    Auth & User & Comm & Post & Cmt & Chat & Notif & Report & Admin -.-> Err
```

**Hình 4.2b.** Sơ đồ tổ chức chi tiết 9 mô-đun nghiệp vụ và phân lớp Backend

---

### Phân tích kiến trúc các thành phần

Ở **tầng giao diện** (**Hình 4.2a**), ứng dụng đơn trang (*SPA*) được xây dựng bằng **React 19** và đóng gói qua **Vite 8**. Các màn hình nghiệp vụ (`frontend/src/pages/`) tương tác với kho trạng thái toàn cục **Zustand** (`useAuthStore`, `useChatStore`, `useNotificationStore`) để đồng bộ dữ liệu phiên đăng nhập, hội thoại và thông báo mà không gây kết xuất thừa. Toàn bộ giao tiếp với máy chủ được gom tập trung tại tầng `services/` thông qua chuẩn RESTful JSON và kết nối WebSocket.

Ở **tầng nghiệp vụ** (**Hình 4.2b**), dịch vụ Backend (**Java 21 LTS + Spring Boot 4.1.1**) áp dụng kiến trúc **Modular Monolith** nhằm cân bằng giữa tính rõ ràng của mô-đun và sự gọn nhẹ khi triển khai. Mọi yêu cầu đi vào đều phải vượt qua lớp **Spring Security** để kiểm tra JWT trong `HttpOnly` Cookie, xác thực Google OAuth2 và đối chiếu quyền hạn theo vai trò (RBAC). Bên trong, mã nguồn được tổ chức thành **9 mô-đun nghiệp vụ độc lập** (`auth`, `user`, `community`, `post`, `comment`, `chat`, `notification`, `report`, `admin`); mỗi mô-đun tuân thủ chặt chẽ cấu trúc phân lớp `Controller → Service → Repository` kết hợp `DTO/Mapper` và xử lý ngoại lệ tập trung (`GlobalExceptionHandler`). Các sự kiện cần phản hồi tức thời được ghi vào bảng `outbox_events` trong cùng giao dịch cơ sở dữ liệu, sau đó **Outbox Worker** định kỳ đọc và đẩy tín hiệu về Client qua **Spring WebSocket**.

Ở **tầng dữ liệu và lưu trữ**, hệ thống tách biệt rõ vai trò của ba thành phần hạ tầng: **MySQL 8.4** đảm nhiệm lưu trữ bền vững và toàn vẹn giao dịch cho 38 bảng dữ liệu quan hệ; **Redis 7** lưu trữ tạm mã OTP xác minh email với cơ chế tự hết hạn (TTL 5 phút) và giới hạn tần suất gửi; còn **MinIO Object Storage** chịu trách nhiệm lưu trữ tập trung tệp hình ảnh và đính kèm theo ba phân vùng riêng biệt (`profiles/*`, `communities/*`, `posts/*`) trong bucket `discuss-media`, giúp giảm tải hoàn toàn cho cơ sở dữ liệu quan hệ.
