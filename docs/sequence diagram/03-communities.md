# Module 3 — Communities

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | MinIO for community images; notification processing for membership events |
| Storage | Database and MinIO |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01 and 02 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Explore, create and update communities; join and leave; review join requests; manage members |

`DISCUSS Service` represents the backend API boundary and contains controllers and internal services. Internal classes such as `CommunityService`, `CommunityMemberService`, `CommunityAuthorizationService`, repositories and mappers are not separate lifelines. Their meaningful work is shown as service self-calls. Database, MinIO and notification processing are separate lifelines when relevant. All diagrams follow `rule_sd.md` and the visual format of Module 01.

## 1. Explore Communities

A user opens Explore, optionally filters communities, and browses paginated active communities. The API supports the default listing, category listing and filter search.

```plantuml
@startuml
title Explore Communities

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

User -> UI: Open Explore communities
activate UI

alt Browse all active communities
    UI -> App: GET /communities?page={page}&size={size}
    activate App

    App -> DB: Find active communities and member counts
    activate DB
    DB --> App: Community page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<CommunityPreviewResponseDTO>)
    UI --> User: Display community page

else Browse a category
    UI -> UI: Select a category
    UI -> App: GET /categories/{slug}/communities?page={page}&size={size}
    activate App

    App -> DB: Find active communities for category
    activate DB
    DB --> App: Community page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<CommunityPreviewResponseDTO>)
    UI --> User: Display category results

else Search or filter communities
    UI -> UI: Build community filter query
    UI -> App: GET /communities?filter={filter}&page={page}&size={size}
    activate App

    App -> DB: Find active communities matching filter
    activate DB
    DB --> App: Community page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<CommunityPreviewResponseDTO>)
    UI --> User: Display matching communities
end

deactivate App
deactivate UI
@enduml
```

1. The interface requests a page from `GET /communities`, `GET /categories/{slug}/communities`, or `GET /communities?filter=...` depending on the selected view.
2. The backend restricts results to active communities and returns paginated previews with member counts.

## 2. Create a Community

A signed-in user submits a community name, description, rules, category and visibility. The backend normalizes and checks the name, creates the community and its information, then creates the owner membership.

```plantuml
@startuml
title Create a Community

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

User -> UI: Enter community details and click "Create community"
activate UI

UI -> UI: Validate required fields and input lengths
UI -> App: POST /communities
(name, description, rules, categoryId, visibility)
activate App

App -> App: Validate request and normalize community name
App -> DB: Check reserved and existing community name
activate DB
DB --> App: Name availability

deactivate DB

alt Name is reserved
    App --> UI: throw COMMUNITY_NAME_RESERVED (400)
    UI --> User: Display "This community name is reserved."

else Name is already in use
    App --> UI: throw COMMUNITY_NAME_TAKEN (409)
    UI --> User: Display "This community name is already in use."

else Name is available
    App -> DB: Save community and community information
    activate DB
    DB --> App: Community created

    App -> DB: Create active OWNER membership
    DB --> App: Owner membership created
    deactivate DB

    App --> UI: 201 Created (CommunityDetailResponseDTO)
    UI --> User: Display created community
end

deactivate App
deactivate UI
@enduml
```

1. The interface sends community details to `POST /communities`.
2. The backend trims and lowercases the name, rejects reserved or duplicate names, then saves the community and its information.
3. The creator receives an active `OWNER` membership. The endpoint returns `201 Created` with the community details.

## 3. Update a Community

The community owner changes its description, rules, category or visibility. The backend verifies ownership before saving updates and returning the refreshed details.

```plantuml
@startuml
title Update a Community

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

User -> UI: Edit community settings and click "Save"
activate UI

UI -> UI: Validate community fields
UI -> App: PATCH /communities/{name}\n(description, rules, categoryId, visibility)
activate App

App -> App: Resolve active community and current user
App -> DB: Load community and verify owner membership
activate DB
DB --> App: Community and current role

deactivate DB

alt Community does not exist or is inactive
    App --> UI: throw COMMUNITY_NOT_FOUND (404)
    UI --> User: Display "Community not found."

else Current user is not the owner
    App --> UI: throw OWNER_REQUIRED (403)
    UI --> User: Display "Only the owner can update this community."

else Current user is the owner
    App -> DB: Save community information and settings
    activate DB
    DB --> App: Updated community
    deactivate DB

    App --> UI: 200 OK (CommunityDetailResponseDTO)
    UI --> User: Display updated community
end

deactivate App
deactivate UI
@enduml
```

