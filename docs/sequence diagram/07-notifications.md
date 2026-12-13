# Module 7 — Notifications

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | Notification Outbox worker and authenticated WebSocket event channel |
| Storage | Database for business data, Outbox and notifications |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–06 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Receive, list/count, mark/delete notifications, and community notification preferences |

`DISCUSS Service` represents the REST API and internal notification services. The Outbox worker is separate because it processes events after the initiating transaction commits. Notification WebSocket messages only signal changes; the UI loads authoritative data over REST. Chat events do not use the notification Outbox.

## 1. Receive Notifications through Outbox and WebSocket

A business operation saves an Outbox event in the same transaction as its data. After commit, the worker resolves recipients and stores notifications, then connected clients receive a sync signal.

```plantuml
@startuml
title Receive Notifications through Outbox and WebSocket

hide footbox
skinparam shadowing false
skinparam backgroundColor #FFFFFF
skinparam defaultFontName Arial
skinparam defaultFontSize 11
skinparam roundCorner 0
skinparam maxMessageSize 260
skinparam sequenceMessageAlign center
skinparam responseMessageBelowArrow false
skinparam ParticipantPadding 25
skinparam BoxPadding 10

skinparam sequence {
    ArrowColor #000000
    ArrowThickness 0.8
    ArrowFontSize 10
    ArrowFontColor #000000
    LifeLineBorderColor #444444
    LifeLineBackgroundColor #FFFFFF
    ParticipantBorderColor #000000
    ParticipantBackgroundColor #FFFFFF
    ParticipantFontColor #000000
    ParticipantFontSize 11
    ParticipantBorderThickness 0.8
    ActorBorderColor #000000
    ActorBackgroundColor #FFFFFF
    ActorFontColor #000000
    GroupBorderColor #000000
    GroupBackgroundColor #FFFFFF
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
    GroupBodyBackgroundColor transparent
    DividerBorderColor #000000
    DividerBorderThickness 0.8
}

skinparam titleBorderRoundCorner 12
skinparam titleBorderThickness 1
skinparam titleBorderColor #000000
skinparam titleBackgroundColor #FFFFFF
skinparam titleFontSize 11
skinparam titleFontColor #000000
skinparam titleFontStyle bold

actor " " as User
participant "DISCUSS Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB
participant "Outbox worker" as Worker
participant "Notification WebSocket" as Socket

User -> UI: Perform an action that triggers a notification
activate UI
UI -> App: Submit business request
activate App
App -> DB: Save business data and PENDING Outbox event
activate DB
DB --> App: Transaction committed
deactivate DB
App --> UI: 200 OK (business response)
UI --> User: Display completed action
deactivate App

App -> Worker: Dispatch after transaction commit
activate Worker
Worker -> DB: Lock due event and resolve recipients
activate DB
DB --> Worker: Event and recipient set
Worker -> DB: Save recipient notifications and complete event
DB --> Worker: Notifications stored
deactivate DB
Worker -> Socket: Publish notification.created to connected recipients
activate Socket
Socket --> UI: notification.created (notificationId)
deactivate Socket
deactivate Worker

UI -> App: GET /notifications/unread-count
activate App
App -> DB: Load unread summary for current user
activate DB
DB --> App: Unread count and latest marker
deactivate DB
App --> UI: 200 OK (UnreadCountResponse)
deactivate App
UI --> User: Refresh notification badge
deactivate UI
@enduml
```

1. The business service saves an Outbox event in the same transaction as the business update. Dispatch begins only after commit.
2. The worker locks due events, resolves recipients and stores notification rows. Failed work is retried and may eventually be marked failed.
3. The WebSocket sends a best-effort change signal. The UI refreshes its list or unread summary through REST; the socket does not provide event replay.

## 2. Load Notification List and Unread Count

The user opens the notification panel or page. The interface loads a page of notifications and an unread summary for the current account.

