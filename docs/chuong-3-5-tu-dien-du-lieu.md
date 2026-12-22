# 3.5. TỪ ĐIỂN DỮ LIỆU

Cơ sở dữ liệu quan hệ của hệ thống **DISCUSS** được thiết kế chuẩn hóa 3NF trên **MySQL 8.4**, bao gồm toàn bộ **37 lớp thực thể JPA (`@Entity`)** tại `backend/src/main/java/com/discuss/discuss/entity/` và **1 bảng `@CollectionTable`** (`chat_hidden_messages` trong `Message.java`), tổng cộng **38 bảng vật lý**.

### 3.5.1. Bảng `admin_activity_logs` (`AdminActivityLog.java`)

**Bảng 3.5.1. Từ điển dữ liệu bảng `admin_activity_logs`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `admin_activity_logs`. |
| 2 | `actor_user_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `actor_user`. |
| 3 | `actor_username` | `VARCHAR(255)` | `NOT NULL` | Thuộc tính `actor_username` của bảng `admin_activity_logs`. |
| 4 | `action` | `VARCHAR(80)` | `NOT NULL` | Hành động xử lý / quản trị được thực hiện. |
| 5 | `target_type` | `VARCHAR(40)` | `NOT NULL` | Thuộc tính `target_type` của bảng `admin_activity_logs`. |
| 6 | `target_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `target`. |
| 7 | `note` | `VARCHAR(2000)` | `NULLABLE` | Thuộc tính `note` của bảng `admin_activity_logs`. |
| 8 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |

### 3.5.2. Bảng `auth_sessions` (`AuthSession.java`)

**Bảng 3.5.2. Từ điển dữ liệu bảng `auth_sessions`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `VARCHAR(36)` | `PK` | Khóa chính định danh duy nhất bản ghi `auth_sessions`. |
| 2 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 3 | `device_name` | `VARCHAR(160)` | `NOT NULL` | Thuộc tính `device_name` của bảng `auth_sessions`. |
| 4 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 5 | `last_active_at` | `DATETIME` | `NOT NULL` | Thuộc tính `last_active_at` của bảng `auth_sessions`. |
| 6 | `expires_at` | `DATETIME` | `NOT NULL` | Thời điểm hết hạn hiệu lực. |
| 7 | `revoked` | `BOOLEAN` | `NOT NULL` | Cờ đánh dấu đã bị thu hồi (true/false). |

### 3.5.3. Bảng `ban_history` (`BanHistory.java`)

**Bảng 3.5.3. Từ điển dữ liệu bảng `ban_history`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `ban_history`. |
| 2 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `moderator_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 5 | `reason` | `TEXT` | `NULLABLE` | Lý do báo cáo hoặc xử lý kỷ luật. |
| 6 | `started_at` | `DATETIME` | `NOT NULL` | Thời điểm bắt đầu hiệu lực cấm. |
| 7 | `ended_at` | `DATETIME` | `NULLABLE` | Thời điểm kết thúc hiệu lực cấm. |
| 8 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.4. Bảng `categories` (`Category.java`)

**Bảng 3.5.4. Từ điển dữ liệu bảng `categories`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `categories`. |
| 2 | `name` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Tên định danh của bản ghi. |
| 3 | `slug` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Đường dẫn thân thiện (URL slug). |

### 3.5.5. Bảng `chat_message_reports` (`ChatMessageReport.java`)

**Bảng 3.5.5. Từ điển dữ liệu bảng `chat_message_reports`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_message_reports`. |
| 2 | `message_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `message`. |
| 3 | `sender_username` | `VARCHAR(30)` | `NOT NULL` | Thuộc tính `sender_username` của bảng `chat_message_reports`. |
| 4 | `reported_text` | `VARCHAR(4000)` | `NOT NULL` | Thuộc tính `reported_text` của bảng `chat_message_reports`. |
| 5 | `attachment_count` | `INT` | `NULLABLE` | Thuộc tính `attachment_count` của bảng `chat_message_reports`. |
| 6 | `reporter_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 7 | `reason` | `TEXT` | `NOT NULL` | Lý do báo cáo hoặc xử lý kỷ luật. |
| 8 | `description` | `VARCHAR(2000)` | `NULLABLE` | Mô tả chi tiết. |
| 9 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 10 | `handled_by` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 11 | `handled_at` | `DATETIME` | `NULLABLE` | Thời điểm xử lý báo cáo. |
| 12 | `resolution_note` | `VARCHAR(2000)` | `NULLABLE` | Ghi chú quyết định xử lý báo cáo. |
| 13 | `action` | `VARCHAR(40)` | `NULLABLE` | Hành động xử lý / quản trị được thực hiện. |
| 14 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.6. Bảng `chat_requests` (`ChatRequest.java`)

