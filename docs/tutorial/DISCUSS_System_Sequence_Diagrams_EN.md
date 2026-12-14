# DISCUSS System Sequence Diagrams

This document is designed in accordance with Section 3.3 of the sample capstone report. Each flow identifies its actors, processing components, message sequence, and figure caption. The diagrams focus on the system's main business workflows and consolidate operations that share the same processing path for a resource.

The diagrams are cross-checked against the DISCUSS source code at commit `a666fe6a`. There are **44 diagrams**, including **43 implemented workflows** and **1 interest-based personalization workflow at the design level**. In the current environment, the `for-you` tab does not yet implement personalization based on an interest profile.

## Module index

1. Authentication and sessions
2. User profiles
3. Communities
4. Posts and feeds
5. Comments
6. Chat
7. Notifications
8. Reports and administration
9. Advanced feeds

---

## 1. Authentication and sessions

Detailed PlantUML versions of the implemented authentication flows are available in [Authentication and Sessions — PlantUML Sequence Diagrams](../sequence%20diagram/01-authentication-and-sessions.md).

### 1.1. Registration and email verification

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as AuthController, Redis, and Email Service
    participant D as System Data
    U->>F: Register and verify email
    F->>B: POST /auth/register
    alt Requirements are met
        B->>D: Create account and issue OTP
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else OTP has expired; POST /auth/resend-otp can be called
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: POST /auth/verify-email
        B->>D: Validate OTP and activate account
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 1. Sequence diagram for “Registration and Email Verification”.*

### 1.2. Login

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as AuthController and Authentication Service
    participant D as System Data
    U->>F: Log in
    F->>B: POST /auth/login
    alt Requirements are met
        B->>D: Verify credentials and create session
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Invalid credentials or account is locked
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 2. Sequence diagram for “Login”.*

### 1.3. Logout

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as AuthController and Session Service
    participant D as System Data
    U->>F: Log out
    F->>B: POST /auth/logout
    B->>D: Terminate session and clear authentication cookies
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
```

*Figure 3. Sequence diagram for “Logout”.*

### 1.4. Password recovery

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as AuthController, Redis, and Email Service
    participant D as System Data
    U->>F: Recover password
    F->>B: POST /auth/forgot-password
    alt Requirements are met
        B->>D: Issue verification code
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Invalid or expired code
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: POST /auth/forgot-password/verify, then POST /auth/forgot-password/reset
        B->>D: Verify request and set a new password
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 4. Sequence diagram for “Password Recovery”.*

### 1.5. Session management

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as AuthController and Session Service
    participant D as System Data
    U->>F: Manage login sessions
    F->>B: GET /auth/sessions
    alt Requirements are met
        B->>D: Retrieve sessions belonging to the current account
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Session does not belong to the account
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: DELETE /auth/sessions/{id}
        B->>D: Revoke the selected session
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 5. Sequence diagram for “Session Management”.*

---

## 2. User profiles

### 2.1. View profile

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as UserController and Profile Service
    participant D as System Data
    U->>F: View profile
    F->>B: GET /users/me or /users/by-username/{username}
    alt Requirements are met
        B->>D: Find profile and apply visibility rules
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Account does not exist
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: GET /users/{username}/posts
        B->>D: Retrieve a page of posts the user is allowed to view
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 6. Sequence diagram for “View Profile”.*

### 2.2. Update profile

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as UserController and Profile Service
    participant D as System Data
    U->>F: Update profile
    F->>B: PATCH /users/me/profile
    alt Requirements are met
        B->>D: Validate and save profile
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Invalid information or file
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: PUT /users/me/avatar or /users/me/banner when changing an image
        B->>D: Process image through storage service and update its reference
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 7. Sequence diagram for “Update Profile”.*

### 2.3. Search users

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as UserSearchController
    participant D as System Data
    U->>F: Search for users
    F->>B: GET /users/search
    B->>D: Search by keyword and paginate results
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
```

*Figure 8. Sequence diagram for “Search Users”.*

---

## 3. Communities

