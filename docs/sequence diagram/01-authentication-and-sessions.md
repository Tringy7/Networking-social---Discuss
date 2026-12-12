# Module 1 — Authentication and Sessions

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | Email delivery (SMTP provider), Google Identity Services |
| Storage | Database and Redis |
| Diagram detail | Service-level |
| Actor ↔ interface language | English |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | Account registration, email verification, login, session lifecycle, password recovery/change, and session management |

`DISCUSS Service` represents the backend API boundary and contains the controllers and internal services. Internal components such as `LocalAuthService`, `TokenService`, `PasswordEncoder`, and `OtpService` are not separate lifelines; their meaningful work is shown as service self-calls. Database, Redis, the external email provider, and Google Identity Services remain separate lifelines. All diagrams use the shared monochrome StarUML-style PlantUML format: Arial 11, white background, thin black lines, dashed return messages, explicit activation bars, and no decorative colors.

## 1. Register Account

The user enters account information on the registration page. The backend validates the data, checks registration eligibility and the OTP sending limit, then creates an account pending verification.

```plantuml
@startuml
title Register Account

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
participant "Email provider (SMTP)" as Email
participant "Database" as DB
participant "Redis" as Redis

User -> UI: Enter information and click "Create account"
activate UI

UI -> UI: Validate required fields, email,\npassword and confirmation

UI -> App: POST /auth/register\n(username, email, password, displayName)
activate App

App -> App: Validate request and\nnormalize registration data

App -> DB: Find account by email and\ncheck username availability
activate DB
DB --> App: Existing account status and username result
deactivate DB

App -> Redis: Check VERIFY_EMAIL OTP cooldown
activate Redis
Redis --> App: Cooldown status
deactivate Redis

alt Email belongs to an active account
    App --> UI: throw EMAIL_ALREADY_EXISTS (409)
    UI --> User: Display "This email is already in use."

else Username belongs to another account
    App --> UI: throw USERNAME_ALREADY_EXISTS (409)
    UI --> User: Display "This username is already in use."

else OTP cooldown is active
    App --> UI: throw OTP_COOLDOWN (429)
    UI --> User: Display "Please wait before\nrequesting a new code."

else New or pending account can be registered
    App -> App: Encode password and\nprepare PENDING account

    App -> DB: Save or update PENDING account and profile
    activate DB
    DB --> App: Saved
    deactivate DB

    App -> Redis: Store OTP, expiry and cooldown
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App ->> Email: Send verification email asynchronously
    activate Email
    deactivate Email

    App --> UI: 201 Created
    UI --> User: Display "Account registered successfully!\nThe OTP has been sent."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.1: Sequence diagram "Register Account".*

1. The interface validates the form and sends `POST /auth/register`.
2. The backend checks for duplicate email/username and the OTP sending cooldown. For a valid registration, it stores the `PENDING` status, the profile and the OTP.
3. The email is requested asynchronously. A `PENDING` account can be updated when the user registers again; an active cooldown returns `OTP_COOLDOWN` and cancels the registration transaction. Each error is returned directly to the interface.

## 2. Verify Email

The user enters the OTP on the verification page. Successful verification activates the account but does not log the user in automatically.

```plantuml
@startuml
title Verify Email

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
participant "Redis" as Redis

User -> UI: Enter OTP and click "Verify account"
activate UI

UI -> UI: Validate that the code has six digits

UI -> App: POST /auth/verify-email\n(email, code)
activate App

App -> App: Validate request and\napply account-state rules

App -> DB: Load pending account
activate DB
DB --> App: Account status
deactivate DB

App -> Redis: Verify and consume OTP
activate Redis
Redis --> App: OTP verification result
deactivate Redis

alt Account does not exist
    App --> UI: throw USER_NOT_FOUND (404)
    UI --> User: Display "User not found."

else Account is already active
    App --> UI: throw ACCOUNT_ALREADY_EXISTS (409)
    UI --> User: Display "Account already exists."

else OTP is invalid or expired
    App --> UI: throw INVALID_VERIFICATION_CODE (400)
    UI --> User: Display "The verification code is incorrect\nor has expired."

else Too many OTP attempts
    App --> UI: throw OTP_TOO_MANY_ATTEMPTS (429)
    UI --> User: Display "Too many incorrect attempts.\nPlease request a new code."

else Account is pending and OTP is valid
    App -> DB: Activate account and create\ndefault profile/privacy settings
    activate DB
    DB --> App: Saved
    deactivate DB

    App --> UI: 200 OK
    UI --> User: Display "Email verified successfully!\nYou can log in now."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.2: Sequence diagram "Verify Email".*

