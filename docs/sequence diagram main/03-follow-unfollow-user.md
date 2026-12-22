## 4. Follow or Unfollow a User

An authenticated user follows or unfollows another user from their public profile. The service validates that the target user exists and is not the current user, updates `user_follows`, and returns the updated follow summary.

```plantuml
@startuml
title Follow or Unfollow a User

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

User -> UI: Click Follow or Unfollow on a profile
activate UI

alt Follow user
    UI -> App: POST /users/{userId}/follow
    activate App

    App -> DB: Find target user and check block/follow status
    activate DB
    DB --> App: Target user and relationship state
    deactivate DB

    alt Target user valid and allowed
        App -> DB: Insert user_follows record and count totals
        activate DB
        DB --> App: Updated follower/following counts
        deactivate DB

        App --> UI: 200 OK (FollowSummaryResponseDTO)
        UI --> User: Update Follow button and counts
    else Target not found or invalid action
        App --> UI: 400 / 404 Error
        UI --> User: Display error message
    end
    deactivate App

else Unfollow user
    UI -> App: DELETE /users/{userId}/follow
    activate App

    App -> DB: Delete user_follows record and count totals
    activate DB
    DB --> App: Updated follower/following counts
    deactivate DB

    App --> UI: 200 OK (FollowSummaryResponseDTO)
    UI --> User: Update Unfollow button and counts
    deactivate App
end

deactivate UI
@enduml
```
