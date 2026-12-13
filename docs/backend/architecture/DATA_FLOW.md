# Dòng dữ liệu và tính nhất quán

## Ghi đồng bộ

Page/component → action store hoặc hook → API service → API client → security/controller → service → repository → MySQL. Response DTO quay lại service frontend để chuẩn hóa ID/field, rồi state thay đổi và component render lại. Không truyền JPA entity trực tiếp như hợp đồng UI.

## Tác vụ sau commit

```mermaid
sequenceDiagram
    participant UI as Frontend
    participant S as Service nghiệp vụ
    participant DB as MySQL
    participant W as Outbox worker
    participant WS as Notification socket
    UI->>S: Tạo bài hoặc bình luận
    S->>DB: Lưu dữ liệu và OutboxEvent cùng transaction
    DB-->>S: Commit
    S-->>UI: Response DTO
    W->>DB: Khóa event đến hạn
    W->>DB: Tạo Notification và hoàn tất event
    DB-->>W: Commit
    W-->>WS: Sự kiện thay đổi sau commit
    WS-->>UI: notification.created
    UI->>S: REST lấy dữ liệu thông báo
```

Notification có độ trễ so với thao tác gốc, do worker và retry. Rollback nghiệp vụ không để lại event đã commit. Worker có khóa và ràng buộc unique để bảo vệ dữ liệu nhưng không nên quảng bá toàn bộ hệ thống là exactly-once. Socket không lưu hàng đợi phát lại cho từng client.

## Các trường hợp khác

Reputation được tổng hợp lúc đọc, không phải một bản sao điểm cập nhật qua outbox. Feed lọc quyền và xếp hạng ở SQL trước phân trang. Media có hai kho: object có thể cần dọn bù trừ khi transaction thất bại. Frontend phải bỏ phản hồi cũ sau logout/chuyển user; apiClient và notification store có epoch/revision cho mục đích này.

Xem [tương tác module](../../integration/MODULE_INTERACTION.md) và [quy trình xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).
