## 3. Log In with Password

The user logs in with a username and password. The backend authenticates the credentials, checks the account status, creates a session, and the interface loads the current profile.

```plantuml
@startuml
title Log In with Password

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

User -> UI: Enter username and password\nand click "Log in"
activate UI

UI -> UI: Validate required fields

UI -> App: POST /auth/login\n(username, password)
activate App

App -> DB: Load account and password hash
activate DB
DB --> App: Account and password hash
deactivate DB

App -> App: Authenticate credentials and\nvalidate account status

alt Credentials are invalid
    App --> UI: throw INVALID_CREDENTIALS (401)
    UI --> User: Display "Incorrect username or password."

else Account is not verified
    App --> UI: throw ACCOUNT_NOT_VERIFIED (403)
    UI --> User: Display "Please verify your email\nbefore logging in."

else Account is locked
    App --> UI: throw ACCOUNT_LOCKED (403)
    UI --> User: Redirect to "/account-locked" and display\n"Your account is locked. You can contact\nthe support team via the form below."

else Credentials are valid and account is active
    App -> DB: Save AuthSession and refresh-token hash
    activate DB
    DB --> App: Saved
    deactivate DB

    App --> UI: 200 OK + HttpOnly access_token\nand refresh_token cookies

    UI -> App: GET /users/me
    App -> DB: Load current user profile
    activate DB
    DB --> App: User profile
    deactivate DB
    App --> UI: 200 OK (user profile)

    UI --> User: Display "Welcome back to DISCUSS!"
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.3: Sequence diagram "Log In with Password".*

1. The interface validates the required fields and sends `POST /auth/login`.
2. The backend authenticates the password and the account status. Invalid credentials share the single `INVALID_CREDENTIALS` error so that the existence of an account is not revealed.
3. For an `ACTIVE` account, the backend creates a session, stores the refresh-token hash and issues HttpOnly cookies; the interface calls `GET /users/me` to load the profile.
