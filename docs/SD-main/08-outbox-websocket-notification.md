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
