# Tương tác giữa các module

| Bên khởi tạo | Bên nhận | Dữ liệu/trách nhiệm | Cách giao tiếp |
| --- | --- | --- | --- |
| AUTH | ACCOUNT | Tài khoản, chủ thể phiên | Service/repository trong tiến trình |
| POST/COMMENT | COMMUNITY | Trạng thái cộng đồng, membership, quyền | Gọi authorization/support trực tiếp |
| POST/COMMENT/REPORT/COMMUNITY | NOTIFICATION | Actor, target và loại sự kiện | Ghi OutboxEvent cùng transaction |
| Notification worker | Người nhận | Quyền đọc, membership, tùy chọn nhận | Truy vấn dữ liệu rồi lưu Notification |
| VOTE | REPUTATION | Vote hợp lệ theo tác giả | Reputation đếm khi đọc, không gọi worker cộng điểm |
| ACCOUNT | REPUTATION | userId → score/rank/badge | Gọi service khi dựng DTO |
| CHAT | MEDIA | Byte và metadata attachment | Service và MinIO |
| REPORT | CHAT | Bằng chứng tin nhắn | ChatReportEvidenceService |
| ADMIN/REPORT review | AUDIT_LOG | Actor, quyết định và mục tiêu | Cùng transaction tại điểm có gọi log |
| Frontend notification/chat | Backend | Dữ liệu và tín hiệu thay đổi | REST kết hợp WebSocket |

```mermaid
flowchart LR
    P[POST và COMMENT] -->|Kiểm tra quyền| C[COMMUNITY]
    P -->|Ghi event| O[Outbox]
    C -->|Sự kiện thành viên| O
    R[REPORT] -->|Quyết định| A[AUDIT_LOG]
    R --> O
    O --> N[NOTIFICATION]
    V[VOTE lưu dữ liệu] --> D[(Vote repositories)]
    U[ACCOUNT đọc hồ sơ] --> REP[REPUTATION tổng hợp]
    REP --> D
    CHAT[CHAT] --> M[MEDIA]
    R -->|Bằng chứng| CHAT
```

Mũi tên mô tả dữ liệu/lời gọi, không biểu thị các dịch vụ độc lập. Quyền sở hữu dữ liệu vẫn ở miền nghiệp vụ; admin là lối vào có quyền cao hơn, không phải đường bỏ qua mọi quy tắc miền.