**Bảng 3.5.6. Từ điển dữ liệu bảng `chat_requests`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_requests`. |
| 2 | `conversation_id` | `BIGINT` | `NOT NULL, UNIQUE` | Mã định danh liên kết `conversation`. |
| 3 | `sender_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `sender`. |
| 4 | `recipient_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `recipient`. |
| 5 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |

### 3.5.7. Bảng `comments` (`Comment.java`)

**Bảng 3.5.7. Từ điển dữ liệu bảng `comments`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `comments`. |
| 2 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL` | Khóa ngoại liên kết tới thực thể `Post`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `parent_comment_id` | `BIGINT` | `FK -> Comment` | Khóa ngoại liên kết tới thực thể `Comment`. |
| 5 | `content` | `TEXT` | `NOT NULL` | Nội dung văn bản. |
| 6 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 7 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |
| 8 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |
| 9 | `deleted_at` | `DATETIME` | `NULLABLE` | Thời điểm xóa mềm bản ghi. |

### 3.5.8. Bảng `comment_attachments` (`CommentAttachment.java`)

**Bảng 3.5.8. Từ điển dữ liệu bảng `comment_attachments`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |

### 3.5.9. Bảng `comment_reports` (`CommentReport.java`)

**Bảng 3.5.9. Từ điển dữ liệu bảng `comment_reports`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `comment_reports`. |
| 2 | `comment_id` | `BIGINT` | `FK -> Comment, NOT NULL` | Khóa ngoại liên kết tới thực thể `Comment`. |
| 3 | `reporter_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `reason` | `TEXT` | `NOT NULL` | Lý do báo cáo hoặc xử lý kỷ luật. |
| 5 | `description` | `VARCHAR(2000)` | `NULLABLE` | Mô tả chi tiết. |
| 6 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 7 | `handled_by` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 8 | `handled_at` | `DATETIME` | `NULLABLE` | Thời điểm xử lý báo cáo. |
| 9 | `resolution_note` | `VARCHAR(2000)` | `NULLABLE` | Ghi chú quyết định xử lý báo cáo. |
| 10 | `action` | `VARCHAR(40)` | `NULLABLE` | Hành động xử lý / quản trị được thực hiện. |
| 11 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.10. Bảng `comment_votes` (`CommentVote.java`)

**Bảng 3.5.10. Từ điển dữ liệu bảng `comment_votes`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `comment_votes`. |
| 2 | `vote_type` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `vote_type` của bảng `comment_votes`. |
| 3 | `comment_id` | `BIGINT` | `FK -> Comment, NOT NULL` | Khóa ngoại liên kết tới thực thể `Comment`. |
| 4 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 5 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.11. Bảng `communities` (`Community.java`)

**Bảng 3.5.11. Từ điển dữ liệu bảng `communities`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `communities`. |
| 2 | `owner_id` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 3 | `name` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Tên định danh của bản ghi. |
| 4 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 5 | `visibility` | `VARCHAR / ENUM` | `NOT NULL` | Chế độ hiển thị (PUBLIC / PRIVATE). |
| 6 | `requires_join_approval` | `BOOLEAN` | `NOT NULL` | Cờ yêu cầu duyệt trước khi tham gia cộng đồng. |
| 7 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |
| 8 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |

### 3.5.12. Bảng `community_info` (`CommunityInfo.java`)

**Bảng 3.5.12. Từ điển dữ liệu bảng `community_info`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_info`. |
| 2 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 3 | `category_id` | `BIGINT` | `FK -> Category` | Khóa ngoại liên kết tới thực thể `Category`. |
| 4 | `description` | `TEXT` | `NULLABLE` | Mô tả chi tiết. |
| 5 | `rules` | `TEXT` | `NULLABLE` | Nội quy hoạt động của cộng đồng. |
| 6 | `avatar` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `avatar` của bảng `community_info`. |
| 7 | `banner` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `banner` của bảng `community_info`. |
| 8 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |

