# Kiến trúc hệ thống

DISCUSS là React SPA và một backend Spring Boot triển khai các miền nghiệp vụ chung trong một ứng dụng. Đây là monolith có phân chia trách nhiệm theo miền, chưa phải các microservice triển khai độc lập. Backend dùng Java 21, Spring Boot 4.1.1, JPA/Hibernate; frontend kết hợp JSX/TSX, React 19, Vite, React Router, Zustand, Tailwind và các thành phần shadcn/Base UI.

```mermaid
flowchart LR
    UI[React SPA] -->|REST JSON và multipart| API[Spring Security và MVC]
    UI <-->|WebSocket chat và notification| WS[WebSocket handlers]
    API --> S[Service nghiệp vụ]
    WS --> S
    S -->|JPA| DB[(MySQL)]
    S -->|OTP| R[(Redis)]
    S -->|Ảnh video attachment| M[(MinIO)]
    S -->|Email OTP| E[SMTP]
    S -->|Cùng transaction| O[Outbox trong MySQL]
    O --> W[Notification worker]
    W --> DB
    W -->|Sự kiện sau commit| WS
```

MySQL giữ dữ liệu nghiệp vụ, phiên và outbox; Redis hỗ trợ OTP, không thay thế kho dữ liệu chính. MinIO giữ byte media trong khi MySQL giữ metadata. Email phục vụ xác minh và khôi phục tài khoản. Google sign-in có provider riêng; không suy ra mọi nhà cung cấp social đều đã tích hợp.

REST cung cấp dữ liệu bền vững. WebSocket notification báo thay đổi để UI gọi REST; chat còn nhận lệnh gửi văn bản và trả xác nhận. Mất socket không xóa tin đã commit. Subscription nằm trong bộ nhớ tiến trình; triển khai nhiều instance cần thêm đường truyền sự kiện giữa instance, chưa có bằng chứng broker phân tán cho luồng này.

Token trong cookie được kiểm tra qua Spring Security và trạng thái phiên; quyền owner/moderator/membership được kiểm tra tiếp ở nghiệp vụ. Giao diện chỉ phản ánh quyền, không quyết định quyền truy cập dữ liệu.

Đọc tiếp [backend](BACKEND_ARCHITECTURE.md), [dòng dữ liệu](DATA_FLOW.md), [frontend](../../frontend/architecture/FRONTEND_ARCHITECTURE.md) và [realtime](../../integration/REALTIME_COMMUNICATION.md).
