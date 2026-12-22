# Module 2 — User Profiles

## 0. Project setup

| Item | Project value |
|---|---|
| System name | DISCUSS |
| Boundary | DISCUSS Web App (React) |
| Main service | DISCUSS Service |
| External services | MinIO object storage for profile images |
| Storage | Database and MinIO |
| Diagram detail | Service-level |
| Actor ↔ interface language | English, matching Module 01 |
| Backend processing language | English |
| Diagram format | PlantUML in Markdown |
| Scope | View a profile, update profile information and images, and search users |

`DISCUSS Service` represents the backend API boundary and contains controllers and internal services. Internal classes such as `UserProfileService`, `PublicUserProfileService`, `UserSearchService`, `ImageService`, repositories and mappers are not separate lifelines. Their meaningful work is shown as service self-calls. Database and MinIO remain separate lifelines when used. The diagrams follow the shared PlantUML format in `rule_sd.md` and Module 01.

## 1. View Profile

A user opens their own profile or another user's public profile. The service returns private profile data for the current user and applies visibility settings to date of birth and location on public profiles.

```plantuml
@startuml
title View Profile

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

User -> UI: Open a user profile
activate UI

alt Viewing own profile
    UI -> App: GET /users/me
    activate App

    App -> App: Resolve current user and\nbuild complete profile response
    App -> DB: Find user, profile, privacy settings\nand reputation
    activate DB
    DB --> App: User profile data
    deactivate DB

    App --> UI: 200 OK (UserInfoResponseDTO)
    UI --> User: Display own profile

else Viewing another user's profile
    UI -> App: GET /users/by-username/{username}
    activate App

    App -> DB: Find user by username
    activate DB
    DB --> App: User record or not found
    deactivate DB

    alt User exists
        App -> DB: Find profile, privacy settings\nand reputation
        activate DB
        DB --> App: Profile data and visibility settings
        deactivate DB

        App -> App: Filter private date of birth and location

        App --> UI: 200 OK (PublicUserProfileResponseDTO)
        UI --> User: Display public profile
    else User does not exist
        App --> UI: throw USER_NOT_FOUND (404)
        UI --> User: Display "User not found."
    end
end

deactivate App
deactivate UI
@enduml
```

1. The interface calls `GET /users/me` for the signed-in user's profile. For another user, it calls `GET /users/by-username/{username}`.
2. The backend loads the user and associated profile information. For public profiles, it hides date of birth and location when the user's privacy settings disable visibility.
3. If the username does not exist, the service returns `USER_NOT_FOUND (404)` and the interface displays an error.

## 2. Update Profile

A signed-in user edits profile fields and may separately upload a new avatar or banner. Text and privacy fields are saved through the profile endpoint; images use dedicated multipart endpoints and object storage.

```plantuml
@startuml
title Update Profile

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

User -> UI: Edit profile information and click "Save changes"
activate UI

UI -> UI: Validate field lengths and date of birth

UI -> App: PATCH /users/me/profile\n(displayName, bio, location, dateOfBirth, gender, privacy flags)
activate App

App -> App: Validate request and update user,\nprofile and privacy data
App -> DB: Save profile and privacy settings
activate DB
DB --> App: Saved

deactivate DB
App -> DB: Load updated profile response data
activate DB
DB --> App: Updated profile data

deactivate DB
App --> UI: 200 OK (UserInfoResponseDTO)
UI --> User: Display "Profile updated successfully."

deactivate App

group Optional image update (separate request)
    opt User uploads a new avatar
        User -> UI: Choose and crop a new avatar
        UI -> UI: Validate image before upload
        UI -> App: PUT /users/me/avatar (multipart file)
        activate App

        App -> MinIO: Store processed avatar image
        activate MinIO
        MinIO --> App: Stored object key and URL
        deactivate MinIO

        App -> DB: Save avatar object key
        activate DB
        DB --> App: Saved
        deactivate DB

        App --> UI: 200 OK (updated UserInfoResponseDTO)
        deactivate App
        UI --> User: Display updated avatar
    end

    opt User uploads a new banner
        User -> UI: Choose and crop a new banner
        UI -> UI: Validate image before upload
        UI -> App: PUT /users/me/banner (multipart file)
        activate App

        App -> MinIO: Store processed banner image
        activate MinIO
        MinIO --> App: Stored object key and URL
        deactivate MinIO

        App -> DB: Save banner object key
        activate DB
        DB --> App: Saved
        deactivate DB

        App --> UI: 200 OK (updated UserInfoResponseDTO)
        deactivate App
        UI --> User: Display updated banner
    end
end

deactivate UI
@enduml
```

1. The interface sends profile text, date of birth, gender and privacy flags to `PATCH /users/me/profile`.
2. The backend updates the user, profile and privacy settings in the database, then returns the updated profile.
3. Avatar and banner uploads are separate optional requests. The backend validates and processes each image, stores it in MinIO, saves its object key, and returns the refreshed profile. Invalid image data returns a media error; the profile form request does not upload image files.

## 3. Search Users

A user enters a search term. The backend trims the term, searches active users by username or display name and returns paginated results.

```plantuml
@startuml
title Search Users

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

User -> UI: Enter a user search term
activate UI

UI -> UI: Trim search term and prepare query
UI -> App: GET /users/search?q={query}&page={page}&size={size}
activate App

App -> App: Trim query and validate maximum length

alt Query is empty
    App --> UI: 200 OK (empty page)
    UI --> User: Display no matching users
else Query is not empty
    App -> DB: Find active users by username or display name\nand paginate results
    activate DB
    DB --> App: Matching user page
    deactivate DB

    App --> UI: 200 OK (PageResponseDTO<UserSearchResultDTO>)
    UI --> User: Display matching users
end

deactivate App
deactivate UI
@enduml
```

1. The interface sends the trimmed query and pagination parameters to `GET /users/search`.
2. An empty query returns an empty page. Otherwise, the backend searches only active users by username or display name and returns a page of results.
3. Queries longer than 200 characters return a request validation error.

## Implementation references

- [Backend user profile controller](../../backend/src/main/java/com/discuss/discuss/controller/user/UserController.java)
- [Backend user search controller](../../backend/src/main/java/com/discuss/discuss/controller/user/UserSearchController.java)
- [Backend user profile and search services](../../backend/src/main/java/com/discuss/discuss/service/user/)
- [Backend image storage service](../../backend/src/main/java/com/discuss/discuss/service/media/ImageService.java)
- [Frontend user profile services](../../frontend/src/services/index.ts)
- [API contract](../integration/API_CONTRACT.md)
- [Sequence diagram inventory](./sequence-diagram-inventory-report.md)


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

## 5. Update Profile Privacy Settings

An authenticated user updates visibility preferences for their public profile fields (date of birth, location, bio, email, gender, website, occupation, interests, and communities).

```plantuml
@startuml
title Update Profile Privacy Settings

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

User -> UI: Toggle profile privacy preferences and save
activate UI

UI -> App: PATCH /users/me/settings/privacy\n(UpdatePrivacyRequest)
activate App

App -> DB: Find or initialize user_privacy_settings\nfor current user
activate DB
DB --> App: Privacy settings record
deactivate DB

App -> App: Apply updated visibility flags

App -> DB: Save updated user_privacy_settings
activate DB
DB --> App: Saved privacy settings
deactivate DB

App --> UI: 200 OK (PrivacySettings)
deactivate App

UI --> User: Show updated privacy settings
deactivate UI
@enduml
```