1. The interface validates the OTP format and calls `POST /auth/verify-email`.
2. The backend checks the account and the OTP. If both are valid, it activates the account and creates the default profile data.
3. The email verification API does not issue login cookies. Resending the OTP via `POST /auth/resend-otp` is a separate operation subject to the cooldown limit.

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

## 4. Log In or Sign Up with Google

The interface obtains an ID token from Google Identity Services. The backend verifies it and uses the verified email to find an existing Google link or create a Google account. A local account with only a matching primary email is never silently linked.

```plantuml
@startuml
title Log In or Sign Up with Google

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
participant "Google Identity Services" as Google
participant "DISCUSS Service" as App
participant "Database" as DB

User -> UI: Select "Log in with Google"
activate UI

UI -> Google: Request Google ID token
activate Google
Google --> UI: Return Google credential
deactivate Google

UI -> App: POST /auth/social/google\n(token)
activate App

App -> App: Verify Google ID token, audience\nand verified email

alt Google credential is invalid or email is unverified
    App --> UI: Reject social login
    UI --> User: Display sign-in error
else Credential is valid
    App -> App: Read verified Google email
    App -> DB: Find account by google_email
    DB --> App: Linked account or no result

    alt Google account is linked
        App -> DB: Create login session
        DB --> App: Session saved
        App --> UI: Login success + HttpOnly cookies
    else No Google link
        App -> DB: Find by primary email
        DB --> App: Matching account or no result

        alt Legacy GOOGLE account with matching email
            App -> DB: Backfill google_email from verified email
            App -> DB: Create login session
            App --> UI: Login success + HttpOnly cookies
        else LOCAL account with matching primary email
            App --> UI: Reject; Google is not linked
            UI --> User: Sign in normally, then link Google in Settings
        else No account exists
            App -> DB: Create Google user with email = google_email
            App -> DB: Save profile and login session
            App --> UI: Sign-up success + HttpOnly cookies
        end
    end

    opt Login or sign-up succeeded
        UI -> App: GET /users/me
        App --> UI: Current user profile
        UI --> User: Show authenticated account
    end
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.4: Sequence diagram "Log In or Sign Up with Google".*

1. Google Identity Services issues an ID token; the interface sends it to `POST /auth/social/google`.
2. Backend verifies the credential and uses its normalized email to look up `google_email`. Linked users sign in; a new Google user is saved with both `email` and `google_email` set to the verified Google email.
3. A matching LOCAL primary email without a Google link is rejected; the user must sign in locally and link Google from Settings. The backend does not merge accounts from email equality alone.
4. Successful login returns HttpOnly access/refresh cookies, then the frontend loads `/users/me`.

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

## 6. Log Out

The interface clears the authentication state before calling the logout API. The backend revokes the session if the refresh token identifies one, and clears the login cookies.

```plantuml
@startuml
title Log Out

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

User -> UI: Select "Log out"
activate UI

UI -> UI: Clear local authentication state

UI -> App: POST /auth/logout\n(refresh_token cookie)
activate App

App -> DB: Revoke session identified by\nrefresh token, when present
activate DB
DB --> App: Session revoked
deactivate DB

App --> UI: 200 OK + clear access_token\nand refresh_token cookies
UI --> User: Display the logged-out interface

deactivate App
deactivate UI
@enduml
```

*Figure 1.6: Sequence diagram "Log Out".*

1. The interface clears the local authentication state, then sends `POST /auth/logout`.
2. The backend revokes the session if the refresh token is recognized; an unrecognized token does not prevent the cookies from being cleared.
3. The backend returns the cleared cookies and the interface displays the logged-out state.

## 7. Request Password Recovery

The user submits an email address to receive a password recovery OTP. The backend only sends the OTP for active accounts that use the local login method.

```plantuml
@startuml
title Request Password Recovery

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
participant "Email provider (SMTP)" as Email
participant "Database" as DB
participant "Redis" as Redis

User -> UI: Enter email and click "Send verification code"
activate UI

UI -> UI: Validate email format

UI -> App: POST /auth/forgot-password\n(email)
activate App

App -> DB: Find active account by email
activate DB
DB --> App: Account status and provider
deactivate DB

alt Account does not exist or is inactive
    App --> UI: throw USER_NOT_FOUND (404)
    UI --> User: Display "User not found."

else Account uses a social provider
    App --> UI: throw PASSWORD_RESET_NOT_SUPPORTED (400)
    UI --> User: Display "This account uses Google to log in.\nPlease log in with Google."

