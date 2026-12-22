## 5. Restore Session and Refresh Tokens

On startup, the application only tries to restore the session if a persisted session marker exists. The marker does not prove the session is valid; the backend still validates the access token and the session state.

```plantuml
@startuml
title Restore Session and Refresh Tokens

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
    GroupBodyBackgroundColor transparent
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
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

User -> UI: Open DISCUSS
activate UI

opt Persisted session marker exists
    UI -> App: GET /users/me\n(access_token cookie)
    activate App

    App -> App: Validate access JWT

    App -> DB: Check active session and account status
    activate DB
    DB --> App: Session validation result
    deactivate DB

    alt Access token and session are valid
        App --> UI: 200 OK (user profile)
        UI --> User: Display the logged-in page

    else Access token is expired and refresh token is valid
        App --> UI: throw UNAUTHORIZED (401)

        UI -> App: POST /auth/refresh\n(refresh_token cookie)
        App -> DB: Validate session and\nrotate refresh-token hash
        activate DB
        DB --> App: Refresh-token rotation result
        deactivate DB
        App --> UI: 200 OK + replacement HttpOnly cookies

        UI -> App: Retry GET /users/me once
        App --> UI: 200 OK (user profile)

    else Refresh token is invalid, expired or reused
        App --> UI: throw UNAUTHORIZED (401)

        UI -> App: POST /auth/refresh\n(refresh_token cookie)
        App -> DB: Validate refresh token and session state
        activate DB
        DB --> App: Invalid, expired or reused token
        deactivate DB

        App --> UI: throw INVALID_REFRESH_TOKEN or\nREFRESH_TOKEN_EXPIRED or\nREFRESH_TOKEN_REUSED (401)
        UI --> User: Display "Your session has expired. Please log in again."\nor "Your session was revoked for security reasons.\nPlease log in again." depending on the error code
    end

    deactivate App
end

deactivate UI
@enduml
```

*Figure 1.5: Sequence diagram "Restore Session and Refresh Tokens".*

1. The interface only calls `GET /users/me` when `discuss_auth_session` exists; the marker is not proof of authentication.
2. When the access token expires, `apiClient` calls `POST /auth/refresh`, the backend rotates the refresh token, and the interface retries the original request at most once.
3. If the refresh token is invalid, expired or reused, the interface clears the authentication state and shows the matching error. A reused token may cause the backend to revoke the related session.
