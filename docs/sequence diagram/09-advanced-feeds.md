# Module 9 — Advanced Feeds

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | None |
| Storage | Database |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Modules 01–08 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Trending ranking (implemented) and interest-based personalization (design only) |

The Trending diagram describes the implemented `trending` tab at `GET /posts`. The interest-based personalization diagram is a proposed design only; the current implementation has no interest profile or personalized feed endpoint. It must not be read as current system behavior.

## 1. Trending Ranking

The user selects the Trending feed. The backend filters readable published posts from active public communities and ranks the recent window using vote engagement with time decay.

```plantuml
@startuml
title Trending Ranking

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

User -> UI: Select Trending feed
activate UI
UI -> App: GET /posts?tab=trending&page={page}&size={size}
activate App
App -> App: Resolve current user and build feed visibility filters
App -> DB: Select published posts in active public communities\nfrom the recent ranking window
activate DB
DB --> App: Candidate posts and vote/comment aggregates
deactivate DB
App -> App: Calculate trending score and order page\n(score, recent engagement and stable tie-breakers)
App -> DB: Load post detail fields for ranked page
activate DB
DB --> App: Ranked post content, media and viewer state
deactivate DB
App --> UI: 200 OK (PageResponseDTO<PostResponseDTO>)
UI --> User: Display trending posts

deactivate App
deactivate UI
@enduml
```

1. The interface requests `GET /posts?tab=trending` with page and size.
2. The query includes published posts from active public communities in the recent ranking window. Private-community posts are not part of Trending.
3. The backend ranks candidates using non-negative vote engagement divided by a time-decay term, then uses visible comment activity and creation time/ID as tie-breakers. The database paginates the ordered result.

## 2. Interest-Based Personalization ? Design Only

**Status: not implemented.** This proposed flow shows how a future feed could use explicit interest preferences. Endpoint names and storage are conceptual; do not treat them as available APIs.

```plantuml
@startuml
title Interest-Based Personalization (Design Only)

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

User -> UI: Open a personalized feed
activate UI
UI -> App: GET /feeds/personalized?page={page}&size={size} (proposed)
activate App
App -> DB: Load explicit interest preferences (proposed)
activate DB
DB --> App: Followed topics, communities and muted topics
deactivate DB

App -> DB: Find readable published posts matching interests
activate DB
DB --> App: Candidate posts and engagement signals
deactivate DB
App -> App: Rank by preference match, freshness and engagement

alt Matching candidates exist
    App --> UI: 200 OK (personalized feed page, proposed)
    UI --> User: Display interest-ranked posts
else No matching candidates
    App -> DB: Load fallback latest posts the user can read
    activate DB
    DB --> App: Fallback post page
    deactivate DB
    App --> UI: 200 OK (fallback page, proposed)
    UI --> User: Display recent posts and explain the feed is broad
end

deactivate App
deactivate UI
@enduml
```

1. This is a design sketch only. It assumes a future endpoint, persisted preferences and ranking logic that are not present in the current project.
2. A future design should filter private/inaccessible communities before ranking and define how users can review or change their interest preferences.

## Implementation references

- [Post API controller](../../backend/src/main/java/com/discuss/discuss/controller/post/PostController.java)
- [Feed query and ranking specification](../../backend/src/main/java/com/discuss/discuss/service/post/PostQueryService.java) and [PostSpecifications](../../backend/src/main/java/com/discuss/discuss/service/post/PostSpecifications.java)
- [Trending score implementation](../../backend/src/main/java/com/discuss/discuss/service/post/TrendingScore.java)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)