else Active local account exists
    App -> Redis: Store FORGOT_PASSWORD OTP,\nexpiry and cooldown
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App ->> Email: Send password recovery email asynchronously
    activate Email
    deactivate Email

    App --> UI: 201 Created
    UI --> User: Display "A verification code has been sent to your email."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.7: Sequence diagram "Request Password Recovery".*

1. The interface sends the email to `POST /auth/forgot-password`; the backend checks for an active account.
2. A non-existent or inactive account returns `USER_NOT_FOUND`; an account using a social provider returns `PASSWORD_RESET_NOT_SUPPORTED`.
3. For a local account, a time-limited OTP is stored in Redis and the email is sent asynchronously. An active cooldown returns `OTP_COOLDOWN (429)` with the message "Please wait before requesting a new code."

## 8. Verify Password Recovery OTP

The user submits the OTP received by email. A valid OTP creates a one-time reset token in an HttpOnly cookie, used in the set-new-password flow.

```plantuml
@startuml
title Verify Password Recovery OTP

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
participant "Redis" as Redis

User -> UI: Enter OTP and click "Verify email"
activate UI

UI -> UI: Validate that the code has six digits

UI -> App: POST /auth/forgot-password/verify\n(email, code)
activate App

App -> DB: Check that the account is active
activate DB
DB --> App: Account status
deactivate DB

App -> Redis: Verify and consume FORGOT_PASSWORD OTP
activate Redis
Redis --> App: OTP verification result
deactivate Redis

alt Account is not active or does not exist
    App --> UI: throw USER_NOT_FOUND (404)
    UI --> User: Display "User not found."

else OTP is invalid or expired
    App --> UI: throw INVALID_VERIFICATION_CODE (400)
    UI --> User: Display "The verification code is incorrect\nor has expired."

else Too many OTP attempts
    App --> UI: throw OTP_TOO_MANY_ATTEMPTS (429)
    UI --> User: Display "Too many incorrect attempts.\nPlease request a new code."

else Account is active and OTP is valid
    App -> Redis: Store one-time reset-token hash\nand email with expiry
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App --> UI: 200 OK + HttpOnly reset_password_token cookie
    UI --> User: Display "Email verified.\nYou can now reset your password."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.8: Sequence diagram "Verify Password Recovery OTP".*

1. The interface validates the OTP format and sends the email and code to `POST /auth/forgot-password/verify`.
2. The backend checks the account and the OTP in Redis. An incorrect/expired OTP and too many attempts return the corresponding error codes.
3. A valid OTP creates a time-limited reset token; the backend stores only its hash in Redis and sends the raw token via an HttpOnly cookie.

## 9. Reset Password

After the email is verified, the user enters a new password. The backend validates the reset token, updates the password, revokes sessions and consumes the token.

```plantuml
@startuml
title Reset Password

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
participant "Redis" as Redis

User -> UI: Enter new password and click "Save new password"
activate UI

UI -> UI: Validate password length and confirmation

UI -> App: POST /auth/forgot-password/reset\n(password, confirmPassword, reset cookie)
activate App

App -> Redis: Resolve reset token
activate Redis
Redis --> App: Email or token error
deactivate Redis

App -> DB: Load active account and password hash
activate DB
DB --> App: Account and password hash
deactivate DB

App -> App: Validate token and\ncompare new password

alt Reset token is invalid
    App --> UI: throw INVALID_RESET_TOKEN (401)
    UI --> User: Display "The password reset code is invalid\nor has expired."

else New password is unchanged
    App --> UI: throw PASSWORD_UNCHANGED (400)
    UI --> User: Display "The new password must be different\nfrom the current password."

else Reset token is valid and password is changed
    App -> DB: Save new password and\nrevoke all user sessions
    activate DB
    DB --> App: Saved
    deactivate DB

    App -> Redis: Consume reset token
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App --> UI: 200 OK + clear authentication\nand reset cookies
    UI --> User: Display "Password reset successfully!\nYou can log in now."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.9: Sequence diagram "Reset Password".*

1. The interface validates the password length and confirmation before calling `POST /auth/forgot-password/reset`.
2. The backend looks up the token in Redis, confirms the account and compares the new password with the current one.
3. On success, the backend saves the new password, revokes sessions and consumes the reset token; the authentication and reset cookies are cleared.

## 10. Verify Change-Password OTP

A logged-in user requests an OTP sent to the account email, then verifies the code. The backend returns a separate verification cookie to continue the password change.

