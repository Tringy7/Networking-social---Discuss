## 3. Send and Receive Messages

Accepted conversations support WebSocket text messages and REST multipart messages with attachments. The sender receives an acknowledgement; the other participant receives a sync event and loads updated history through REST.

```plantuml
@startuml
title Send and Receive Messages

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
participant "Chat WebSocket" as Socket
participant "MinIO" as MinIO

User -> UI: Send text or choose attachments
activate UI

alt Send a text-only message over WebSocket
    UI -> Socket: chat.send (conversationId, text, clientId, replyToId)
    activate Socket
    Socket -> App: Validate WebSocket identity and send command
    activate App
    App -> DB: Verify accepted conversation and save message
    activate DB
    DB --> App: Message saved
    deactivate DB
    App --> Socket: chat.send.result (message, clientId)
    App -> Socket: Publish chat-message sync event
    deactivate App
    Socket --> UI: Deliver result to sender
    deactivate Socket
    UI --> User: Display sent message
else Send message with attachments over REST
    UI -> App: POST /chat/{id}/messages (multipart text, clientId, files)
    activate App
    App -> App: Validate pair, accepted state, message and files
    App -> DB: Save message and validate reply target
    activate DB
    DB --> App: Message saved
    deactivate DB
    App -> MinIO: Store message attachments
    activate MinIO
    MinIO --> App: Stored attachment metadata
    deactivate MinIO
    App -> DB: Save attachment records
    activate DB
    DB --> App: Attachments saved
    deactivate DB
    App -> Socket: Publish chat-message sync event
    App --> UI: 201 Created (ChatMessageResponseDTO)
    deactivate App
    UI --> User: Display sent message and attachments
end

Socket -> UI: Notify recipient with chat-message event
UI -> App: GET /chat/{id}/messages?before={beforeId}
activate App
App -> DB: Load latest history page and read state
activate DB
DB --> App: Messages, attachments and reactions
deactivate DB
App --> UI: 200 OK (message list)
deactivate App
UI --> User: Display new messages

deactivate UI
@enduml
```

1. Text can be sent over `/chat/events` using `chat.send`; the sender receives `chat.send.result` with the same `clientId` and either the saved message or an error.
2. Files use `POST /chat/{id}/messages` as multipart data. The backend validates the accepted conversation, text/reply target and attachment limits, stores the message and files, then returns `201 Created`.
3. A `chat-message` WebSocket event tells the other participant to reload history over REST. Socket delivery is best effort; persisted messages remain in the database.
