# Module 8 — Reports and Administration

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App and Admin Web App (React) |
| Main service | DISCUSS Service |
| External services | Notification Outbox worker for report events |
| Storage | Database |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–07 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Submit/process reports; manage users, content, categories, reputation and audit logs |

Admin APIs require the `ADMIN` role. Community report review is limited to Owner/Moderator roles and POST/COMMENT reports from that community. Internal services and repositories are represented within `DISCUSS Service`.

## 1. Submit a Report

A signed-in user reports a target. The backend checks visibility, duplicates and request fields before saving.


```plantuml
@startuml
title Submit a Report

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
participant "Outbox" as Outbox

User -> UI: Submit report
activate UI
UI -> App: POST /reports (targetType, targetId, reason, description)
activate App
App -> App: Validate request and resolve visible target
App -> DB: Check existing pending report and save report
activate DB
DB --> App: Report saved or duplicate pending report
deactivate DB
alt Valid target with no pending duplicate
    App -> Outbox: Save REPORT_SUBMITTED event
    activate Outbox
    Outbox --> App: Event queued
    deactivate Outbox
    App --> UI: 201 Created (ReportResponseDTO)
    UI --> User: Display report submitted
else Invalid or duplicate report
    App --> UI: throw REPORT_NOT_FOUND or DUPLICATE_PENDING_REPORT (409)
    UI --> User: Display the relevant error
end
deactivate App
deactivate UI
@enduml
```

1. `POST /reports` supports POST, COMMENT, COMMUNITY and MESSAGE targets. OTHER reasons require a description; descriptions are limited to 2,000 characters.
2. The service verifies target visibility and rejects a duplicate pending report by the same reporter. It saves the report and an Outbox event, then returns `201 Created`.

## 2. Process Reports

An Admin handles system-wide reports; community staff handle POST/COMMENT reports scoped to their community.


```plantuml
@startuml
title Process Reports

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB
participant "Outbox" as Outbox

Admin -> UI: Open report queue
activate UI
UI -> App: GET /admin/reports?type={type}&status=PENDING
activate App
App -> DB: Verify ADMIN role and load report page
activate DB
DB --> App: Pending report page
deactivate DB
App --> UI: 200 OK (report page)
UI --> Admin: Display reports

Admin -> UI: Resolve or reject with resolution note
UI -> App: PATCH /admin/reports/{type}/{id}/resolve or /reject
App -> DB: Lock report and verify PENDING status
activate DB
DB --> App: Report and current status
alt Report is pending
    App -> DB: Save status, reviewer, note and action
    DB --> App: Decision saved
    deactivate DB
    App -> Outbox: Save REPORT_REVIEWED event
    activate Outbox
    Outbox --> App: Event queued
    deactivate Outbox
    App --> UI: 200 OK (ReportResponseDTO)
    UI --> Admin: Display review result
else Report is missing or already handled
    App --> UI: throw REPORT_NOT_FOUND or REPORT_ALREADY_HANDLED
    UI --> Admin: Display that report cannot be reviewed
end
deactivate App

group Community Owner/Moderator reviews a POST or COMMENT report
    Admin -> UI: Review report as community staff
    UI -> App: PATCH /communities/{name}/reports/{type}/{id}/resolve or /reject
    activate App
    App -> DB: Verify Owner/Moderator and community match
    activate DB
    DB --> App: Scoped report and membership
    App -> DB: Save decision and activity log
    DB --> App: Decision recorded
    deactivate DB
    App --> UI: 200 OK (ReportResponseDTO)
    deactivate App
    UI --> Admin: Display review result
end
deactivate UI
@enduml
```

1. Admins list, inspect and review reports through `/admin/reports` and its detail/target/review endpoints. A nonblank resolution note is required; only pending reports can be handled.
2. Community review permits Owner/Moderator and only POST/COMMENT reports belonging to the named community. It records the decision and queues the reporter notification.

## 3. Manage Users

An Admin searches/filters users, then changes account status when needed.


```plantuml
@startuml
title Manage Users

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

Admin -> UI: Open user management
activate UI
UI -> App: GET /admin/users/search?search={term}&page={page}&size={size}
activate App
App -> DB: Verify ADMIN role and search username or email
activate DB
DB --> App: User page
deactivate DB
App --> UI: 200 OK (PageResponseDTO<UserItem>)
UI --> Admin: Display users

opt Lock or unlock an account
    Admin -> UI: Change account status
    alt Lock active user
        UI -> App: PATCH /admin/users/{userId}/lock
    else Unlock locked user
        UI -> App: PATCH /admin/users/{userId}/unlock
    end
    App -> DB: Validate transition and update status
    activate DB
    DB --> App: User status updated
    App -> DB: Record LOCK_USER or UNLOCK_USER activity
    DB --> App: Activity recorded
    deactivate DB
    App --> UI: 200 OK
    UI --> Admin: Display updated status
end
deactivate App
deactivate UI
@enduml
```

1. `/admin/users` and `/admin/users/search` return paginated results with optional status/role filters; search matches username or email.
2. Lock/unlock routes validate the status transition; the Admin cannot lock their own account. Changes are recorded in the activity log.

## 4. Moderate Posts and Communities

An Admin searches posts or communities and removes/restores posts or locks/unlocks communities.