```plantuml
@startuml
title Verify Change-Password OTP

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
participant "Email provider (SMTP)" as Email
participant "Database" as DB
participant "Redis" as Redis

User -> UI: Select "Confirm sending OTP"
activate UI

UI -> App: POST /auth/change-password/request
activate App

App -> DB: Validate current active local account
activate DB
DB --> App: Account status
deactivate DB

App -> Redis: Store CHANGE_PASSWORD OTP,\nexpiry and cooldown
activate Redis
Redis --> App: OK
deactivate Redis

App ->> Email: Send change-password OTP asynchronously
activate Email
deactivate Email

App --> UI: 200 OK
UI --> User: Display "The OTP has been sent to your account email.\nPlease also check your spam folder."

User -> UI: Enter OTP and click "Verify OTP"

UI -> UI: Validate that the code has six digits

UI -> App: POST /auth/change-password/verify\n(code)

App -> Redis: Verify and consume CHANGE_PASSWORD OTP
activate Redis
Redis --> App: OTP verification result
deactivate Redis

alt OTP is invalid or expired
    App --> UI: throw INVALID_VERIFICATION_CODE (400)
    UI --> User: Display "The verification code is incorrect\nor has expired."

else Too many OTP attempts
    App --> UI: throw OTP_TOO_MANY_ATTEMPTS (429)
    UI --> User: Display "Too many incorrect attempts.\nPlease request a new code."

else OTP is valid
    App -> Redis: Store change-password token hash and\naccount subject with expiry
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App --> UI: 200 OK + HttpOnly change_password_token cookie
    UI --> User: Display the create-new-password step
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.10: Sequence diagram "Verify Change-Password OTP".*

1. The OTP request requires a valid current session and only supports local login accounts.
2. A valid OTP creates a verification token with its own subject for the account; this token does not replace the access token.
3. An incorrect/expired OTP and too many attempts display the corresponding messages.

## 11. Change Password

After the OTP is verified, the user enters a new password. The backend validates the change-password cookie, saves the new password and revokes all sessions of the account.

```plantuml
@startuml
title Change Password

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
participant "Redis" as Redis

User -> UI: Enter new password and click "Save new password"
activate UI

UI -> UI: Validate password length and confirmation

UI -> App: PATCH /auth/change-password\n(password, confirmPassword,\nchange_password_token cookie)
activate App

App -> DB: Load current active local account
activate DB
DB --> App: Account and password hash
deactivate DB

App -> Redis: Resolve change-password token subject
activate Redis
Redis --> App: Token subject or INVALID_RESET_TOKEN
deactivate Redis

App -> App: Validate token subject and\ncompare new password

alt Verification token is invalid
    App --> UI: throw INVALID_RESET_TOKEN (401)
    UI --> User: Display "The password reset code is invalid\nor has expired."

else New password is unchanged
    App --> UI: throw PASSWORD_UNCHANGED (400)
    UI --> User: Display "The new password must be different\nfrom the current password."

else Verification token is valid and password is different
    App -> Redis: Consume change-password token
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App -> DB: Save new password and\nrevoke all user sessions
    activate DB
    DB --> App: Saved
    deactivate DB

    App --> UI: 200 OK + clear authentication\nand verification cookies

    UI -> UI: Clear local authenticated state
    UI --> User: Display "Password changed successfully.\nPlease log in again with your new password."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.11: Sequence diagram "Change Password".*

1. The interface validates a minimum of 8 characters and the confirmation before calling `PATCH /auth/change-password`.
2. The backend checks that the verification token belongs to the current account and ensures the new password differs from the old one.
3. On success, the backend consumes the token, saves the new password, revokes all sessions and clears the authentication cookies. The interface clears the logged-in state.

## 12. Manage Login Sessions

The user views the devices currently logged in and chooses to log out one device. The current session uses the logout endpoint; other sessions use the session-revocation endpoint.