### 3.1. Explore communities

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ExploreCommunityController
    participant D as System Data
    U->>F: Explore communities
    F->>B: GET /communities
    B->>D: Retrieve discovery content
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: GET /communities?filter=... or /categories/{slug}/communities
        B->>D: Filter communities by keyword or category
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 9. Sequence diagram for “Explore Communities”.*

### 3.2. Create a community

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityController
    participant D as System Data
    U->>F: Create a community
    F->>B: GET /categories and /communities/default-rules
    alt Requirements are met
        B->>D: Retrieve categories and default community rules
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display results
    else Invalid data or community name already exists
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: POST /communities
        B->>D: Create community and assign owner permissions
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 10. Sequence diagram for “Create a Community”.*

### 3.3. Update a community

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityController
    participant D as System Data
    U->>F: Update a community
    F->>B: PATCH /communities/{name}
    alt Requirements are met
        B->>D: Verify management permissions and save changes
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else User does not have sufficient permissions
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: GET /communities/{name}
        B->>D: Reload community details
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 11. Sequence diagram for “Update a Community”.*

### 3.4. Join or leave a public community

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityMemberController
    participant D as System Data
    U->>F: Join or leave a public community
    F->>B: POST /communities/{name}/members
    alt Requirements are met
        B->>D: Create or activate membership
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Action is restricted by role or status
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: DELETE /communities/{name}/members/me when leaving
        B->>D: Update membership status
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 12. Sequence diagram for “Join or Leave a Public Community”.*

### 3.5. Submit a request to join a private community

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityMemberController
    participant D as System Data
    U->>F: Request to join a private community
    F->>B: POST /communities/{name}/members
    alt Requirements are met
        B->>D: Verify private-community status and record a pending request
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Request is invalid for the current state
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 13. Sequence diagram for “Submit a Request to Join a Private Community”.*

### 3.6. Review membership requests

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityMemberController
    participant D as System Data
    U->>F: Review membership requests
    F->>B: GET /communities/{name}/join-requests
    alt Requirements are met
        B->>D: Verify permissions and retrieve pending requests
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display results
    else Insufficient permissions or request is no longer pending
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: PATCH /communities/{name}/join-requests/{id}
        B->>D: Approve and add member, or reject the request
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 14. Sequence diagram for “Review Membership Requests”.*

### 3.7. Manage members

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityMemberController
    participant D as System Data
    U->>F: Manage community members
    F->>B: GET /communities/{name}/members
    alt Requirements are met
        B->>D: Retrieve the member list
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display results
    else Action exceeds the current user's permissions
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: Call moderators, members, or owner routes depending on the action
        B->>D: Change roles, remove a member, or transfer ownership
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 15. Sequence diagram for “Manage Community Members”.*

---

## 4. Posts and feeds

### 4.1. Load and scroll the feed

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostQueryService
    participant D as System Data
    U->>F: Load and scroll the feed
    F->>B: GET /posts with tab, page, and size
    B->>D: Apply access and status filters, sort results, then paginate
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: GET /posts with the next page
        B->>D: Return the next batch for the UI to append by ID
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 16. Sequence diagram for “Load and Scroll the Feed”.*

### 4.2. View post details

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostQueryService
    participant D as System Data
    U->>F: View post details
    F->>B: GET /posts/{id}
    alt Requirements are met
        B->>D: Check read permissions and retrieve post details
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display results
    else Post has been deleted or viewer lacks permission
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 17. Sequence diagram for “View Post Details”.*

### 4.3. Create a post

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostService
    participant D as System Data
    U->>F: Create a post
    F->>B: POST /posts
    alt Requirements are met
        B->>D: Verify posting permissions, save post and Outbox event, and process files if any
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Insufficient posting permissions or invalid data
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 18. Sequence diagram for “Create a Post”.*

### 4.4. Edit a post

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostService
    participant D as System Data
    U->>F: Edit a post
    F->>B: PATCH /posts/{id}
    alt Requirements are met
        B->>D: Verify permissions and save content and changed files
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else User does not have permission to edit
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 19. Sequence diagram for “Edit a Post”.*

