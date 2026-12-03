# Quy trình xuyên module

## Tham gia cộng đồng → đăng bài → thông báo

Tiền điều kiện: tài khoản hợp lệ, cộng đồng ACTIVE. Join có thể tạo yêu cầu chờ tùy chính sách; chỉ sau khi membership phù hợp mới tạo bài. POST kiểm tra lại quyền tại thời điểm gửi, không tin nút “đã tham gia” ở UI.

```mermaid
sequenceDiagram
    participant UI as React
    participant C as Community service
    participant P as Post service
    participant DB as MySQL
    participant N as Notification worker
    UI->>C: Tham gia hoặc duyệt yêu cầu
    C->>DB: Ghi membership và event
    C-->>UI: Role và trạng thái chờ
    UI->>P: POST /posts
    P->>C: Kiểm tra membership và trạng thái
    P->>DB: Post, content, media metadata và outbox
    DB-->>P: Commit
    P-->>UI: PostResponseDTO
    N->>DB: Đọc event, lọc thành viên và tùy chọn
    N->>DB: Lưu Notification
```

Kết quả là bài đã lưu và thông báo được xử lý sau commit. Nếu cộng đồng bị khóa/membership hết hiệu lực trước khi gửi, tạo bài thất bại. Upload lỗi có thể cần xóa object bù trừ; không có transaction phân tán MinIO/MySQL.

## Bình luận → thông báo → cập nhật UI

```mermaid
sequenceDiagram
    participant UI as CommentSection và store
    participant S as CommentService
    participant DB as MySQL
    participant W as Worker
    participant R as UI người nhận
    UI->>S: postId, parentId, content và tệp
    S->>S: Kiểm tra bài, quyền và parent
    S->>DB: Comment và OutboxEvent cùng transaction
    DB-->>S: Commit
    S-->>UI: CommentResponseDTO
    W->>DB: Tạo thông báo cho người nhận hợp lệ
    DB-->>W: Commit
    W-->>R: WebSocket notification.created
    R->>S: REST tải lại dữ liệu thông báo qua controller tương ứng
```

Worker loại actor, kiểm tra bình luận/bài còn hiển thị và người nhận còn quyền đọc. Vì xử lý sau commit, điều kiện có thể đã thay đổi so với lúc tạo bình luận. Người nhận không online vẫn có bản ghi thông báo để đọc sau.

## Vote → reputation

```mermaid
sequenceDiagram
    participant UI as Người vote
    participant V as Post hoặc Comment service
    participant DB as Vote repositories
    participant P as PublicUserProfileService
    participant R as UserReputationService
    UI->>V: PUT hoặc DELETE vote
    V->>DB: Khóa mục tiêu và cập nhật vote
    V-->>UI: DTO điểm hiện tại
    P->>R: Đọc reputation khi dựng hồ sơ
    R->>DB: Đếm vote đủ điều kiện, loại self-vote
    R-->>P: score, rank, badge
```

Không có worker cộng điểm riêng. Bài/bình luận bị ẩn hoặc cộng đồng không ACTIVE không được tính như nội dung hợp lệ; thay đổi ngưỡng admin ảnh hưởng phân hạng ở lần đọc tiếp theo.

## Chat → persistence → đối tác

Tiền điều kiện: hai user hợp lệ, không chặn và đủ quyền hội thoại. Mở lần đầu dùng REST tạo DIRECT/tin đầu; hội thoại mới ACCEPTED. Với hội thoại đã có, WebSocket gửi văn bản, REST gửi attachment. ChatMessageService lưu tin theo clientId trước khi trả xác nhận; ChatChangePublisher báo đối tác sau commit. UI nhận tín hiệu rồi lấy lịch sử/thread. Mất xác nhận không chứng minh tin chưa lưu; retry phải giữ clientId. Xem [CHAT](../backend/modules/CHAT.md) và [giao thức realtime](REALTIME_COMMUNICATION.md).

## Report → quyết định → audit và notification

ReportService lưu report và event; worker chọn staff nhận theo mục tiêu. Staff resolve/reject phải có quyền và report còn PENDING. ReportReviewService thay đổi report/mục tiêu, ghi audit ở cùng transaction và enqueue thông báo kết quả. Sai phạm vi hoặc đã xử lý phải bị từ chối. Audit lưu actor/quyết định, không thay log mọi lần thử thất bại. Xem [REPORT](../backend/modules/REPORT.md), [AUDIT_LOG](../backend/modules/AUDIT_LOG.md).
