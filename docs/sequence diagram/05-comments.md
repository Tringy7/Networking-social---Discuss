# Module 5 — Comments

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | MinIO object storage for comment attachments; Outbox notification processing |
| Storage | Database and MinIO |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–04 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Load, create/reply, edit/delete, and vote on comments |

`DISCUSS Service` represents the backend API boundary and contains controllers and internal services. Internal classes such as `CommentService`, `CommentQueryService`, `CommentSupport`, `CommentAttachmentService`, repositories and mappers are not separate lifelines; meaningful work is represented as self-calls. Database, MinIO and Outbox processing are shown when relevant. Diagrams follow `rule_sd.md` and the format of Modules 01–04.

## 1. Load Comments

The user opens a post's comment section. The service checks that the post is published and readable, then returns its comments in chronological order with attachment and vote data.

```plantuml
@startuml
title Load Comments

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

User -> UI: Open the comments for a post
activate UI

UI -> App: GET /posts/{postId}/comments
activate App

App -> DB: Find published post and verify read access
activate DB
DB --> App: Post and community visibility

deactivate DB

alt Post is readable
    App -> DB: Load comments by creation time and ID
    activate DB
    DB --> App: Comment list

    App -> DB: Load attachments and vote details for comments
    activate DB
    DB --> App: Comment attachments, scores and user votes
    deactivate DB

    App --> UI: 200 OK (List<CommentResponseDTO>)
    UI --> User: Display comment thread
else Post is unavailable or private to another member
    App --> UI: throw POST_NOT_FOUND (404)
    UI --> User: Display "Comments are unavailable."
end

deactivate App
deactivate UI
@enduml
```

1. The interface calls `GET /posts/{postId}/comments` when the comment section opens.
2. The backend requires a published post that the current user can read, then returns comments ordered by creation time and ID, including attachment and vote information.
3. A missing or unreadable post returns `POST_NOT_FOUND (404)`. This endpoint returns a list and does not use pagination.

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

## 3. Edit or Delete a Comment

The author edits their visible comment. The author may delete it, and a community moderator/owner or admin may also remove it. Deletion is soft: the content becomes `[deleted]` and the status changes to `DELETED`.

```plantuml
@startuml
title Edit or Delete a Comment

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

User -> UI: Edit or delete a comment
activate UI

alt Edit a comment
    UI -> App: PATCH /comments/{id} (content)
    activate App

    App -> DB: Find visible comment and available post
    activate DB
    DB --> App: Comment and author
    deactivate DB

    alt Current user is the author
        App -> App: Check comment permission in community
        App -> DB: Save updated comment content
        activate DB
        DB --> App: Comment updated
        deactivate DB
        App --> UI: 200 OK (CommentResponseDTO)
        UI --> User: Display updated comment
    else Current user is not the author
        App --> UI: throw COMMENT_EDIT_FORBIDDEN (403)
        UI --> User: Display "Only the author can edit this comment."
    end

else Delete a comment
    UI -> App: DELETE /comments/{id}
    activate App
    App -> DB: Find visible comment and resolve user role
    activate DB
    DB --> App: Comment author and community
    deactivate DB

    alt User is the author
        App -> DB: Set status DELETED and content to [deleted]
        activate DB
        DB --> App: Comment deleted
        deactivate DB
        App --> UI: 200 OK
        UI --> User: Display deleted comment state
    else User is moderator, owner or admin
        App -> DB: Verify moderation permission
        activate DB
        DB --> App: Permission granted
        App -> DB: Set status DELETED and content to [deleted]
        DB --> App: Comment deleted
        deactivate DB
        App --> UI: 200 OK
        UI --> User: Display deleted comment state
    else User has no permission
        App --> UI: throw MODERATOR_OR_OWNER_REQUIRED (403)
        UI --> User: Display "You cannot delete this comment."
    end
end

deactivate App
deactivate UI
@enduml
```

1. Editing uses `PATCH /comments/{id}`. Only the author can edit a visible comment; the post must remain available and the user must retain comment permission.
2. Deleting uses `DELETE /comments/{id}`. It marks the comment `DELETED`, replaces its content with `[deleted]` and records the deletion time.
3. The author can delete their own comment. A moderator or owner of the post's community, or an admin, can remove another user's comment.

## 4. Vote on a Comment

The user sets or changes an upvote/downvote, or removes their vote. The service checks that the comment and its post are visible and readable before updating the vote record.

```plantuml
@startuml
title Vote on a Comment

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

User -> UI: Choose upvote, downvote or remove vote
activate UI

alt Set or change a vote
    UI -> App: PUT /comments/{id}/vote (type = UP or DOWN)
    activate App
else Remove a vote
    UI -> App: DELETE /comments/{id}/vote
    activate App
end

App -> DB: Find visible comment and available post
activate DB
DB --> App: Comment and post state

deactivate DB

App -> App: Verify current user can read the post

alt Comment and post are readable
    App -> DB: Create, update or remove current user's vote
    activate DB
    DB --> App: Updated vote score and user vote
    deactivate DB

    App --> UI: 200 OK (CommentResponseDTO)
    UI --> User: Display updated vote state
else Comment is missing or post is unavailable or unreadable
    App --> UI: throw COMMENT_NOT_FOUND or POST_NOT_FOUND (404)
    UI --> User: Display "Comment is unavailable."
end

deactivate App
deactivate UI
@enduml
```

1. `PUT /comments/{id}/vote` creates or updates the current user's `UP` or `DOWN` vote.
2. `DELETE /comments/{id}/vote` removes the vote when present.
3. Both operations require a visible comment on an available post that the user can read. The response includes the updated comment vote score and current user's vote.

## Implementation references

- [Backend comment controllers](../../backend/src/main/java/com/discuss/discuss/controller/comment/)
- [Backend comment services](../../backend/src/main/java/com/discuss/discuss/service/comment/)
- [Backend comment DTOs](../../backend/src/main/java/com/discuss/discuss/dto/comment/)
- [Frontend comment service and UI](../../frontend/src/services/index.ts) and [CommentSection](../../frontend/src/components/comment/CommentSection.tsx)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