### 3.5.13. Bảng `community_join_requests` (`CommunityJoinRequest.java`)

**Bảng 3.5.13. Từ điển dữ liệu bảng `community_join_requests`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_join_requests`. |
| 2 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 3 | `applicant_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `reviewer_id` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 5 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 6 | `requested_at` | `DATETIME` | `NOT NULL` | Thuộc tính `requested_at` của bảng `community_join_requests`. |
| 7 | `reviewed_at` | `DATETIME` | `NULLABLE` | Thời điểm duyệt yêu cầu. |

### 3.5.14. Bảng `community_members` (`CommunityMember.java`)

**Bảng 3.5.14. Từ điển dữ liệu bảng `community_members`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_members`. |
| 2 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `role` | `VARCHAR / ENUM` | `NOT NULL` | Vai trò phân quyền tương ứng. |
| 5 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 6 | `joined_at` | `DATETIME` | `NULLABLE` | Thời điểm tham gia cộng đồng. |
| 7 | `left_at` | `DATETIME` | `NULLABLE` | Thời điểm rời cộng đồng. |

### 3.5.15. Bảng `community_notification_preferences` (`CommunityNotificationPreference.java`)

**Bảng 3.5.15. Từ điển dữ liệu bảng `community_notification_preferences`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `user_id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_notification_preferences`. |
| 2 | `community_id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_notification_preferences`. |
| 3 | `new_post_enabled` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `new_post_enabled` (true/false). |
| 4 | `updated_at` | `DATETIME` | `NOT NULL` | Thời điểm cập nhật gần nhất. |

### 3.5.16. Bảng `community_reports` (`CommunityReport.java`)

**Bảng 3.5.16. Từ điển dữ liệu bảng `community_reports`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `community_reports`. |
| 2 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `reason` | `TEXT` | `NOT NULL` | Lý do báo cáo hoặc xử lý kỷ luật. |
| 5 | `description` | `VARCHAR(2000)` | `NULLABLE` | Mô tả chi tiết. |
| 6 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 7 | `handled_by` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 8 | `handled_at` | `DATETIME` | `NULLABLE` | Thời điểm xử lý báo cáo. |
| 9 | `resolution_note` | `VARCHAR(2000)` | `NULLABLE` | Ghi chú quyết định xử lý báo cáo. |
| 10 | `action` | `VARCHAR(40)` | `NULLABLE` | Hành động xử lý / quản trị được thực hiện. |
| 11 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.17. Bảng `chat_conversations` (`Conversation.java`)

**Bảng 3.5.17. Từ điển dữ liệu bảng `chat_conversations`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_conversations`. |
| 2 | `direct_key` | `VARCHAR(50)` | `UNIQUE` | Thuộc tính `direct_key` của bảng `chat_conversations`. |
| 3 | `kind` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `kind` của bảng `chat_conversations`. |

### 3.5.18. Bảng `chat_members` (`ConversationMember.java`)

