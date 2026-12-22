## 6. Review Membership Requests

An owner or moderator lists pending requests and approves or rejects a selected request. Approval creates or reactivates an active member; either decision closes the request and queues a notification event.

```plantuml
@startuml
title Review Membership Requests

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

User -> UI: Open the community join requests
activate UI

UI -> App: GET /communities/{name}/join-requests?page={page}
activate App

App -> App: Resolve active community and current user role
App -> DB: Verify moderator or owner role
activate DB
DB --> App: Current membership role

deactivate DB

alt User is not a moderator or owner
    App --> UI: throw MODERATOR_OR_OWNER_REQUIRED (403)
    UI --> User: Display "You do not have permission to review requests."

else Authorized to review
    App -> DB: Load pending join requests page
    activate DB
    DB --> App: Pending request page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<CommunityJoinRequestDTO>)
    UI --> User: Display pending requests

    User -> UI: Approve or reject a request
    UI -> App: PATCH /communities/{name}/join-requests/{id}\n(approved)
    App -> DB: Find request and verify PENDING status
    activate DB
    DB --> App: Request status and applicant

    alt Request is pending and approved
        App -> DB: Create or reactivate applicant membership
        DB --> App: Membership saved
        App -> DB: Mark request APPROVED
        DB --> App: Request updated
        deactivate DB
        App ->> App: Enqueue COMMUNITY_JOIN_APPROVED event
        App --> UI: 200 OK (CommunityJoinRequestDTO)
        UI --> User: Display approval result

    else Request is pending and rejected
        App -> DB: Mark request REJECTED
        DB --> App: Request updated
        deactivate DB
        App ->> App: Enqueue COMMUNITY_JOIN_REJECTED event
        App --> UI: 200 OK (CommunityJoinRequestDTO)
        UI --> User: Display rejection result

    else Request is already closed or does not exist
        deactivate DB
        App --> UI: throw JOIN_REQUEST_ALREADY_REVIEWED (409) or JOIN_REQUEST_NOT_FOUND (404)
        UI --> User: Display that the request can no longer be reviewed
    end
end

deactivate App
deactivate UI
@enduml
```

1. `GET /communities/{name}/join-requests` returns pending requests by default. The `history=true` query includes previously reviewed requests.
2. Only an owner or moderator of a private community may list or review these requests.
3. `PATCH /communities/{name}/join-requests/{id}` approves or rejects a pending request. Approval creates/reactivates membership; both outcomes update the request and enqueue a notification event. Closed or missing requests return an error.
