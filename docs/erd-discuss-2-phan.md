# SƠ ĐỒ THỰC THỂ KẾT HỢP (ERD) TỔNG THỂ — HỆ THỐNG DISCUSS (37 THỰC THỂ)

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        ENUM role
    }
    user_profiles {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR display_name
    }
    user_privacy_settings {
        BIGINT id PK
        BIGINT user_id FK
    }
    user_notification_preferences {
        BIGINT id PK
        BIGINT user_id FK
    }
    auth_sessions {
        BIGINT id PK
        BIGINT user_id FK
    }
    refresh_tokens {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT session_id FK
    }
    user_follows {
        BIGINT id PK
        BIGINT follower_id FK
        BIGINT followed_id FK
    }
    chat_blocks {
        BIGINT id PK
        BIGINT blocker_id FK
        BIGINT blocked_id FK
    }
    notifications {
        BIGINT id PK
        BIGINT recipient_id FK
        BIGINT actor_id FK
    }
    outbox_events {
        BIGINT id PK
        ENUM status
    }
    categories {
        BIGINT id PK
        VARCHAR name UK
    }
    communities {
        BIGINT id PK
        BIGINT owner_id FK
        VARCHAR name UK
    }
    community_info {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT category_id FK
    }
    community_members {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT user_id FK
        ENUM role
    }
    community_join_requests {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT applicant_id FK
    }
    community_notification_preferences {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT user_id FK
    }
    ban_history {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT user_id FK
    }
    posts {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT community_id FK
        ENUM status
    }
    post_contents {
        BIGINT id PK
        BIGINT post_id FK
    }
    post_media {
        BIGINT id PK
        BIGINT post_id FK
    }
    post_votes {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT user_id FK
    }
    post_saves {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT user_id FK
    }
    comments {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT user_id FK
        BIGINT parent_comment_id FK
    }
    comment_attachments {
        BIGINT id PK
        BIGINT comment_id FK
    }
    comment_votes {
        BIGINT id PK
        BIGINT comment_id FK
        BIGINT user_id FK
    }
    chat_conversations {
        BIGINT id PK
    }
    chat_members {
        BIGINT id PK
        BIGINT conversation_id FK
        BIGINT user_id FK
    }
    chat_requests {
        BIGINT id PK
        BIGINT sender_id FK
        BIGINT recipient_id FK
    }
    chat_messages {
        BIGINT id PK
        BIGINT conversation_id FK
        BIGINT sender_id FK
    }
    chat_attachments {
        BIGINT id PK
        BIGINT message_id FK
    }
    chat_reactions {
        BIGINT id PK
        BIGINT message_id FK
        BIGINT user_id FK
    }
    post_reports {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT user_id FK
    }
    comment_reports {
        BIGINT id PK
        BIGINT comment_id FK
        BIGINT reporter_id FK
    }
    community_reports {
        BIGINT id PK
        BIGINT community_id FK
        BIGINT user_id FK
    }
    chat_message_reports {
        BIGINT id PK
        BIGINT message_id FK
        BIGINT reporter_id FK
    }
    reputation_settings {
        BIGINT id PK
        VARCHAR setting_key UK
    }
    admin_activity_logs {
        BIGINT id PK
        BIGINT admin_id FK
    }

    users ||--o| user_profiles : has
    users ||--o| user_privacy_settings : sets
    users ||--o| user_notification_preferences : sets
    users ||--o{ auth_sessions : opens
    users ||--o{ refresh_tokens : owns
    auth_sessions ||--o{ refresh_tokens : tracks
    users ||--o{ user_follows : follows
    users ||--o{ chat_blocks : blocks
    users ||--o{ notifications : receives
    users ||--o{ communities : owns
    communities ||--|| community_info : describes
    categories ||--o{ community_info : classifies
    communities ||--o{ community_members : has
    users ||--o{ community_members : joins
    communities ||--o{ community_join_requests : receives
    users ||--o{ community_join_requests : applies
    communities ||--o{ community_notification_preferences : sets
    communities ||--o{ ban_history : logs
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
    chat_conversations ||--o{ chat_members : includes
    users ||--o{ chat_members : joins
    users ||--o{ chat_requests : sends
    chat_conversations ||--o{ chat_messages : contains
    chat_messages ||--o{ chat_attachments : attaches
    chat_messages ||--o{ chat_reactions : receives
    posts ||--o{ post_reports : reported
    comments ||--o{ comment_reports : reported
    communities ||--o{ community_reports : reported
    chat_messages ||--o{ chat_message_reports : reported
    users ||--o{ admin_activity_logs : records
```