**Bảng 3.5.18. Từ điển dữ liệu bảng `chat_members`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_members`. |
| 2 | `conversation_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `conversation`. |
| 3 | `user_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `user`. |
| 4 | `read_through` | `BIGINT` | `NULLABLE` | Thuộc tính `read_through` của bảng `chat_members`. |
| 5 | `pinned` | `BOOLEAN` | `NULLABLE` | Cờ đánh dấu hội thoại được ghim. |
| 6 | `hidden` | `BOOLEAN` | `NULLABLE` | Cờ đánh dấu hội thoại bị ẩn. |
| 7 | `muted` | `BOOLEAN` | `NULLABLE` | Cờ tắt thông báo cho hội thoại. |

### 3.5.19. Bảng `chat_messages` (`Message.java`)

**Bảng 3.5.19. Từ điển dữ liệu bảng `chat_messages`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_messages`. |
| 2 | `conversation_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `conversation`. |
| 3 | `sender_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `sender`. |
| 4 | `client_id` | `VARCHAR(36)` | `NOT NULL` | Mã UUID phía client chống trùng lặp tin nhắn. |
| 5 | `body` | `VARCHAR(4000)` | `NOT NULL` | Nội dung tin nhắn. |
| 6 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 7 | `reply_to_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `reply_to`. |
| 8 | `edited_at` | `DATETIME` | `NULLABLE` | Thời điểm chỉnh sửa tin nhắn. |
| 9 | `recalled_at` | `DATETIME` | `NULLABLE` | Thời điểm thu hồi tin nhắn. |

### 3.5.20. Bảng `chat_attachments` (`MessageAttachment.java`)

**Bảng 3.5.20. Từ điển dữ liệu bảng `chat_attachments`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_attachments`. |
| 2 | `message_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `message`. |
| 3 | `object_key` | `VARCHAR(100)` | `NOT NULL, UNIQUE` | Khóa lưu trữ tệp trên MinIO Object Storage. |
| 4 | `filename` | `VARCHAR(180)` | `NOT NULL` | Tên tệp đính kèm gốc. |
| 5 | `content_type` | `VARCHAR(80)` | `NOT NULL` | Kiểu MIME của tệp đính kèm. |

### 3.5.21. Bảng `chat_reactions` (`MessageReaction.java`)

**Bảng 3.5.21. Từ điển dữ liệu bảng `chat_reactions`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_reactions`. |
| 2 | `message_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `message`. |
| 3 | `user_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `user`. |
| 4 | `emoji` | `VARCHAR(16)` | `NOT NULL` | Biểu tượng cảm xúc thả vào tin nhắn. |

### 3.5.22. Bảng `notifications` (`Notification.java`)

**Bảng 3.5.22. Từ điển dữ liệu bảng `notifications`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `notifications`. |
| 2 | `recipient_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `recipient`. |
| 3 | `actor_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `type` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `type` của bảng `notifications`. |
| 5 | `post_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `post`. |
| 6 | `event_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `event`. |
| 7 | `community_name` | `VARCHAR(255)` | `NULLABLE` | Thuộc tính `community_name` của bảng `notifications`. |
| 8 | `report_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `report`. |
| 9 | `report_target_type` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `report_target_type` của bảng `notifications`. |
| 10 | `report_status` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `report_status` của bảng `notifications`. |
| 11 | `comment_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `comment`. |
| 12 | `read_at` | `DATETIME` | `NULLABLE` | Thời điểm đánh dấu đã đọc. |
| 13 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |

### 3.5.23. Bảng `outbox_events` (`OutboxEvent.java`)

**Bảng 3.5.23. Từ điển dữ liệu bảng `outbox_events`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `outbox_events`. |
| 2 | `event_type` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `event_type` của bảng `outbox_events`. |
| 3 | `actor_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `actor`. |
| 4 | `post_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `post`. |
| 5 | `comment_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `comment`. |
| 6 | `community_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `community`. |
| 7 | `report_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `report`. |
| 8 | `reporter_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `reporter`. |
| 9 | `warning_recipient_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `warning_recipient`. |
| 10 | `target_user_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `target_user`. |
| 11 | `report_target_type` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `report_target_type` của bảng `outbox_events`. |
| 12 | `report_status` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `report_status` của bảng `outbox_events`. |
| 13 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 14 | `attempt_count` | `INT` | `NOT NULL` | Số lần đã thử xử lý sự kiện Outbox. |
| 15 | `next_attempt_at` | `DATETIME` | `NOT NULL` | Thời điểm thử lại tiếp theo của Outbox Worker. |
| 16 | `last_error` | `VARCHAR(500)` | `NULLABLE` | Thông báo lỗi ở lần thử gần nhất. |
| 17 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 18 | `processed_at` | `DATETIME` | `NULLABLE` | Thời điểm xử lý xong sự kiện Outbox. |

