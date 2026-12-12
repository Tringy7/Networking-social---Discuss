# Kiến trúc backend

Request đi qua security filter trước controller. Controller ánh xạ HTTP, giải mã JSON/multipart và gọi validation; service xác định actor từ phiên, kiểm tra quyền và điều phối transaction. Repository đọc/ghi JPA, mapper chuyển entity thành DTO. Các package theo tầng chứa nhóm miền, không phải mỗi nhóm là một ứng dụng độc lập.

```mermaid
flowchart TD
    H[HTTP request] --> SEC[Security: JWT và phiên]
    SEC --> C[Controller: binding và validation]
    C --> S[Service: actor, quyền, transaction]
    S --> P[Support và Authorization theo miền]
    S --> R[Repository và EntityManager]
    R --> DB[(MySQL)]
    S --> M[Mapper DTO]
    M --> C
    S --> E[NotificationEvents: ghi outbox]
    E --> DB
```

Luồng ghi bài/bình luận gọi trực tiếp service COMMUNITY để áp quyền và NotificationEvents để ghi event. Đây là lời gọi trong tiến trình; không có HTTP giữa những module này. Chat dùng ChatChangePublisher để báo thay đổi sau commit; không chuyển tin chat qua notification outbox hiện hành.

Transaction đặt ở service. Một số luồng dùng khóa pessimistic để tuần tự hóa vote, review hoặc xử lý event; chat có thao tác READ_COMMITTED. Không mặc định tất cả method đều có cùng isolation hoặc khóa. Media dùng callback bù trừ vì MinIO không cùng transaction MySQL.

Lỗi nghiệp vụ được chuyển thành phản hồi qua exception handler. Security có entry point/access denied handler riêng. Validation DTO không thay thế kiểm tra quyền sở hữu hay trạng thái dữ liệu.

Các quyết định trên được suy ra từ cấu trúc mã và cách gọi; repository không cung cấp ADR giải thích đầy đủ lý do lịch sử. Lợi ích hiện thấy là tái sử dụng quyền và ranh giới transaction rõ; chi phí là phụ thuộc trực tiếp giữa miền và khó tách dịch vụ nếu chưa thiết kế lại.

Xem [dữ liệu](../DATABASE_DESIGN.md), [bảo mật](../SECURITY_DESIGN.md), [lỗi](../ERROR_HANDLING.md), [module](../README.md).
