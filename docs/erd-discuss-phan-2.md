# ERD PHẦN 2: BÀI VIẾT, BÌNH LUẬN, CHAT REALTIME & QUẢN TRỊ KIỂM DUYỆT (20 THỰC THỂ)

```mermaid
erDiagram
    users {
        BIGINT id PK
    }
    communities {
        BIGINT id PK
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
