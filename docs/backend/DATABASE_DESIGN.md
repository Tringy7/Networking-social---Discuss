# Mô hình dữ liệu và quyền sở hữu

MySQL lưu dữ liệu nghiệp vụ qua JPA/Hibernate. Cấu hình hiện dùng ddl-auto=update; đây không phải lịch sử migration có version. Quan hệ dưới đây là mô hình logic, không khẳng định mọi ID đều có foreign key JPA: chat và notification dùng nhiều ID thuần.

| Miền | Dữ liệu chính | Quan hệ và vòng đời |
| --- | --- | --- |
| ACCOUNT/AUTH | User, UserProfile, UserPrivacySettings, AuthSession, RefreshToken | User là chủ thể; profile/privacy riêng; phiên và token phục vụ thu hồi |
| COMMUNITY | Community, CommunityInfo, CommunityMember, CommunityJoinRequest, Category | Owner, thành viên, yêu cầu tham gia và phân loại |
| POST | Post, PostContent, PostMedia, PostSave, PostVote | Thuộc user/community; nội dung/media tách; xóa mềm lưu người xóa |
| COMMENT | Comment, CommentAttachment, CommentVote | Thuộc bài/user, có bình luận cha |
| REPORT | PostReport, CommentReport, CommunityReport, ChatMessageReport | Mục tiêu, lý do và quyết định; tin nhắn có bằng chứng riêng |
| NOTIFICATION | OutboxEvent, Notification, CommunityNotificationPreference | Event trong transaction gốc; worker tạo thông báo theo recipient |
| CHAT | Conversation, ConversationMember, ChatRequest, Message, MessageAttachment, MessageReaction, UserBlock | DIRECT, thành viên/mốc đọc, tin và chặn; ID được kiểm tra ở service |
| REPUTATION | ReputationSettings | Chỉ lưu ngưỡng; điểm tổng hợp từ vote hợp lệ |
| AUDIT_LOG | AdminActivityLog | Actor/action/mục tiêu tại những luồng có gọi ghi log |

```mermaid
erDiagram
    User ||--o{ Post : writes
    Community ||--o{ Post : contains
    User ||--o{ CommunityMember : joins
    Community ||--o{ CommunityMember : has
    Post ||--|| PostContent : content
    Post ||--o{ Comment : discussions
    Comment o|--o{ Comment : replies
    Post ||--o{ PostVote : votes
    Comment ||--o{ CommentVote : votes
```

## Nhất quán và chỉ mục

Mutation và OutboxEvent commit cùng transaction. Notification có unique(event_id,recipient_id), unique(recipient_id,comment_id), index theo recipient/created_at/id và recipient/read_at. Message có unique(conversation_id,sender_id,client_id), index(conversation_id,id) để truy vấn lịch sử/chống gửi lặp. Một số thao tác khóa bản ghi mục tiêu; không mặc định mọi truy vấn JPA có pessimistic lock.

Byte tệp ở MinIO, metadata trong MySQL. Callback bù trừ không biến hai kho thành transaction phân tán. Redis lưu OTP theo TTL, không giữ bản sao toàn bộ dữ liệu xã hội. Xem [module](README.md) và [dòng dữ liệu](architecture/DATA_FLOW.md).

# Bộ dữ liệu SQL mẫu

File `data/social-demo-data.sql` là nguồn seed duy nhất cho môi trường phát triển: 30 danh mục, 17 cộng đồng, tài khoản mẫu, hồ sơ và membership, cùng **1.000 bài viết `TEXT`** (120 bài luận dài, 400 hỏi đáp và 480 thảo luận). Ba nhóm bài viết là nhãn nội dung, không phải giá trị của enum `PostType` (hiện chỉ có `TEXT` và `LINK`). Bộ seed còn có bình luận theo luồng, post/comment votes, lưu bài, thông báo và tin nhắn.

Seed cũng có một số hàng mẫu cho `user_notification_preferences`, role Moderator cộng đồng, follow/block và báo cáo bài viết/bình luận/cộng đồng. Các hội thoại là hội thoại trực tiếp theo entity `chat_conversations`, `chat_members`, `chat_messages` và `chat_requests`; request được liên kết với đúng hai thành viên của hội thoại. Dữ liệu báo cáo mẫu ở trạng thái chờ để phục vụ màn hình kiểm duyệt.

Nội dung không lấy từ người dùng thật và không tạo tệp đính kèm giả. Ba tài khoản đăng nhập dành riêng cho phát triển là `user`, `admin` và `discuss_mock_owner`; mật khẩu lần lượt là `Tt171005@`, `Tt171005@` và `DiscussMock123!`. Tất cả mật khẩu được lưu dưới dạng BCrypt. Các tài khoản `demo_member_*` và `demo_owner` chỉ dùng làm tác giả tổng hợp, không đăng nhập được. Không nạp bộ dữ liệu này vào production. Các loại post media/attachment, báo cáo tin nhắn, yêu cầu tham gia cộng đồng và OutboxEvent không được giả lập trong bộ dữ liệu này.

#### Cách chạy

1. Khởi động ứng dụng một lần để Hibernate tạo schema và bảo đảm MySQL đang chạy.
2. Mở `data/social-demo-data.sql` bằng MySQL Workbench, chọn đúng schema của dự án, rồi chạy toàn bộ script trong cùng một kết nối.

Có thể chạy bằng MySQL CLI từ thư mục gốc (thay tên user và database theo `.env`):

```powershell
cmd /c "mysql -h localhost -P 3306 -u DB_USER -p DB_NAME < data\social-demo-data.sql"
```

Script dùng UTF-8, không xóa dữ liệu cũ và bỏ qua các bản ghi mẫu đã tồn tại. Các tài khoản seed được thêm nếu username/email chưa tồn tại; script không cập nhật mật khẩu hay role của tài khoản hiện có. Chỉ nạp vào database phát triển; nên sao lưu trước khi thêm bộ dữ liệu lớn.

Các bảng chứa tệp media/đính kèm, phiên đăng nhập, token và hàng đợi gửi thông báo không được làm giả: chúng cần tệp thật, thông tin xác thực hoặc phải được xử lý bởi luồng ứng dụng.

#### Xóa dữ liệu báo cáo

Chọn schema DISCUSS trong MySQL Workbench và chạy toàn bộ file `data/clear-reports.sql`. Script xóa báo cáo của mọi người dùng ở cả bốn loại, cùng thông báo và sự kiện hàng đợi của báo cáo. Chạy lại bộ seed sẽ không tạo báo cáo mẫu.
