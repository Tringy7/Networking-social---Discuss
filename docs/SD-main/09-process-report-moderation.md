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