### 3.5.24. Bảng `posts` (`Post.java`)

**Bảng 3.5.24. Từ điển dữ liệu bảng `posts`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `posts`. |
| 2 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 3 | `community_id` | `BIGINT` | `FK -> Community, NOT NULL` | Khóa ngoại liên kết tới thực thể `Community`. |
| 4 | `post_type` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `post_type` của bảng `posts`. |
| 5 | `is_pinned` | `BOOLEAN` | `NOT NULL` | Cờ đánh dấu được ghim. |
| 6 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 7 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |
| 8 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |
| 9 | `deleted_at` | `DATETIME` | `NULLABLE` | Thời điểm xóa mềm bản ghi. |
| 10 | `deleted_by_user_id` | `BIGINT` | `NULLABLE` | Mã định danh liên kết `deleted_by_user`. |
| 11 | `status_before_moderation_removal` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `status_before_moderation_removal` của bảng `posts`. |

### 3.5.25. Bảng `post_contents` (`PostContent.java`)

**Bảng 3.5.25. Từ điển dữ liệu bảng `post_contents`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `post_contents`. |
| 2 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL, UNIQUE` | Khóa ngoại liên kết tới thực thể `Post`. |
| 3 | `title` | `VARCHAR(300)` | `NULLABLE` | Tiêu đề bài viết. |
| 4 | `content` | `MEDIUMTEXT` | `NOT NULL` | Nội dung văn bản. |
| 5 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |

### 3.5.26. Bảng `post_media` (`PostMedia.java`)

**Bảng 3.5.26. Từ điển dữ liệu bảng `post_media`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `post_media`. |
| 2 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL` | Khóa ngoại liên kết tới thực thể `Post`. |
| 3 | `type` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `type` của bảng `post_media`. |
| 4 | `object_key` | `VARCHAR(500)` | `NOT NULL` | Khóa lưu trữ tệp trên MinIO Object Storage. |
| 5 | `display_order` | `INT` | `NOT NULL` | Thuộc tính `display_order` của bảng `post_media`. |
| 6 | `caption` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `caption` của bảng `post_media`. |

### 3.5.27. Bảng `post_reports` (`PostReport.java`)

**Bảng 3.5.27. Từ điển dữ liệu bảng `post_reports`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `post_reports`. |
| 2 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL` | Khóa ngoại liên kết tới thực thể `Post`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `reason` | `TEXT` | `NOT NULL` | Lý do báo cáo hoặc xử lý kỷ luật. |
| 5 | `description` | `VARCHAR(2000)` | `NULLABLE` | Mô tả chi tiết. |
| 6 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 7 | `handled_by` | `BIGINT` | `FK -> User` | Khóa ngoại liên kết tới thực thể `User`. |
| 8 | `handled_at` | `DATETIME` | `NULLABLE` | Thời điểm xử lý báo cáo. |
| 9 | `resolution_note` | `VARCHAR(2000)` | `NULLABLE` | Ghi chú quyết định xử lý báo cáo. |
| 10 | `action` | `VARCHAR(40)` | `NULLABLE` | Hành động xử lý / quản trị được thực hiện. |
| 11 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.28. Bảng `post_saves` (`PostSave.java`)

**Bảng 3.5.28. Từ điển dữ liệu bảng `post_saves`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `post_saves`. |
| 2 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL` | Khóa ngoại liên kết tới thực thể `Post`. |
| 3 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 4 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.29. Bảng `post_votes` (`PostVote.java`)

**Bảng 3.5.29. Từ điển dữ liệu bảng `post_votes`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `post_votes`. |
| 2 | `vote_type` | `VARCHAR / ENUM` | `NOT NULL` | Thuộc tính `vote_type` của bảng `post_votes`. |
| 3 | `post_id` | `BIGINT` | `FK -> Post, NOT NULL` | Khóa ngoại liên kết tới thực thể `Post`. |
| 4 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 5 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.30. Bảng `refresh_tokens` (`RefreshToken.java`)