```plantuml
@startuml
title Load Notification List and Unread Count

hide footbox
skinparam shadowing false
skinparam backgroundColor #FFFFFF
skinparam defaultFontName Arial
skinparam defaultFontSize 11
skinparam roundCorner 0
skinparam maxMessageSize 260
skinparam sequenceMessageAlign center
skinparam responseMessageBelowArrow false
skinparam ParticipantPadding 25
skinparam BoxPadding 10

skinparam sequence {
    ArrowColor #000000
    ArrowThickness 0.8
    ArrowFontSize 10
    ArrowFontColor #000000
    LifeLineBorderColor #444444
    LifeLineBackgroundColor #FFFFFF
    ParticipantBorderColor #000000
    ParticipantBackgroundColor #FFFFFF
    ParticipantFontColor #000000
    ParticipantFontSize 11
    ParticipantBorderThickness 0.8
    ActorBorderColor #000000
    ActorBackgroundColor #FFFFFF
    ActorFontColor #000000
    GroupBorderColor #000000
    GroupBackgroundColor #FFFFFF
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
    GroupBodyBackgroundColor transparent
    DividerBorderColor #000000
    DividerBorderThickness 0.8
}

skinparam titleBorderRoundCorner 12
skinparam titleBorderThickness 1
skinparam titleBorderColor #000000
skinparam titleBackgroundColor #FFFFFF
skinparam titleFontSize 11
skinparam titleFontColor #000000
skinparam titleFontStyle bold

actor " " as User
participant "DISCUSS Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

User -> UI: Open notifications
activate UI

par Load notification page
    UI -> App: GET /notifications?page={page}&size={size}&unreadOnly={value}
    activate App
    App -> DB: Find notifications for current recipient
    activate DB
    DB --> App: Notification page
deactivate DB
    App --> UI: 200 OK (PageResponseDTO<NotificationResponseDTO>)
deactivate App
and Load unread summary
    UI -> App: GET /notifications/unread-count
    activate App
    App -> DB: Summarize unread and latest markers
    activate DB
    DB --> App: unreadCount, totalCount, latestId, lastReadAt
deactivate DB
    App --> UI: 200 OK (UnreadCountResponse)
deactivate App
end

UI --> User: Display notification list and unread badge
deactivate UI
@enduml
```

1. `GET /notifications` returns the current user's page in newest-first order. `unreadOnly=true` filters to unread items; notification types can also be excluded.
2. `GET /notifications/unread-count` returns `unreadCount`, `totalCount`, `latestId` and `lastReadAt` for the current user.
3. Both endpoints scope results to the signed-in recipient.

## 3. Mark or Delete Notifications

The user marks one notification or all notifications as read, or removes all read notifications. Each operation is limited to the current user's records.

```plantuml
@startuml
title Mark or Delete Notifications

hide footbox
skinparam shadowing false
skinparam backgroundColor #FFFFFF
skinparam defaultFontName Arial
skinparam defaultFontSize 11
skinparam roundCorner 0
skinparam maxMessageSize 260
skinparam sequenceMessageAlign center
skinparam responseMessageBelowArrow false
skinparam ParticipantPadding 25
skinparam BoxPadding 10

skinparam sequence {
    ArrowColor #000000
    ArrowThickness 0.8
    ArrowFontSize 10
    ArrowFontColor #000000
    LifeLineBorderColor #444444
    LifeLineBackgroundColor #FFFFFF
    ParticipantBorderColor #000000
    ParticipantBackgroundColor #FFFFFF
    ParticipantFontColor #000000
    ParticipantFontSize 11
    ParticipantBorderThickness 0.8
    ActorBorderColor #000000
    ActorBackgroundColor #FFFFFF
    ActorFontColor #000000
    GroupBorderColor #000000
    GroupBackgroundColor #FFFFFF
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
    GroupBodyBackgroundColor transparent
    DividerBorderColor #000000
    DividerBorderThickness 0.8
}

skinparam titleBorderRoundCorner 12
skinparam titleBorderThickness 1
skinparam titleBorderColor #000000
skinparam titleBackgroundColor #FFFFFF
skinparam titleFontSize 11
skinparam titleFontColor #000000
skinparam titleFontStyle bold

actor " " as User
participant "DISCUSS Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

User -> UI: Mark notifications read or clear read items
activate UI

alt Mark one notification as read
    UI -> App: PUT /notifications/{notificationId}/read
    activate App
    App -> DB: Update readAt for owned notification
    activate DB
    DB --> App: Ownership and update result
deactivate DB

    alt Notification belongs to current user
        App --> UI: 204 No Content
        UI --> User: Display notification as read
    else Notification is not found for current user
        App --> UI: 404 Not Found
        UI --> User: Keep notification unavailable
    end
else Mark all notifications as read
    UI -> App: PUT /notifications/read-all
    activate App
    App -> DB: Mark current user's notifications read
    activate DB
    DB --> App: Read markers updated
deactivate DB
    App --> UI: 204 No Content
    UI --> User: Display all notifications as read
else Delete read notifications
    UI -> App: DELETE /notifications/read
    activate App
    App -> DB: Delete current user's read notifications
    activate DB
    DB --> App: Read notifications deleted
deactivate DB
    App --> UI: 204 No Content
    UI --> User: Refresh notification list
end

deactivate App
deactivate UI
@enduml
```

