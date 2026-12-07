# Class diagram các entity

Sơ đồ entity chính của backend Discuss. Mã dưới đây dùng PlantUML thuần; khi mở bằng diagrams.net, chọn **Arrange → Insert → Advanced → PlantUML** và dán phần mã từ `@startuml` đến `@enduml`.

```plantuml
@startuml
title Class diagram các entity - Discuss

left to right direction
hide methods
skinparam monochrome true
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam linetype ortho

class User {
  - id: Long
  - username: String
  - email: String
  - role: UserRole
  - status: UserStatus
}

class UserProfile {
  - id: Long
  - displayName: String
  - bio: String
  - avatar: String
}

class UserPrivacySettings {
  - id: Long
  - showDateOfBirth: Boolean
  - showLocation: Boolean
  - allowChatRequests: Boolean
}

class AuthSession {
  - id: String
  - deviceName: String
  - expiresAt: Instant
  - revoked: Boolean
}

class RefreshToken {
  - id: Long
  - token: String
  - expiresAt: LocalDateTime
  - revoked: Boolean
}

class ReputationSettings {
  - id: Long
  - contributorThreshold: int
  - trustedThreshold: int
  - highlyTrustedThreshold: int
}

class Community {
  - id: Long
  - name: String
  - status: CommunityStatus
  - visibility: CommunityVisibility
}

class CommunityInfo {
  - id: Long
  - description: String
  - rules: String
  - avatar: String
}

class Category {
  - id: Long
  - name: String
  - slug: String
}

class CommunityMember {
  - id: Long
  - role: CommunityRole
  - status: MembershipStatus
}

class CommunityJoinRequest {
  - id: Long
  - status: Status
  - requestedAt: LocalDateTime
}

class BanHistory {
  - id: Long
  - reason: String
  - startedAt: LocalDateTime
  - endedAt: LocalDateTime
}

class Post {
  - id: Long
  - userId: Long
  - communityId: Long
  - status: PostStatus
  - isPinned: Boolean
  - createdAt: LocalDateTime
  - updatedAt: LocalDateTime
  - deletedAt: LocalDateTime
}

class PostContent {
  - id: Long
  - title: String
  - content: String
}

class PostMedia {
  - id: Long
  - postId: Long
  - mediaUrl: String
  - mediaType: MediaType
  - displayOrder: Integer
  - createdAt: LocalDateTime
}

class PostVote {
  - id: Long
  - userId: Long
  - postId: Long
  - voteType: VoteType
  - createdAt: LocalDateTime
}

class PostSave {
  - id: Long
  - userId: Long
  - postId: Long
  - createdAt: LocalDateTime
}

class PostReport {
  - id: Long
  - postId: Long
  - userId: Long
  - reason: String
  - status: ReportStatus
  - createdAt: LocalDateTime
}

class Comment {
  - id: Long
  - userId: Long
  - postId: Long
  - content: String
  - status: CommentStatus
  - createdAt: LocalDateTime
}

class CommentAttachment {
  - id: Long
  - objectKey: String
  - fileName: String
}

class CommentVote {
  - id: Long
  - voteType: VoteType
}

class CommentReport {
  - id: Long
  - reason: String
  - status: ReportStatus
}

class Conversation {
  - id: Long
}

class ConversationMember {
  - id: Long
  - conversationId: Long
  - userId: Long
  - muted: Boolean
}

class Message {
  - id: Long
  - conversationId: Long
  - senderId: Long
  - body: String
}

class MessageAttachment {
  - id: Long
  - messageId: Long
  - objectKey: String
}

class MessageReaction {
  - id: Long
  - messageId: Long
  - userId: Long
  - emoji: String
}

class ChatRequest {
  - id: Long
  - conversationId: Long
  - senderId: Long
  - recipientId: Long
  - status: Status
}

class UserBlock {
  - id: Long
  - blockerId: Long
  - blockedId: Long
}

class ChatMessageReport {
  - id: Long
  - messageId: Long
  - status: ReportStatus
}

class Notification {
  - id: Long
  - recipientId: Long
  - type: NotificationType
  - readAt: LocalDateTime
}

class OutboxEvent {
  - id: Long
  - eventType: NotificationEventType
  - status: OutboxStatus
}

class CommunityReport {
  - id: Long
  - communityId: Long
  - userId: Long
  - reason: String
  - status: ReportStatus
}

enum UserRole {
  USER
  ADMIN
}

enum UserStatus {
  ACTIVE
  PENDING
  LOCKED
  DELETED
}

enum CommunityStatus {
  ACTIVE
  BANED
}

enum CommunityVisibility {
  PUBLIC
  PRIVATE
}

enum CommunityRole {
  MEMBER
  MODERATOR
  OWNER
}

enum MembershipStatus {
  ACTIVE
  LEFT
  KICKED
  BANNED
}

enum PostStatus {
  PUBLISHED
  HIDDEN
  DELETED
}

enum MediaType {
  IMAGE
  VIDEO
}

enum VoteType {
  UP
  DOWN
}

enum CommentStatus {
  VISIBLE
  HIDDEN
  DELETED
}

enum ReportStatus {
  PENDING
  RESOLVED
  REJECTED
}

enum NotificationType {
  CHAT_REQUEST_RECEIVED
  CHAT_MESSAGE_RECEIVED
  COMMUNITY_POST_CREATED
  POST_COMMENTED
  COMMENT_REPLIED
  REPORT_SUBMITTED
  REPORT_REVIEWED
  REPORT_WARNING
  COMMUNITY_JOIN_CONFIRMED
  COMMUNITY_MEMBER_JOINED
  COMMUNITY_JOIN_REQUEST_SENT
  COMMUNITY_JOIN_REQUEST_RECEIVED
  COMMUNITY_JOIN_APPROVED
  COMMUNITY_JOIN_REJECTED
  COMMUNITY_LOCKED
}

enum OutboxStatus {
  PENDING
  COMPLETED
  FAILED
}

User "1" -- "0..1" UserProfile : profile
User "1" -- "0..1" UserPrivacySettings : settings
User "1" -- "0..*" AuthSession : sessions
User "1" -- "0..*" RefreshToken : tokens
AuthSession "1" -- "0..*" RefreshToken
User "1" -- "0..*" Community : owns
Community "1" -- "0..1" CommunityInfo
Category "1" -- "0..*" CommunityInfo
Community "1" -- "0..*" CommunityMember
User "1" -- "0..*" CommunityMember
Community "1" -- "0..*" CommunityJoinRequest
User "1" -- "0..*" CommunityJoinRequest : applicant / reviewer
Community "1" -- "0..*" BanHistory
User "1" -- "0..*" BanHistory : user / moderator
User "1" -- "0..*" Post : author
Community "1" -- "0..*" Post
Post "1" -- "0..1" PostContent
Post "1" -- "0..*" PostMedia
Post "1" -- "0..*" PostVote
User "1" -- "0..*" PostVote
Post "1" -- "0..*" PostSave
User "1" -- "0..*" PostSave
Post "1" -- "0..*" PostReport
User "1" -- "0..*" PostReport : reporter / handler
Post "1" -- "0..*" Comment
Comment "0..1" -- "0..*" Comment : parent / replies
User "1" -- "0..*" Comment
Comment "1" -- "0..*" CommentAttachment
Comment "1" -- "0..*" CommentVote
User "1" -- "0..*" CommentVote
Comment "1" -- "0..*" CommentReport
User "1" -- "0..*" CommentReport : reporter / handler
Conversation "1" .. "0..*" ConversationMember : conversationId
User "1" .. "0..*" ConversationMember : userId
Conversation "1" .. "0..*" Message : conversationId
User "1" .. "0..*" Message : senderId
Message "1" .. "0..*" MessageAttachment : messageId
Message "1" .. "0..*" MessageReaction : messageId
User "1" .. "0..*" MessageReaction : userId
Conversation "1" .. "0..*" ChatRequest : conversationId
User "1" -- "0..*" ChatMessageReport : reporter / handler
User "1" -- "0..*" Notification : actor
User "1" .. "0..*" Notification : recipientId
User "1" .. "0..*" OutboxEvent : actorId
Community "1" -- "0..*" CommunityReport
User "1" -- "0..*" CommunityReport : reporter / handler
User "0..*" -- "1" UserRole
User "0..*" -- "1" UserStatus
Community "0..*" -- "1" CommunityStatus
Community "0..*" -- "1" CommunityVisibility
CommunityMember "0..*" -- "1" CommunityRole
CommunityMember "0..*" -- "1" MembershipStatus
Post "0..*" -- "1" PostStatus
PostMedia "0..*" -- "1" MediaType
PostVote "0..*" -- "1" VoteType
Comment "0..*" -- "1" CommentStatus
PostReport "0..*" -- "1" ReportStatus
CommentReport "0..*" -- "1" ReportStatus
ChatMessageReport "0..*" -- "1" ReportStatus
CommunityReport "0..*" -- "1" ReportStatus
Notification "0..*" -- "1" NotificationType
OutboxEvent "0..*" -- "1" OutboxStatus

note bottom
  Nét liền: quan hệ được khai báo bằng tham chiếu JPA.
  Nét đứt: liên kết logic lưu bằng ID.
  Các enum được nối với entity tương ứng để thể hiện kiểu thuộc tính.
end note
@enduml
```