### 4.5. Delete and restore a post

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostService
    participant D as System Data
    U->>F: Delete or restore a post
    F->>B: DELETE /posts/{id}
    alt Requirements are met
        B->>D: Verify permissions and mark the post as deleted
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Post is not eligible for restoration
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: POST /posts/{id}/restore when restoring
        B->>D: Verify restoration conditions and restore post status
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 20. Sequence diagram for “Delete and Restore a Post”.*

### 4.6. Vote on a post

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostService
    participant D as System Data
    U->>F: Vote on a post
    F->>B: PUT /posts/{id}/vote or DELETE /posts/{id}/vote
    B->>D: Add, change, or remove the current user's vote, then return updated counts
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
```

*Figure 21. Sequence diagram for “Vote on a Post”.*

### 4.7. Save or unsave a post

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController and PostService
    participant D as System Data
    U->>F: Save or unsave a post
    F->>B: PUT /posts/{id}/save or DELETE /posts/{id}/save
    B->>D: Create or remove the saved-post association for the account
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
    opt User proceeds to the next step
        F->>B: GET /posts/saved when opening Saved Posts
        B->>D: Apply access filters and return the saved-post list
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 22. Sequence diagram for “Save or Unsave a Post”.*

---

## 5. Comments

### 5.1. Load comments

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostCommentController
    participant D as System Data
    U->>F: Load comments
    F->>B: GET /posts/{postId}/comments
    B->>D: Check permission to view the post and retrieve comments
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
```

*Figure 23. Sequence diagram for “Load Comments”.*

### 5.2. Create or reply to a comment

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommentController and CommentService
    participant D as System Data
    U->>F: Create or reply to a comment
    F->>B: POST /comments
    alt Requirements are met
        B->>D: Validate post and optional parent comment, then save comment with Outbox event
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Post does not allow interaction or parent comment is invalid
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 24. Sequence diagram for “Create or Reply to a Comment”.*

### 5.3. Edit or delete a comment

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommentController and CommentService
    participant D as System Data
    U->>F: Edit or delete a comment
    F->>B: PATCH /comments/{id} or DELETE /comments/{id}
    alt Requirements are met
        B->>D: Verify permissions, then update content or status
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else User does not have sufficient permissions
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 25. Sequence diagram for “Edit or Delete a Comment”.*

### 5.4. Vote on a comment

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommentController and CommentService
    participant D as System Data
    U->>F: Vote on a comment
    F->>B: PUT /comments/{id}/vote or DELETE /comments/{id}/vote
    B->>D: Add or remove vote and return the updated state
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
```

*Figure 26. Sequence diagram for “Vote on a Comment”.*

---

## 6. Chat

### 6.1. Send a chat request

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ChatRequestController
    participant D as System Data
    U->>F: Send a chat request
    F->>B: POST /chat/requests
    alt Requirements are met
        B->>D: Check privacy permissions and save the request
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else User is blocked or not eligible to send a request
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 27. Sequence diagram for “Send a Chat Request”.*

### 6.2. Handle a chat request

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ChatRequestController
    participant D as System Data
    U->>F: Handle a chat request
    F->>B: PATCH /chat/{id}/request
    alt Requirements are met
        B->>D: Verify the request participant's role and update its status
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Invalid status or unauthorized actor
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 28. Sequence diagram for “Handle a Chat Request”.*

### 6.3. Send and receive messages

```mermaid
sequenceDiagram
    autonumber
    actor A as Sender
    participant F as Sender's React Client
    participant B as Chat Backend
    participant D as MySQL
    participant R as Recipient's React Client
    A->>F: Send a message
    alt Text message
        F->>B: WebSocket chat.send
    else Message with attachment
        F->>B: POST /chat/{id}/messages
    end
    B->>D: Validate and save message
    D-->>B: Commit transaction
    B-->>F: Confirm message has been saved
    B-->>R: WebSocket chat-message
    R->>B: Synchronize conversation or history through REST
    B-->>R: Return message data