**Bảng 3.5.30. Từ điển dữ liệu bảng `refresh_tokens`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `refresh_tokens`. |
| 2 | `user_id` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 3 | `token` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Chuỗi mã xác thực (Refresh Token). |
| 4 | `expires_at` | `DATETIME` | `NOT NULL` | Thời điểm hết hạn hiệu lực. |
| 5 | `revoked` | `BOOLEAN` | `NOT NULL` | Cờ đánh dấu đã bị thu hồi (true/false). |
| 6 | `session_id` | `BIGINT` | `FK -> AuthSession` | Khóa ngoại liên kết tới thực thể `AuthSession`. |
| 7 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |

### 3.5.31. Bảng `reputation_settings` (`ReputationSettings.java`)

**Bảng 3.5.31. Từ điển dữ liệu bảng `reputation_settings`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `reputation_settings`. |
| 2 | `contributor_threshold` | `INT` | `NOT NULL` | Thuộc tính `contributor_threshold` của bảng `reputation_settings`. |
| 3 | `trusted_threshold` | `INT` | `NOT NULL` | Thuộc tính `trusted_threshold` của bảng `reputation_settings`. |
| 4 | `highly_trusted_threshold` | `INT` | `NOT NULL` | Thuộc tính `highly_trusted_threshold` của bảng `reputation_settings`. |

### 3.5.32. Bảng `users` (`User.java`)

**Bảng 3.5.32. Từ điển dữ liệu bảng `users`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `users`. |
| 2 | `username` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Tên đăng nhập duy nhất của người dùng. |
| 3 | `email` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Địa chỉ email chính của người dùng. |
| 4 | `google_email` | `VARCHAR(255)` | `UNIQUE` | Địa chỉ email Google liên kết qua OAuth2. |
| 5 | `password` | `VARCHAR(255)` | `NULLABLE` | Mật khẩu đã băm bằng BCrypt (NULL với tài khoản thuần Google). |
| 6 | `role` | `VARCHAR / ENUM` | `NOT NULL` | Vai trò phân quyền tương ứng. |
| 7 | `status` | `VARCHAR / ENUM` | `NOT NULL` | Trạng thái hiện tại của bản ghi. |
| 8 | `provider` | `VARCHAR / ENUM` | `NOT NULL` | Phương thức xác thực (LOCAL / GOOGLE). |
| 9 | `created_at` | `DATETIME` | `NULLABLE` | Thời điểm khởi tạo bản ghi. |
| 10 | `updated_at` | `DATETIME` | `NULLABLE` | Thời điểm cập nhật gần nhất. |

### 3.5.33. Bảng `chat_blocks` (`UserBlock.java`)

**Bảng 3.5.33. Từ điển dữ liệu bảng `chat_blocks`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `chat_blocks`. |
| 2 | `blocker_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `blocker`. |
| 3 | `blocked_id` | `BIGINT` | `NOT NULL` | Mã định danh liên kết `blocked`. |

### 3.5.34. Bảng `user_follows` (`UserFollow.java`)

**Bảng 3.5.34. Từ điển dữ liệu bảng `user_follows`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `user_follows`. |
| 2 | `follower` | `USER` | `NULLABLE` | Thuộc tính `follower` của bảng `user_follows`. |
| 3 | `followed` | `USER` | `NULLABLE` | Thuộc tính `followed` của bảng `user_follows`. |
| 4 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |

### 3.5.35. Bảng `user_notification_preferences` (`UserNotificationPreference.java`)

**Bảng 3.5.35. Từ điển dữ liệu bảng `user_notification_preferences`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `user_id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `user_notification_preferences`. |
| 2 | `fk_user_notification_preferences_user` | `BIGINT` | `FK -> User, NOT NULL` | Khóa ngoại liên kết tới thực thể `User`. |
| 3 | `new_follower_enabled` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `new_follower_enabled` (true/false). |
| 4 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 5 | `updated_at` | `DATETIME` | `NOT NULL` | Thời điểm cập nhật gần nhất. |

