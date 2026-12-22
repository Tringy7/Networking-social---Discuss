# SƠ ĐỒ THỰC THỂ KẾT HỢP (ERD) — BẢN GỌN VỪA 1 TRANG A4

> **Mẹo in/chèn Word vừa đúng 1 trang A4:**
> - Copy khối `mermaid` bên dưới dán vào [mermaid.live](https://mermaid.live) → **Export SVG** (hoặc PNG độ phân giải cao) → chèn vào Word (xoay ngang trang A4 Landscape sẽ đọc nét nhất).
> - Đã ẩn các cột chi tiết (vì đã có ở **Mục 3.5 Từ điển dữ liệu**) và cấu hình `layoutDirection: TB` + `fontSize: 11` để toàn bộ **37 thực thể** xếp gọn, không bị kéo ngang quá dài.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'fontSize': '11px'}, 'er': {'layoutDirection': 'TB', 'minEntityWidth': 90, 'minEntityHeight': 32, 'entityPadding': 6}}}%%
erDiagram
    %% ===== 1. USER, AUTH & PRIVACY =====
    users ||--o| user_profiles : has
    users ||--o| user_privacy_settings : sets
    users ||--o| user_notification_preferences : sets
    users ||--o{ auth_sessions : opens
    users ||--o{ refresh_tokens : owns
    auth_sessions ||--o{ refresh_tokens : tracks
    users ||--o{ user_follows : follows
    users ||--o{ chat_blocks : blocks

    %% ===== 2. COMMUNITY =====
    users ||--o{ communities : owns
    communities ||--|| community_info : describes
    categories ||--o{ community_info : classifies
    communities ||--o{ community_members : has
    users ||--o{ community_members : joins
    communities ||--o{ community_join_requests : receives
    users ||--o{ community_join_requests : applies
    communities ||--o{ community_notification_preferences : sets
    communities ||--o{ ban_history : logs

    %% ===== 3. POST & COMMENT =====
    users ||--o{ posts : writes
    communities ||--o{ posts : contains
    posts ||--|| post_contents : stores
    posts ||--o{ post_media : attaches
    posts ||--o{ post_votes : receives
    posts ||--o{ post_saves : saved_by
    posts ||--o{ comments : has
    users ||--o{ comments : writes
    comments ||--o{ comments : replies
    comments ||--o{ comment_attachments : attaches
    comments ||--o{ comment_votes : receives

    %% ===== 4. REALTIME CHAT =====
    chat_conversations ||--o{ chat_members : includes
    users ||--o{ chat_members : joins
    users ||--o{ chat_requests : sends
    chat_conversations ||--o{ chat_messages : contains
    chat_messages ||--o{ chat_attachments : attaches
    chat_messages ||--o{ chat_reactions : receives

    %% ===== 5. NOTIFICATION, OUTBOX & ADMIN =====
    users ||--o{ notifications : receives
    users ||--o{ admin_activity_logs : records
    posts ||--o{ post_reports : reported
    comments ||--o{ comment_reports : reported
    communities ||--o{ community_reports : reported
    chat_messages ||--o{ chat_message_reports : reported
    outbox_events {
        bigint id PK
    }
    reputation_settings {
        bigint id PK
    }
```