1. `PUT /notifications/{notificationId}/read` marks a notification read when it belongs to the current user; otherwise it returns not found.
2. `PUT /notifications/read-all` marks all of the user's notifications read.
3. `DELETE /notifications/read` removes only that user's read notifications. Successful changes publish a WebSocket sync signal when needed.

## 4. Community Notification Preferences

A current member reads or changes whether they receive notifications for new posts in a community.

```plantuml
@startuml
title Community Notification Preferences

hide footbox
skinparam shadowing false
skinparam backgroundColor #FFFFFF
skinparam defaultFontName Arial
skinparam defaultFontSize 11
skinparam roundCorner 0
skinparam maxMessageSize 260
skinparam sequenceMessageAlign center
skinparam responseMessageBelowArrow false
skinparam ParticipantPadding 25
skinparam BoxPadding 10

skinparam sequence {
    ArrowColor #000000
    ArrowThickness 0.8
    ArrowFontSize 10
    ArrowFontColor #000000
    LifeLineBorderColor #444444
    LifeLineBackgroundColor #FFFFFF
    ParticipantBorderColor #000000
    ParticipantBackgroundColor #FFFFFF
    ParticipantFontColor #000000
    ParticipantFontSize 11
    ParticipantBorderThickness 0.8
    ActorBorderColor #000000
    ActorBackgroundColor #FFFFFF
    ActorFontColor #000000
    GroupBorderColor #000000
    GroupBackgroundColor #FFFFFF
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
    GroupBodyBackgroundColor transparent
    DividerBorderColor #000000
    DividerBorderThickness 0.8
}

skinparam titleBorderRoundCorner 12
skinparam titleBorderThickness 1
skinparam titleBorderColor #000000
skinparam titleBackgroundColor #FFFFFF
skinparam titleFontSize 11
skinparam titleFontColor #000000
skinparam titleFontStyle bold

actor " " as User
participant "DISCUSS Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

User -> UI: Open community notification settings
activate UI
UI -> App: GET /communities/{name}/notification-preferences
activate App
App -> DB: Resolve active community and verify membership
activate DB
DB --> App: Membership and saved preference
deactivate DB

alt User is an active community member
    App --> UI: 200 OK (newPostEnabled)
    UI --> User: Display current preference

    User -> UI: Enable or disable new post notifications
    UI -> App: PUT /communities/{name}/notification-preferences\n(newPostEnabled)
    App -> DB: Save preference for current user and community
    activate DB
    DB --> App: Preference saved
    deactivate DB
    App --> UI: 200 OK (PreferenceResponse)
    UI --> User: Display updated preference
else Community is missing or user is not a member
    App --> UI: throw COMMUNITY_NOT_FOUND or ACTIVE_MEMBERSHIP_REQUIRED
    UI --> User: Display that settings are unavailable
end

deactivate App
deactivate UI
@enduml
```

1. `GET /communities/{name}/notification-preferences` returns `newPostEnabled`, defaulting to enabled when there is no saved preference.
2. `PUT` on the same endpoint saves the member's preference and returns the new value.
3. Both operations require active community membership.

## Implementation references

- [Notification controllers](../../backend/src/main/java/com/discuss/discuss/controller/notification/)
- [Notification and Outbox services](../../backend/src/main/java/com/discuss/discuss/service/notification/)
- [Frontend notification event connector](../../frontend/src/utils/connectNotificationEvents.ts)
- [Realtime architecture](../integration/REALTIME_COMMUNICATION.md)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