```plantuml
@startuml
title Moderate Posts and Communities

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

Admin -> UI: Open moderation tools
activate UI
alt Moderate posts
    UI -> App: GET /admin/posts/search?search={term}&page={page}
    activate App
    App -> DB: Verify ADMIN role and search posts
    activate DB
    DB --> App: Post page
    deactivate DB
    App --> UI: 200 OK (post page)
    UI --> Admin: Display posts
    Admin -> UI: Remove or restore post
    alt Remove
        UI -> App: DELETE /admin/posts/{id}
    else Restore moderation removal
        UI -> App: PATCH /admin/posts/{id}/restore
    end
    App -> DB: Apply post moderation status change
    activate DB
    DB --> App: Post updated
    deactivate DB
    App --> UI: 200 OK
    UI --> Admin: Display result
else Moderate communities
    UI -> App: GET /admin/communities/search?search={term}&page={page}
    activate App
    App -> DB: Verify ADMIN role and search communities
    activate DB
    DB --> App: Community page
    deactivate DB
    App --> UI: 200 OK (community page)
    UI --> Admin: Display communities
    Admin -> UI: Lock or unlock community
    alt Lock
        UI -> App: PATCH /admin/communities/{id}/lock
    else Unlock
        UI -> App: PATCH /admin/communities/{id}/unlock
    end
    App -> DB: Update community status
    activate DB
    DB --> App: Status updated
    deactivate DB
    App --> UI: 200 OK
    UI --> Admin: Display result
end
deactivate App
deactivate UI
@enduml
```

1. Post routes support listing/search, `DELETE /admin/posts/{id}` for removal and `PATCH /admin/posts/{id}/restore` for eligible moderation removals.
2. Community routes support listing/search and `/lock` or `/unlock` status changes. All operations require Admin role and use domain services.

## 5. Manage Categories

An Admin lists categories and creates, updates or deletes one that is not in use.


```plantuml
@startuml
title Manage Categories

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

Admin -> UI: Open category management
activate UI
UI -> App: GET /admin/categories
activate App
App -> DB: Verify ADMIN role and load categories
activate DB
DB --> App: Category list
deactivate DB
App --> UI: 200 OK (category list)
UI --> Admin: Display categories

alt Create category
    UI -> App: POST /admin/categories (name, slug)
    App -> DB: Check unique name/slug and save
    activate DB
    DB --> App: Category created
    deactivate DB
    App --> UI: 201 Created (CategoryResponseDTO)
else Update category
    UI -> App: PATCH /admin/categories/{id}
    App -> DB: Check uniqueness and update
    activate DB
    DB --> App: Category updated
    deactivate DB
    App --> UI: 200 OK (CategoryResponseDTO)
else Delete unused category
    UI -> App: DELETE /admin/categories/{id}
    App -> DB: Verify not in use and delete
    activate DB
    DB --> App: Category deleted
    deactivate DB
    App --> UI: 204 No Content
end
UI --> Admin: Refresh category list
deactivate App
deactivate UI
@enduml
```

1. `GET /admin/categories` lists categories. `POST` creates and `PATCH /{id}` updates; name/slug conflicts are rejected.
2. `DELETE /{id}` removes an unused category and returns `204 No Content`; categories referenced by communities cannot be deleted.

## 6. Manage Reputation Points

The Admin updates three strictly increasing positive thresholds.


```plantuml
@startuml
title Manage Reputation Points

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

Admin -> UI: Open reputation settings
activate UI
UI -> App: GET /admin/reputation/thresholds
activate App
App -> DB: Load thresholds
activate DB
DB --> App: Current thresholds
deactivate DB
App --> UI: 200 OK (ReputationThresholdsDTO)
UI --> Admin: Display values

Admin -> UI: Edit thresholds and save
UI -> UI: Validate positive, increasing values
UI -> App: PUT /admin/reputation/thresholds (contributor, trusted, highlyTrusted)
App -> DB: Save new thresholds
activate DB
DB --> App: Thresholds saved
App -> DB: Record UPDATE_REPUTATION_THRESHOLDS activity
DB --> App: Activity recorded
deactivate DB
App --> UI: 200 OK (ReputationThresholdsDTO)
UI --> Admin: Display saved values
deactivate App
deactivate UI
@enduml
```

1. `GET /admin/reputation/thresholds` returns current thresholds. `PUT` validates positive integer values and strict ascending order, then saves them.
2. The update is written to the Admin activity log.

## 7. Administration Overview and Activity Logs

The dashboard loads counts and recent audit entries.


```plantuml
@startuml
title Administration Overview and Activity Logs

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

actor " " as Admin
participant "DISCUSS Admin Web App" as UI
participant "DISCUSS Service" as App
participant "Database" as DB

Admin -> UI: Open administration dashboard
activate UI
par Load dashboard statistics
    UI -> App: GET /admin/stats
    activate App
    App -> DB: Count users, communities, posts and comments
    activate DB
    DB --> App: Status counts
    deactivate DB
    App --> UI: 200 OK (Data<Stats>)
    deactivate App
and Load activity logs
    UI -> App: GET /admin/activity-logs?page={page}&size={size}
    activate App
    App -> DB: Query activity log page with optional filters
    activate DB
    DB --> App: Activity log page
    deactivate DB
    App --> UI: 200 OK (PageResponseDTO<AdminActivityLogResponseDTO>)
    deactivate App
end
UI --> Admin: Display overview and activity
deactivate UI
@enduml
```

1. `GET /admin/stats` returns counts for users, communities, posts and comments.
2. `GET /admin/activity-logs` returns newest-first pages and accepts actor, action and target filters. Both require Admin role.

## Implementation references

- [Admin controllers](../../backend/src/main/java/com/discuss/discuss/controller/admin/)
- [Report controller](../../backend/src/main/java/com/discuss/discuss/controller/report/ReportController.java)
- [Admin services](../../backend/src/main/java/com/discuss/discuss/service/admin/)
- [Report review service](../../backend/src/main/java/com/discuss/discuss/service/report/ReportReviewService.java)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
