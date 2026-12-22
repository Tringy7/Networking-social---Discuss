## 3. Create a Post

A signed-in community member submits a text post, optionally with images. The service validates the post and media references, stores uploaded media, saves the post and queues a post-created event.

```plantuml
@startuml
title Create a Post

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

User -> UI: Compose a post and click "Publish"
activate UI

UI -> UI: Validate title, content and selected media
UI -> App: POST /posts (multipart post JSON and files)
activate App

App -> App: Validate request, TEXT type and non-empty content or media
App -> DB: Resolve active community and verify membership
activate DB
DB --> App: Community and active membership

deactivate DB

alt Request is invalid or user lacks membership
    App --> UI: throw validation, unsupported type or membership error
    UI --> User: Display the relevant error
else Request and membership are valid
    App -> MinIO: Process and store uploaded post images
    activate MinIO
    MinIO --> App: Stored image object keys
    deactivate MinIO

    App -> DB: Save published post and content
    activate DB
    DB --> App: Post and content saved

    App -> DB: Save post media references
    DB --> App: Media references saved
    deactivate DB

    App -> Outbox: Save POST_CREATED notification event
    activate Outbox
    Outbox --> App: Event queued
    deactivate Outbox

    App --> UI: 201 Created (PostResponseDTO)
    UI --> User: Display published post
end

deactivate App
deactivate UI
@enduml
```

1. The interface sends `POST /posts` as multipart data with a JSON `post` part and optional `files` parts.
2. The backend accepts only `TEXT` posts, requires content or media, checks active community membership, and validates media references. A post supports up to 20 media items; media sizes and image format are checked by the media pipeline.
3. The service stores uploaded images, persists the published post/content/media references, and saves a `POST_CREATED` notification event to the Outbox. It returns `201 Created`.