1. The interface sends changed fields to `PATCH /communities/{name}`.
2. The backend loads the active community and checks that the current user has the `OWNER` role.
3. If authorized, it saves the information and returns `200 OK`; otherwise it returns a not-found or permission error.

## 4. Join or Leave a Public Community

A signed-in user joins an active public community immediately or leaves a public community membership. Leaving as owner transfers ownership to an available successor first.

```plantuml
@startuml
title Join or Leave a Public Community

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

User -> UI: Choose "Join" or "Leave"
activate UI

alt Join a public community
    UI -> App: POST /communities/{name}/members
    activate App

    App -> DB: Load community and current membership
    activate DB
    DB --> App: Community visibility and membership status

    alt Community is public and user can join
        App -> DB: Create or reactivate active membership
        DB --> App: Membership saved
        deactivate DB

        App ->> App: Enqueue COMMUNITY_JOINED notification event
        App --> UI: 201 Created (currentUserRole = MEMBER)
        UI --> User: Display "You joined the community."

    else User is already an active member
        deactivate DB
        App --> UI: throw ALREADY_MEMBER (409)
        UI --> User: Display "You are already a member."

    else User is banned or kicked
        deactivate DB
        App --> UI: throw MEMBER_BANNED or MEMBER_KICKED (403)
        UI --> User: Display that the user cannot join
    end

else Leave a public community
    UI -> App: DELETE /communities/{name}/members/me
    activate App

    App -> DB: Load active community and membership
    activate DB
    DB --> App: Community and current membership

    alt User is an active non-owner member
        App -> DB: Mark membership LEFT
        DB --> App: Membership updated
        deactivate DB
        App --> UI: 200 OK
        UI --> User: Display "You left the community."

    else User is the owner with an available successor
        App -> DB: Transfer ownership and mark current membership LEFT
        DB --> App: Ownership and membership updated
        deactivate DB
        App --> UI: 200 OK
        UI --> User: Display "You left the community."

    else User is the only owner and no successor exists
        deactivate DB
        App --> UI: throw OWNER_CANNOT_LEAVE (400)
        UI --> User: Display "Transfer ownership before leaving."
    end
end

deactivate App
deactivate UI
@enduml
```

1. Joining calls `POST /communities/{name}/members`. Public communities create or reactivate an active membership and return `201 Created`.
2. Leaving calls `DELETE /communities/{name}/members/me`. A regular member is marked as left. An owner transfers ownership to the earliest active moderator, or to a member if there is no moderator, before leaving.
3. Private community joins are submitted through the separate request flow. Banned or kicked users cannot join; an owner cannot leave when no eligible successor exists.

## 5. Submit a Request to Join a Private Community

A user requests access to an active private community. The backend stores one pending request per user/community and notifies community moderators or the owner through the notification event flow.

```plantuml
@startuml
title Submit a Request to Join a Private Community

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

User -> UI: Click "Request to join"
activate UI

UI -> App: POST /communities/{name}/members
activate App

App -> DB: Load active community and current membership
activate DB
DB --> App: Community visibility and membership status

deactivate DB

alt Community is private and user can request to join
    App -> DB: Check for an existing pending request
    activate DB
    DB --> App: Pending request status

    alt No request is pending
        App -> DB: Save PENDING join request
        DB --> App: Request saved
        deactivate DB

        App ->> App: Enqueue COMMUNITY_JOIN_REQUESTED event
        App --> UI: 202 Accepted (joinRequestPending = true)
        UI --> User: Display "Your request is waiting for review."

    else Request is already pending
        deactivate DB
        App --> UI: 202 Accepted (joinRequestPending = true)
        UI --> User: Display "Your request is waiting for review."
    end

else Community is public
    App -> DB: Create or reactivate active membership
    activate DB
    DB --> App: Membership saved
    deactivate DB
    App --> UI: 201 Created (currentUserRole = MEMBER)
    UI --> User: Display "You joined the community."

else User is already a member or cannot join
    App --> UI: throw ALREADY_MEMBER or MEMBER_BANNED or MEMBER_KICKED
    UI --> User: Display the relevant membership message
end

deactivate App
deactivate UI
@enduml
```

