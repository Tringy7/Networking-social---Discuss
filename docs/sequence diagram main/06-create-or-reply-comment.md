## 2. Create or Reply to a Comment

A user submits a comment or a reply, optionally with image/video attachments. Replies use `parentId`, which must point to a visible comment on the same post.

```plantuml
@startuml
title Create or Reply to a Comment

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
participant "MinIO" as MinIO
participant "Outbox" as Outbox

User -> UI: Write a comment or reply and click "Send"
activate UI

UI -> UI: Validate comment text and selected attachments

alt Comment has no attachments
    UI -> App: POST /comments (postId, content, parentId)
    activate App
else Comment includes attachments
    UI -> App: POST /comments (multipart comment JSON and files)
    activate App
end

App -> App: Validate comment content and attachments
App -> DB: Lock post and verify it is available
activate DB
DB --> App: Published post and community

deactivate DB

App -> App: Check comment permission for community

alt Post is unavailable or user lacks comment permission
    App --> UI: throw POST_NOT_FOUND or comment permission error
    UI --> User: Display the relevant error
else Reply parent is missing or belongs to another post
    App -> DB: Find visible parent comment
    activate DB
    DB --> App: Parent comment or not found
    deactivate DB
    App --> UI: throw COMMENT_NOT_FOUND or PARENT_POST_MISMATCH (400)
    UI --> User: Display "This reply target is unavailable."
else Comment is valid
    App -> DB: Save visible comment
    activate DB
    DB --> App: Comment created
    deactivate DB

    opt Attachments were submitted
        App -> MinIO: Process and store comment images or video
        activate MinIO
        MinIO --> App: Stored attachment metadata
        deactivate MinIO
        App -> DB: Save comment attachment records
        activate DB
        DB --> App: Attachments saved
        deactivate DB
    end

    App -> Outbox: Save COMMENT_CREATED notification event
    activate Outbox
    Outbox --> App: Event queued
    deactivate Outbox

    App --> UI: 201 Created (CommentResponseDTO)
    UI --> User: Display the new comment or reply
end

deactivate App
deactivate UI
@enduml
```

1. The frontend calls `POST /comments` with JSON when there are no files, or multipart data with a JSON `comment` part and optional `files` parts when attachments are present.
2. The backend requires non-empty text or at least one attachment, limits text to 10,000 characters, checks post visibility and comment permission, then verifies any `parentId` refers to a visible comment on the same post.
3. The service saves the visible comment, processes attachments through MinIO when present, stores their database references, and writes a `COMMENT_CREATED` event to the Outbox. The response is `201 Created`.