### 3.5.36. Bảng `user_privacy_settings` (`UserPrivacySettings.java`)

**Bảng 3.5.36. Từ điển dữ liệu bảng `user_privacy_settings`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `user_privacy_settings`. |
| 2 | `user` | `USER` | `NULLABLE` | Thuộc tính `user` của bảng `user_privacy_settings`. |
| 3 | `show_date_of_birth` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_date_of_birth` (true/false). |
| 4 | `show_location` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_location` (true/false). |
| 5 | `show_bio` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_bio` (true/false). |
| 6 | `show_email` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_email` (true/false). |
| 7 | `show_gender` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_gender` (true/false). |
| 8 | `show_website` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_website` (true/false). |
| 9 | `show_occupation` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_occupation` (true/false). |
| 10 | `show_interests` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_interests` (true/false). |
| 11 | `show_communities` | `BOOLEAN` | `NOT NULL` | Cờ bật/tắt tùy chọn `show_communities` (true/false). |
| 12 | `allow_chat_requests` | `BOOLEAN` | `NULLABLE` | Cờ bật/tắt tùy chọn `allow_chat_requests` (true/false). |
| 13 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 14 | `updated_at` | `DATETIME` | `NOT NULL` | Thời điểm cập nhật gần nhất. |

### 3.5.37. Bảng `user_profiles` (`UserProfile.java`)

**Bảng 3.5.37. Từ điển dữ liệu bảng `user_profiles`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `id` | `BIGINT` | `PK` | Khóa chính định danh duy nhất bản ghi `user_profiles`. |
| 2 | `user` | `USER` | `NULLABLE` | Thuộc tính `user` của bảng `user_profiles`. |
| 3 | `display_name` | `VARCHAR(50)` | `NULLABLE` | Thuộc tính `display_name` của bảng `user_profiles`. |
| 4 | `bio` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `bio` của bảng `user_profiles`. |
| 5 | `avatar` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `avatar` của bảng `user_profiles`. |
| 6 | `banner` | `VARCHAR(500)` | `NULLABLE` | Thuộc tính `banner` của bảng `user_profiles`. |
| 7 | `date_of_birth` | `DATE` | `NULLABLE` | Thuộc tính `date_of_birth` của bảng `user_profiles`. |
| 8 | `gender` | `VARCHAR / ENUM` | `NULLABLE` | Thuộc tính `gender` của bảng `user_profiles`. |
| 9 | `location` | `VARCHAR(100)` | `NULLABLE` | Thuộc tính `location` của bảng `user_profiles`. |
| 10 | `website` | `VARCHAR(255)` | `NULLABLE` | Thuộc tính `website` của bảng `user_profiles`. |
| 11 | `occupation` | `VARCHAR(100)` | `NULLABLE` | Thuộc tính `occupation` của bảng `user_profiles`. |
| 12 | `interests` | `VARCHAR(300)` | `NULLABLE` | Thuộc tính `interests` của bảng `user_profiles`. |
| 13 | `reputation_badge_awarded_at` | `DATETIME` | `NULLABLE` | Thuộc tính `reputation_badge_awarded_at` của bảng `user_profiles`. |
| 14 | `created_at` | `DATETIME` | `NOT NULL` | Thời điểm khởi tạo bản ghi. |
| 15 | `updated_at` | `DATETIME` | `NOT NULL` | Thời điểm cập nhật gần nhất. |

### 3.5.38. Bảng `chat_hidden_messages` (`@CollectionTable` trong `Message.java`)

**Bảng 3.5.38. Từ điển dữ liệu bảng `chat_hidden_messages`**

| STT | Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả nghiệp vụ |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `message_id` | `BIGINT` | `PK, FK -> chat_messages.id` | Mã tin nhắn bị ẩn phía người dùng. |
| 2 | `user_id` | `BIGINT` | `PK, NOT NULL` | Mã người dùng áp dụng trạng thái ẩn tin nhắn. |
