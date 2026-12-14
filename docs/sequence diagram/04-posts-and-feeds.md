# Module 4 — Posts and Feeds

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | MinIO object storage; Outbox notification processing for post creation |
| Storage | Database and MinIO |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–03 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Load feeds, view, create, edit, delete/restore, vote on and save posts |

`DISCUSS Service` represents the backend API boundary and contains controllers and internal services. Internal classes such as `PostService`, `PostQueryService`, `PostSupport`, `PostAttachmentService`, repositories and mappers are not separate lifelines; their meaningful work is shown as service self-calls. Database, MinIO and Outbox processing are shown where relevant. Diagrams follow `rule_sd.md` and the format used in Modules 01–03.

## 1. Load and Scroll the Feed

The user loads a feed tab and requests more items while scrolling. The backend returns a page of published posts in active communities, applying private-community membership visibility and the selected tab's ordering.

```plantuml
@startuml
title Load and Scroll the Feed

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

User -> UI: Open the feed
activate UI

UI -> App: GET /posts?tab={tab}&page=0&size=20
activate App

App -> App: Resolve current user and build feed filters
App -> DB: Find visible published posts for active communities\nand calculate page metadata
activate DB
DB --> App: First post page

deactivate DB

App --> UI: 200 OK (PageResponseDTO<PostResponseDTO>)
UI --> User: Display feed items

deactivate App

loop User scrolls and more posts are available
    User -> UI: Scroll to the end of the feed
    UI -> App: GET /posts?tab={tab}&page={nextPage}&size=20
    activate App

    App -> DB: Find next visible post page
    activate DB
    DB --> App: Next post page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<PostResponseDTO>)
    UI --> User: Append feed items
    deactivate App
end

deactivate UI
@enduml
```

1. The interface calls `GET /posts` with the selected tab and page. Valid tabs are `for-you`, `latest`, `popular` and `trending`; page size is limited to 1?100.
2. The backend returns only published posts in active communities that the current user can read. Private community posts require active membership.
3. The interface requests the next page as the user scrolls until the response marks the last page.

## 2. View Post Details

The user opens a post. The service checks that the post is published and readable in its community, then returns post content, media, vote score, comment count and the current user's vote/save state.

```plantuml
@startuml
title View Post Details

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

User -> UI: Open a post
activate UI

UI -> App: GET /posts/{id}
activate App

App -> DB: Find published post and its community
activate DB
DB --> App: Post and community visibility

deactivate DB

alt Post is published and readable
    App -> DB: Load content, media, vote score, comments count\nand current user's vote and save state
    activate DB
    DB --> App: Post detail data
    deactivate DB

    App --> UI: 200 OK (PostResponseDTO)
    UI --> User: Display post details
else Post is unavailable or private to another member
    App --> UI: throw POST_NOT_FOUND (404)
    UI --> User: Display "Post not found."
end

deactivate App
deactivate UI
@enduml
```

1. The interface requests `GET /posts/{id}`.
2. The service returns details only when the post is published, its community is active and the current user can read it. Private community posts are hidden from non-members as `POST_NOT_FOUND`.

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

## 4. Edit a Post

The author replaces the post document, including text, type and media references. The community cannot be changed; the service validates ownership and replaces media references while scheduling removed objects for cleanup after commit.

```plantuml
@startuml
title Edit a Post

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

User -> UI: Edit a post and click "Save changes"
activate UI

UI -> UI: Validate edited content and media
UI -> App: PATCH /posts/{id} (multipart post JSON and files)
activate App

App -> App: Validate request and resolve current user
App -> DB: Find published post and verify author
activate DB
DB --> App: Post and author result

deactivate DB

alt Post is missing or user is not the author
    App --> UI: throw POST_NOT_FOUND (404) or POST_EDIT_FORBIDDEN (403)
    UI --> User: Display the relevant error
else User is the author
    App -> App: Verify community is unchanged and user remains a member
    App -> MinIO: Store newly uploaded images
    activate MinIO
    MinIO --> App: Stored object keys
    deactivate MinIO

    App -> DB: Update post content and replace media references
    activate DB
    DB --> App: Updated post and media
    deactivate DB

    App -> App: Delete removed image objects after transaction commit
    App --> UI: 200 OK (PostResponseDTO)
    UI --> User: Display updated post
end

deactivate App
deactivate UI
@enduml
```

1. The interface sends the full edited document to `PATCH /posts/{id}` as JSON or multipart data. The current frontend uses multipart data.
2. Only the author may edit a published post. The community is immutable and must remain active; the author must still be an active member.
3. The service replaces content and media references, retaining valid existing media and storing newly uploaded images. Removed objects are deleted after the database transaction commits.

## 5. Delete and Restore a Post

The author can move a published post to trash. A moderator, owner or admin may remove a post for moderation. Authors can restore their own eligible deletion; admin restoration is limited to moderation removals and active communities.

