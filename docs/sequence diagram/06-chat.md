# Module 6 — Chat

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | WebSocket event channel; MinIO object storage for attachments |
| Storage | Database and MinIO |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–05 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Open and decide chat requests, send/receive messages, read history, and manage conversation/privacy settings |

`DISCUSS Service` is the backend API boundary. Internal classes such as `ChatRequestService`, `ChatMessageService`, `ChatConversationService`, `ChatAccess`, repositories and mappers are shown through service calls, not separate lifelines. Database, MinIO and the WebSocket event channel are shown where relevant. Chat message events are best-effort sync signals; they do not use the notification Outbox. Diagrams use `rule_sd.md` and the Module 01 format.

## 1. Send a Chat Request

A user starts a direct conversation by sending a first text message to another active user. The service checks self-messaging, blocks and the recipient's privacy setting, then creates a conversation and accepted request when needed.

```plantuml
@startuml
title Send a Chat Request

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

User -> UI: Open chat with a user and send the first message
activate UI

UI -> App: POST /chat/requests\n(username, text, clientId)
activate App

App -> App: Resolve active recipient and validate request
App -> DB: Lock user pair and check block records
activate DB
DB --> App: Pair and block status
deactivate DB

alt User is messaging themself or either user blocked the other
    App --> UI: throw CANNOT_MESSAGE_SELF or MESSAGING_UNAVAILABLE
    UI --> User: Display that the conversation is unavailable
else Existing conversation is available
    App -> DB: Find direct conversation by normalized user pair
    activate DB
    DB --> App: Existing conversation or none
    deactivate DB

    alt Direct conversation already exists
        App -> App: Send first message through existing conversation
        App -> DB: Save message with clientId idempotency key
        activate DB
        DB --> App: Message saved or existing message
        deactivate DB
        App --> UI: 200 OK (ChatThreadResponseDTO)
        App -> Socket: Publish chat-message sync event
        UI --> User: Display conversation and sent message

    else Recipient allows new conversations
        App -> DB: Create direct conversation, participants,\nACCEPTED request and first message
        activate DB
        DB --> App: Conversation and message saved
        deactivate DB
        App --> UI: 200 OK (ChatThreadResponseDTO)
        App -> Socket: Publish chat and chat-message sync events
        UI --> User: Display new conversation

    else Recipient does not allow new conversations
        App --> UI: throw MESSAGING_UNAVAILABLE
        UI --> User: Display that new messages are unavailable
    end
end

deactivate App
deactivate UI
@enduml
```

1. The UI sends `POST /chat/requests` with `username`, `text` and a client-generated `clientId`.
2. The backend checks that the recipient is active, the users are different, and neither has blocked the other. If a direct conversation already exists, it sends into that conversation.
3. Otherwise, it checks the recipient's `allowRequests` setting. If allowed, it creates the conversation, participants, an accepted request and the first message.
4. The response is `200 OK`. The WebSocket event is a sync signal; the frontend uses REST to refresh thread/history. Reusing the same `clientId` prevents duplicate message creation.

## 2. Handle a Chat Request

The recipient accepts or rejects a pending request. The sender may withdraw it. Only the permitted participant can make each decision, and the request must still be pending.

```plantuml
@startuml
title Handle a Chat Request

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

User -> UI: Accept, reject or withdraw a chat request
activate UI

UI -> App: PATCH /chat/{id}/request\n(status = ACCEPTED, REJECTED or WITHDRAWN)
activate App

App -> DB: Verify conversation membership and lock participants
activate DB
DB --> App: Request participants and current status
deactivate DB

alt Recipient accepts a pending request
    App -> DB: Set request status ACCEPTED
    activate DB
    DB --> App: Request accepted
    deactivate DB
    App -> Socket: Publish chat sync event to both participants
    App --> UI: 200 OK (ChatThreadResponseDTO)
    UI --> User: Open accepted conversation
else Recipient rejects a pending request
    App -> DB: Set request status REJECTED
    activate DB
    DB --> App: Request rejected
    deactivate DB
    App -> Socket: Publish chat sync event to both participants
    App --> UI: 200 OK (ChatThreadResponseDTO)
    UI --> User: Display rejected request state
else Sender withdraws a pending request
    App -> DB: Set request status WITHDRAWN
    activate DB
    DB --> App: Request withdrawn
    deactivate DB
    App -> Socket: Publish chat sync event to both participants
    App --> UI: 200 OK (ChatThreadResponseDTO)
    UI --> User: Display withdrawn request state
else Actor is not allowed or request is not pending
    App --> UI: throw REQUEST_ACTION_FORBIDDEN or REQUEST_NOT_PENDING
    UI --> User: Display that the request cannot be changed
end

deactivate App
deactivate UI
@enduml
```