1. The interface uses `POST /communities/{name}/members` for both public and private communities.
2. For a private community, the backend stores a pending request if one does not already exist, writes a `COMMUNITY_JOIN_REQUESTED` event to the Outbox for asynchronous delivery to the applicant and active owner/moderators, and returns `202 Accepted`.
3. Repeated requests remain pending without creating duplicates. A public community joins immediately and returns `201 Created`.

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

## 7. Manage Community Members

An owner or moderator views active members. The owner can appoint or remove moderators, transfer ownership, and remove members; moderators can remove members but cannot change owner or moderator roles.

```plantuml
@startuml
title Manage Community Members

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

User -> UI: Open community members
activate UI

UI -> App: GET /communities/{name}/members?page={page}&size={size}
activate App

App -> App: Resolve active community and visibility

alt Community is private
    App -> DB: Verify current user is an active member
    activate DB
    DB --> App: Membership result
    deactivate DB

    alt User is not a member
        App --> UI: throw ACTIVE_MEMBERSHIP_REQUIRED (403)
        UI --> User: Display "Join this private community to view members."
    else User is a member
        App -> DB: Load active members page
        activate DB
        DB --> App: Member page
        deactivate DB
        App --> UI: 200 OK (PageResponseDTO<CommunityMemberResponseDTO>)
        UI --> User: Display members
    end
else Community is public
    App -> DB: Load active members page
    activate DB
    DB --> App: Member page
    deactivate DB
    App --> UI: 200 OK (PageResponseDTO<CommunityMemberResponseDTO>)
    UI --> User: Display members
end

opt Owner appoints or removes a moderator
    User -> UI: Choose a member role action
    UI -> App: PUT or DELETE /communities/{name}/moderators/{username}
    activate App
    App -> DB: Verify owner and update member role
    activate DB
    DB --> App: Role updated
    deactivate DB
    App --> UI: 200 OK
    deactivate App
    UI --> User: Display updated role
end

opt Moderator or owner removes a member
    User -> UI: Remove a member
    UI -> App: DELETE /communities/{name}/members/{username}
    activate App
    App -> DB: Verify moderator or owner and mark member KICKED
    activate DB
    DB --> App: Membership updated
    deactivate DB
    App --> UI: 200 OK
    deactivate App
    UI --> User: Display "Member removed."
end

opt Owner transfers ownership
    User -> UI: Select a new owner
    UI -> App: PUT /communities/{name}/owner\n(username)
    activate App
    App -> DB: Verify owner and transfer OWNER role
    activate DB
    DB --> App: Ownership transferred
    deactivate DB
    App --> UI: 204 No Content
    deactivate App
    UI --> User: Display ownership transfer result
end

deactivate App
deactivate UI
@enduml
```

1. `GET /communities/{name}/members` returns a paginated list of active members. Private communities require the viewer to be an active member.
2. The owner appoints or removes moderators with `PUT` or `DELETE /communities/{name}/moderators/{username}`. These actions require the owner role.
3. An owner or moderator removes a member with `DELETE /communities/{name}/members/{username}`. The owner cannot be kicked.
4. The owner transfers ownership with `PUT /communities/{name}/owner`; the former owner remains active as a moderator. The API returns `204 No Content`.

## Implementation references

- [Backend community controllers](../../backend/src/main/java/com/discuss/discuss/controller/community/)
- [Backend community services](../../backend/src/main/java/com/discuss/discuss/service/community/)
- [Frontend community service](../../frontend/src/services/index.ts)
- [API contract](../integration/API_CONTRACT.md)
- [Notification and realtime workflows](../integration/REALTIME_COMMUNICATION.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
