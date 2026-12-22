# ERD PHẦN 1: NGƯỜI DÙNG, XÁC THỰC, THÔNG BÁO & CỘNG ĐỒNG (17 THỰC THỂ)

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
```