```plantuml
@startuml
title Manage Login Sessions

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

User -> UI: Open "Logged-in devices"
activate UI

UI -> App: GET /auth/sessions
activate App

App -> DB: Find active, unexpired sessions\nfor current user
activate DB
DB --> App: Session list
deactivate DB

App --> UI: 200 OK (session list)
UI --> User: Display the list of logged-in devices

User -> UI: Select "Log out" on a device

alt Selected session is the current session
    UI -> App: POST /auth/logout\n(refresh_token cookie)
    App -> DB: Revoke current session and its refresh tokens
    activate DB
    DB --> App: Session revoked
    deactivate DB
    App --> UI: 200 OK + cleared authentication cookies
    UI --> User: Display "Device logged out."

else Another owned session is selected
    UI -> App: DELETE /auth/sessions/{id}
    App -> DB: Verify ownership and\nrevoke selected session
    activate DB
    DB --> App: Session revoked
    deactivate DB
    App --> UI: 200 OK
    UI --> User: Display "Device logged out."

else Selected session does not exist or is not owned
    UI -> App: DELETE /auth/sessions/{id}
    App -> DB: Verify session ownership
    activate DB
    DB --> App: Session not found or not owned
    deactivate DB
    App --> UI: throw SESSION_NOT_FOUND (404)
    UI --> User: Display "Login session not found."
end

deactivate App
deactivate UI
@enduml
```

*Figure 1.12: Sequence diagram "Manage Login Sessions".*

1. `GET /auth/sessions` returns the valid sessions and marks the one currently in use.
2. For the current session, the interface calls `POST /auth/logout`; for other sessions, it calls `DELETE /auth/sessions/{id}`.
3. The backend verifies ownership before revoking another session. A session that does not exist or does not belong to the current user returns `SESSION_NOT_FOUND`.

## 13. Link Google Account

A signed-in local user chooses a Google account in Account Settings. Google Identity Services returns an ID token; the backend verifies it and links its verified email immediately. No OTP email is sent. The user's primary DISCUSS email and password remain unchanged.

```plantuml
@startuml
title Link Google Account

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
participant "Google Identity Services" as Google
participant "DISCUSS Service" as App
participant "Database" as DB

User -> UI: Select "Link Google" in Settings
activate UI

UI -> Google: Choose Google account
activate Google
Google --> UI: Google ID token
deactivate Google

UI -> App: POST /auth/providers/google/link (token)
activate App
App -> App: Validate current DISCUSS session
App -> DB: Load current account and check google_email
activate DB
DB --> App: Account link status
deactivate DB

alt Current account already has a Google link
    App --> UI: ACCOUNT_ALREADY_EXISTS
    UI --> User: Show existing linked account
else No current Google link
    App -> App: Verify Google token and verified email
    alt Token invalid or email unverified
        App --> UI: SOCIAL_VERIFICATION_FAILED
        UI --> User: Show link error
    else Google email conflicts with another account
        App -> DB: Check email availability
        activate DB
        DB --> App: Email is already in use
        deactivate DB
        App --> UI: ACCOUNT_ALREADY_EXISTS
        UI --> User: Sign in to the owning account first
    else Google email is available
        App -> DB: Save verified email in current user's google_email
        activate DB
        DB --> App: Updated user
        deactivate DB
        App --> UI: 200 OK (AuthResponseDTO)
        UI --> User: Show Google as linked
    end
end
deactivate App
deactivate UI
@enduml
```

*Figure 1.13: Sequence diagram "Link Google Account".*

The frontend uses the Google credential button, then calls the protected link endpoint. Backend verification is the proof of control; there is no email OTP step. A successful link enables future Google login to resolve to this DISCUSS user by `google_email`.

## 14. Unlink Google Account

The current user can remove a Google link from Settings only when the account has another sign-in method. A Google-only account without a password is not allowed to unlink its only login method.

```plantuml
@startuml
title Unlink Google Account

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

User -> UI: Confirm "Unlink Google"
activate UI
UI -> App: DELETE /auth/providers/google/link
activate App
App -> DB: Load current active account
activate DB
DB --> App: Account (provider, password, google_email)
deactivate DB

alt No Google account is linked
    App --> UI: GOOGLE_ACCOUNT_NOT_LINKED
    UI --> User: Show unlink error
else Google is the only login method
    App --> UI: GOOGLE_LINK_REQUIRED_FOR_LOGIN
    UI --> User: Keep Google linked
else Local password login is available
    App -> DB: Set google_email = NULL
    activate DB
    DB --> App: Updated user
    deactivate DB
    App --> UI: 200 OK (AuthResponseDTO)
    UI --> User: Show Google as unlinked
end
deactivate App
deactivate UI
@enduml
```

*Figure 1.14: Sequence diagram "Unlink Google Account".*

Unlinking changes only `google_email`; it does not delete the DISCUSS account or change its primary email/password. A Google-only account is protected from losing its only sign-in method.

## Implementation references

- [Backend AUTH module](../backend/modules/AUTH.md)
- [Authentication API contract](../integration/API_CONTRACT.md)
- [Frontend AUTH module](../frontend/modules/AUTH.md)
- [Security design](../backend/SECURITY_DESIGN.md)