1. The client sends `PATCH /chat/{id}/request` with a request status.
2. The recipient may choose `ACCEPTED` or `REJECTED`; only the sender may choose `WITHDRAWN`.
3. The service checks membership, blocks and pending status, saves the decision, then publishes a best-effort `chat` event. Invalid actor/status combinations return an error.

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

## 4. Read Message History and Mark Messages as Read

A conversation member loads the latest history or older messages before an ID. As the user reads incoming messages, the client advances the conversation read-through marker.

```plantuml
@startuml
title Read Message History and Mark Messages as Read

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

User -> UI: Open a conversation
activate UI

UI -> App: GET /chat/{id}/messages?before={beforeId}
activate App
App -> DB: Verify conversation member and load chat request
activate DB
DB --> App: Membership and request
deactivate DB
App -> DB: Load up to 30 messages before the requested ID
activate DB
DB --> App: Messages, attachments, reactions and peer read marker
deactivate DB
App --> UI: 200 OK (List<ChatMessageResponseDTO>)
UI --> User: Display message history
deactivate App

opt User reads newer incoming messages
    UI -> App: PUT /chat/{id}/read (through = messageId)
    activate App
    App -> DB: Verify member and update read-through marker
    activate DB
    DB --> App: Read marker updated
    deactivate DB
    App -> Socket: Publish chat-read sync event
    App --> UI: 204 No Content
    deactivate App
    Socket -> UI: Notify other participant of read progress
end

opt User loads older messages
    User -> UI: Scroll to older messages
    UI -> App: GET /chat/{id}/messages?before={oldestLoadedId}
    activate App
    App -> DB: Load next history page before ID
    activate DB
    DB --> App: Earlier messages
    deactivate DB
    App --> UI: 200 OK (message list)
    deactivate App
    UI --> User: Append earlier messages
end

deactivate UI
@enduml
```

1. `GET /chat/{id}/messages` returns up to 30 messages before the `before` ID. The current user's membership is checked, and attachments, reactions and the peer's read marker are included.
2. When incoming messages are read, `PUT /chat/{id}/read` advances the `through` marker and returns `204 No Content`.
3. A `chat-read` event is sent as a best-effort update for the other participant; reconnects and missed events are reconciled through REST.

## 5. Manage Conversations and Privacy Settings

The user lists conversations and changes pinned/hidden/muted preferences, incoming request privacy, or a block for another user.

```plantuml
@startuml
title Manage Conversations and Privacy Settings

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

User -> UI: Open chat settings
activate UI

UI -> App: GET /chat
activate App
App -> DB: Load current user's conversation memberships
activate DB
DB --> App: Conversation threads and preferences
deactivate DB
App --> UI: 200 OK (conversation list)
UI --> User: Display conversations

opt Update conversation preferences
    User -> UI: Pin, hide or mute a conversation
    UI -> App: PATCH /chat/{id}/preferences (pinned, hidden, muted)
    App -> DB: Verify membership and save supplied preferences
    activate DB
    DB --> App: Preferences updated
    deactivate DB
    App --> UI: 200 OK (ChatThreadResponseDTO)
    UI --> User: Display updated conversation state
end

opt Change incoming chat request privacy
    UI -> App: GET /chat/privacy
    App --> UI: 200 OK (allowRequests)
    User -> UI: Toggle whether new requests are allowed
    UI -> App: PUT /chat/privacy (allowRequests)
    App -> DB: Save current user's incoming request setting
    activate DB
    DB --> App: Setting saved
    deactivate DB
    App --> UI: 204 No Content
    UI --> User: Display saved privacy setting
end

opt Block or unblock a chat participant
    User -> UI: Block or unblock a user
    alt Block user
        UI -> App: PUT /chat/blocks/{username}
    else Unblock user
        UI -> App: DELETE /chat/blocks/{username}
    end
    App -> DB: Save or remove directed block record
    activate DB
    DB --> App: Block state updated
    deactivate DB
    App --> UI: 204 No Content
    UI --> User: Display updated block state
end

deactivate App
deactivate UI
@enduml
```

1. `GET /chat` lists the current user's threads. `PATCH /chat/{id}/preferences` updates supplied `pinned`, `hidden` or `muted` values.
2. `GET` and `PUT /chat/privacy` read and update whether the current user accepts new chat requests.
3. `PUT /chat/blocks/{username}` creates a directed block; `DELETE` removes it. A block prevents new communication in either direction while it exists.

## Implementation references

- [Backend chat controllers](../../backend/src/main/java/com/discuss/discuss/controller/chat/)
- [Backend chat services](../../backend/src/main/java/com/discuss/discuss/service/chat/)
- [Frontend chat service](../../frontend/src/services/chatService.ts)
- [WebSocket and Outbox behavior](../integration/REALTIME_COMMUNICATION.md)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