```

*Figure 29. Sequence diagram for “Send and Receive Messages”.*

### 6.4. Read message history and mark messages as read

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ChatMessageController and ChatConversationController
    participant D as System Data
    U->>F: Read history and mark messages as read
    F->>B: GET /chat/{id}/messages
    B->>D: Verify conversation membership and retrieve a history page
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: PUT /chat/{id}/read
        B->>D: Update the read position
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 30. Sequence diagram for “Read Message History and Mark Messages as Read”.*

### 6.5. Manage conversations and privacy settings

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ChatConversationController and ChatPrivacyController
    participant D as System Data
    U->>F: Manage conversations and privacy settings
    F->>B: PATCH /chat/{id}/preferences or PUT /chat/privacy
    B->>D: Update account-level preferences
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
    opt User proceeds to the next step
        F->>B: PUT or DELETE /chat/blocks/{username} when changing block status
        B->>D: Update block status
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 31. Sequence diagram for “Manage Conversations and Privacy Settings”.*

---

## 7. Notifications

### 7.1. Receive notifications through Outbox and WebSocket

```mermaid
sequenceDiagram
    autonumber
    participant N as Business Service
    participant D as MySQL
    participant W as Dispatcher and Worker
    participant P as NotificationPublisher
    participant F as Recipient's React Client
    F->>P: Open WebSocket /notifications/events
    P-->>F: ready
    N->>D: Commit business action and OutboxEvent
    N-->>W: Process Queued event after commit
    W->>D: Save Notification and complete OutboxEvent
    D-->>W: Commit successful
    W-->>P: Listener handles Changed event after commit
    alt A valid session exists on the same instance
        P-->>F: notification.created
        Note over F: Re-fetch the summary through REST
    else Recipient is offline
        Note over D,F: Notifications are retrieved through REST after reconnection
    end
```

*Figure 32. Sequence diagram for “Receive Notifications through Outbox and WebSocket”.*

### 7.2. Load notification list and unread count

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as NotificationController and NotificationService
    participant D as System Data
    U->>F: Load notification list and unread count
    F->>B: GET /notifications/unread-count
    B->>D: Aggregate notification status for the current recipient
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
    opt User proceeds to the next step
        F->>B: GET /notifications
        B->>D: Return paginated list and apply filters
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 33. Sequence diagram for “Load Notification List and Unread Count”.*

### 7.3. Mark or delete notifications

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as NotificationController and NotificationService
    participant D as System Data
    U->>F: Mark or delete notifications
    F->>B: PUT /notifications/{id}/read, PUT /notifications/read-all, or DELETE /notifications/read
    alt Requirements are met
        B->>D: Update recipient-scoped data and publish a signal if data changes
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display result
    else Notification does not belong to the account when marking an individual item as read
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
```

*Figure 34. Sequence diagram for “Mark or Delete Notifications”.*

### 7.4. Community notification preferences

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as CommunityNotificationPreferenceController
    participant D as System Data
    U->>F: Manage community notification preferences
    F->>B: GET /communities/{name}/notification-preferences
    B->>D: Verify membership and retrieve preferences
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
    opt User proceeds to the next step
        F->>B: PUT /communities/{name}/notification-preferences
        B->>D: Save the preference for receiving new-post notifications
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 35. Sequence diagram for “Community Notification Preferences”.*

---

## 8. Reports and administration

### 8.1. Submit a report

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ReportController and ReportService
    participant D as System Data
    U->>F: Submit a report
    F->>B: POST /reports
    B->>D: Validate target, save report, and create Outbox event
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display result
    opt User proceeds to the next step
        F->>B: GET /reports/me
        B->>D: Retrieve reports submitted by the current user
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 36. Sequence diagram for “Submit a Report”.*

### 8.2. Process reports

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as ManageReportController or ReportController
    participant D as System Data
    U->>F: Process reports
    F->>B: GET /admin/reports or /communities/{name}/reports
    alt Requirements are met
        B->>D: Verify management scope and retrieve reports
        D-->>B: Return data result
        B-->>F: Return API response
        F-->>U: Display results
    else Insufficient permissions or report is no longer in a valid state
        B-->>F: Return an appropriate error
        F-->>U: Display error
    end
    opt User proceeds to the next step
        F->>B: Call the resolve or reject route for the relevant scope
        B->>D: Update outcome and record a notification event
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 37. Sequence diagram for “Process Reports”.*