```plantuml
@startuml
title Delete and Restore a Post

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

User -> UI: Delete a post or open the post trash
activate UI

alt Author deletes own post
    UI -> App: DELETE /posts/{id}
    activate App

    App -> DB: Lock published post and verify author
    activate DB
    DB --> App: Post and permission result

    alt User is the post author
        App -> DB: Set status DELETED and deletion metadata
        DB --> App: Post moved to trash
        deactivate DB
        App --> UI: 200 OK
        UI --> User: Remove post from feed
    else User is not the post author
        deactivate DB
        App --> UI: throw POST_EDIT_FORBIDDEN (403)
        UI --> User: Display "Only the author can delete this post."
    end

else Restore eligible own post from trash
    UI -> App: POST /posts/{id}/restore
    activate App
    App -> DB: Find deleted post and check author and read access
    activate DB
    DB --> App: Post and restore eligibility

    alt Author can restore the post
        App -> DB: Set status PUBLISHED and clear deletion metadata
        DB --> App: Post restored
        deactivate DB
        App --> UI: 200 OK (PostResponseDTO)
        UI --> User: Display restored post
    else Post is unavailable or not restorable by this user
        deactivate DB
        App --> UI: throw POST_NOT_FOUND (404)
        UI --> User: Display "Post not found or cannot be restored."
    end
end

deactivate App
deactivate UI

opt Moderator or owner removes another author's post
    User -> UI: Remove a post for moderation
    UI -> App: DELETE /posts/{id}
    activate App
    App -> DB: Verify moderator or owner role
    activate DB
    DB --> App: Moderation permission
    App -> DB: Set status DELETED and record moderation removal
    DB --> App: Post moved to trash
    deactivate DB
    App --> UI: 200 OK
    deactivate App
    UI --> User: Display removed post
end

opt Admin deletes or restores a moderation-removed post
    User -> UI: Manage a post in the admin panel
    UI -> App: DELETE /admin/posts/{id} or PATCH /admin/posts/{id}/restore
    activate App
    App -> DB: Verify moderation action and update post status
    activate DB
    DB --> App: Post status updated
    deactivate DB
    App --> UI: 200 OK (admin response)
    deactivate App
    UI --> User: Display updated moderation status
end
@enduml
```

1. An author deletes a published post with `DELETE /posts/{id}`; the service soft-deletes it and records deletion metadata. A non-author receives `POST_EDIT_FORBIDDEN` on this endpoint.
2. A moderator or owner may use the same endpoint to remove another author's post; the removal is marked as a moderation action. Admin deletion uses `DELETE /admin/posts/{id}`.
3. `POST /posts/{id}/restore` restores an eligible deletion by its author. The service requires the post to remain readable and the author to be an active community member.
4. Admin restoration uses `PATCH /admin/posts/{id}/restore` and applies only to moderation removals in active communities.

## 6. Vote on a Post

The user sets an upvote or downvote, changes an existing vote, or removes their vote. The service requires the post to be published and readable, then returns the updated post state and score.

```plantuml
@startuml
title Vote on a Post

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
    UI -> App: PUT /posts/{id}/vote (type = UP or DOWN)
    activate App
else Remove a vote
    UI -> App: DELETE /posts/{id}/vote
    activate App
end

App -> DB: Lock published post and verify read access
activate DB
DB --> App: Post and visibility result

deactivate DB

alt Post is readable
    App -> DB: Create, update or delete current user's vote
    activate DB
    DB --> App: Vote saved and updated score
    deactivate DB

    App --> UI: 200 OK (PostResponseDTO)
    UI --> User: Display updated vote and score
else Post is missing or private to another member
    App --> UI: throw POST_NOT_FOUND (404)
    UI --> User: Display "Post not found."
end

deactivate App
deactivate UI
@enduml
```

1. `PUT /posts/{id}/vote` sets the requested `UP` or `DOWN` vote, creating a vote or changing the existing one.
2. `DELETE /posts/{id}/vote` removes the current user's vote when one exists.
3. Both operations require a published, readable post and return the updated `PostResponseDTO` including vote score and current vote.

## 7. Save or Unsave a Post

The user adds a readable post to or removes it from their saved list. Saving is idempotent, and both operations return the updated post state.

```plantuml
@startuml
title Save or Unsave a Post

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

User -> UI: Save or unsave a post
activate UI

alt Save post
    UI -> App: PUT /posts/{id}/save
    activate App
else Unsave post
    UI -> App: DELETE /posts/{id}/save
    activate App
end

App -> DB: Lock published post and verify read access
activate DB
DB --> App: Post and visibility result

deactivate DB

alt Post is readable
    App -> DB: Create or remove current user's saved-post record
    activate DB
    DB --> App: Saved state updated
    deactivate DB

    App --> UI: 200 OK (PostResponseDTO)
    UI --> User: Display updated saved state
else Post is missing or private to another member
    App --> UI: throw POST_NOT_FOUND (404)
    UI --> User: Display "Post not found."
end

deactivate App
deactivate UI
@enduml
```

1. `PUT /posts/{id}/save` adds the saved-post record if it does not already exist.
2. `DELETE /posts/{id}/save` removes the record if present.
3. Both operations require a published post that the user can read and return the updated `PostResponseDTO`.

## Implementation references

- [Backend post controllers](../../backend/src/main/java/com/discuss/discuss/controller/post/)
- [Backend post services](../../backend/src/main/java/com/discuss/discuss/service/post/)
- [Backend media storage](../../backend/src/main/java/com/discuss/discuss/service/media/)
- [Frontend post service and state](../../frontend/src/services/index.ts) and [usePostStore](../../frontend/src/store/usePostStore.ts)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