### 8.3. Manage users

```mermaid
sequenceDiagram
    autonumber
    actor U as Administrator
    participant F as React UI
    participant B as ManageUserController
    participant D as System Data
    U->>F: Manage users
    F->>B: GET /admin/users or /admin/users/{userId}
    B->>D: Verify administrator permissions and retrieve data
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: PATCH /admin/users/{userId}/lock or /unlock
        B->>D: Update account status
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 38. Sequence diagram for “Manage Users”.*

### 8.4. Moderate posts and communities

```mermaid
sequenceDiagram
    autonumber
    actor U as Administrator
    participant F as React UI
    participant B as ManagePostController and ManageCommunityController
    participant D as System Data
    U->>F: Moderate posts and communities
    F->>B: GET /admin/posts or /admin/communities
    B->>D: Retrieve targets within the administration scope
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: Call the route to delete or restore a post, or lock or unlock a community
        B->>D: Verify permissions and update status
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 39. Sequence diagram for “Moderate Posts and Communities”.*

### 8.5. Manage categories

```mermaid
sequenceDiagram
    autonumber
    actor U as Administrator
    participant F as React UI
    participant B as ManageCategoryController
    participant D as System Data
    U->>F: Manage categories
    F->>B: GET /admin/categories
    B->>D: Retrieve category list
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: POST /admin/categories, PATCH, or DELETE /admin/categories/{id}
        B->>D: Validate and update category data
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 40. Sequence diagram for “Manage Categories”.*

### 8.6. Manage reputation points

```mermaid
sequenceDiagram
    autonumber
    actor U as Administrator
    participant F as React UI
    participant B as ManageReputationController
    participant D as System Data
    U->>F: Manage reputation points
    F->>B: GET /admin/reputation/thresholds
    B->>D: Retrieve current thresholds
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: PUT /admin/reputation/thresholds
        B->>D: Validate and save new thresholds
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 41. Sequence diagram for “Manage Reputation Points”.*

### 8.7. Administration overview and activity logs

```mermaid
sequenceDiagram
    autonumber
    actor U as Administrator
    participant F as React UI
    participant B as AdminController and ManageActivityLogController
    participant D as System Data
    U->>F: View administration overview and activity logs
    F->>B: GET /admin/stats
    B->>D: Aggregate dashboard statistics
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: GET /admin/activity-logs when the activity-log UI is integrated
        B->>D: Verify permissions and return events according to filters
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 42. Sequence diagram for “Administration Overview and Activity Logs”.*

---

## 9. Advanced feeds

### 9.1. Trending ranking

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as PostController, PostQueryService, and TrendingScore
    participant D as System Data
    U->>F: View Trending ranking
    F->>B: GET /posts with tab=trending, page, and size
    B->>D: Filter eligible public posts, calculate vote scores by age, rank results, then paginate
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: GET /posts with the next page
        B->>D: Recalculate using current data and return the next page
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 43. Sequence diagram for “Trending Ranking”.*

### 9.2. Interest-based personalization — design

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant F as React UI
    participant B as Recommendation Ranking Service
    participant D as System Data
    U->>F: View personalized feed based on interests
    F->>B: Request personalized feed
    B->>D: Retrieve category and community profile, generate candidates, and apply access filters
    D-->>B: Return data result
    B-->>F: Return API response
    F-->>U: Display results
    opt User proceeds to the next step
        F->>B: Request the next page using a cursor
        B->>D: Read the session ordering and re-check permissions before returning the page
        D-->>B: Return result
        B-->>F: Return API response
        F-->>U: Update UI
    end
```

*Figure 44. Sequence diagram for “Interest-based Personalization — Design”.*

---

## Source code references

- **Backend:** Controllers under `backend/src/main/java/com/discuss/discuss/controller`, together with the Chat, Notification, and Post services, and the `TrendingScore` formula.
- **Frontend:** Home page, administration features, `useChatStore`, `useNotificationStore`, and the notification WebSocket connection.
