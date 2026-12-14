export type UserRole = 'GUEST' | 'USER' | 'MODERATOR' | 'OWNER' | 'ADMIN';

export type AccountStatus = 'ACTIVE' | 'SUSPENDED' | 'BANNED' | 'PENDING' | 'LOCKED' | 'DELETED';

export interface PrivacySettings {
  showDateOfBirth: boolean;
  showLocation: boolean;
  showBio: boolean;
  showEmail: boolean;
  showGender: boolean;
  showWebsite: boolean;
  showOccupation: boolean;
  showInterests: boolean;
  showCommunities: boolean;
}

export interface AppearanceSettings {
  theme: 'dark' | 'light' | 'system';
  accentColor: string;
  density: 'comfortable' | 'compact';
  fontSize: 'small' | 'medium' | 'large';
  animationIntensity: 'full' | 'reduced' | 'off';
  sidebarCollapsed: boolean;
  sidebarHidden: boolean;
  feedLayout: 'card' | 'compact';
}

export interface User {
  id: string;
  username: string;
  displayName: string;
  email: string;
  googleEmail?: string | null;
  provider?: 'LOCAL' | 'GOOGLE';
  avatarUrl: string;
  bannerUrl: string;
  bio: string;
  location?: string;
  dateOfBirth?: string;
  gender?: string;
  website?: string;
  occupation?: string;
  interests?: string;
  communities?: { name: string; memberCount: number; role: 'OWNER' | 'MODERATOR' | 'MEMBER' }[];
  privacy: PrivacySettings;
  role: UserRole;
  status: AccountStatus;
  createdAt: string;
  karma: number;
  reputation?: {
    score: number;
    rank: 'MEMBER' | 'CONTRIBUTOR' | 'TRUSTED' | 'HIGHLY_TRUSTED';
    hasReputationBadge: boolean;
  };
}

export type CommunityCategory = 
  | 'Lập trình'
  | 'Frontend'
  | 'Backend'
  | 'Công nghệ'
  | 'Thiết kế'
  | 'Giải trí'
  | 'Games'
  | 'Giáo dục';

export type CommunityVisibility = 'PUBLIC' | 'PRIVATE';
export type CommunityMemberRole = 'OWNER' | 'MODERATOR' | 'MEMBER' | 'NONE';

export interface CommunityRule {
  id: string;
  title: string;
  description: string;
}

export interface Community {
  id: string;
  name: string; // url slug e.g. "lap-trinh-viet-nam"
  displayName: string;
  description: string;
  avatarUrl: string;
  bannerUrl: string;
  category: CommunityCategory;
  visibility: CommunityVisibility;
  requiresJoinApproval: boolean;
  status: 'ACTIVE' | 'RESTRICTED' | 'BANNED';
  memberCount: number;
  currentUserRole: CommunityMemberRole;
  joinRequestPending?: boolean;
  ownerId: string;
  ownerUsername: string;
  createdAt: string;
  rules: string;
}

export type PostType = 'TEXT' | 'LINK';
export type PostMediaType = 'IMAGE' | 'VIDEO';
export interface PostMediaInput {
  caption?: string | null;
  type: PostMediaType;
  objectKey: string;
  fileIndex?: number;
}
export interface PostImage {
  objectKey: string | null;
  url: string;
  position: number;
  inlineImage: boolean;
}
export interface PostMedia extends PostImage {
  caption?: string | null;
  type: PostMediaType;
}
export interface PostInput {
  communityName: string;
  title: string;
  type: 'TEXT';
  content: string;
  media: PostMediaInput[];
  files?: File[];
}
export interface Post {
  id: string;
  communityName: string;
  communityDisplayName: string;
  communityAvatar: string;
  author: {
    id: string;
    username: string;
    displayName: string;
    avatarUrl: string;
    role?: UserRole;
  };
  title: string;
  content: string;
  type?: PostType;
  media?: PostMedia[];
  linkUrl?: string | null;
  updatedAt?: string;
  mediaUrl?: string;
  mediaType?: 'image' | 'code' | 'link';
  codeSnippet?: {
    language: string;
    code: string;
  };
  voteScore: number;
  commentCount: number;
  userVote: 'UP' | 'DOWN' | null;
  isSaved: boolean;
  createdAt: string;
  pinned?: boolean;
  savedAt?: string | null;
}

export interface CommentAttachment {
  expiresAt?: string;
  url: string;
  id: string;
  fileName: string;
  contentType: string;
  size: number;
}
export interface Comment {
  attachments?: CommentAttachment[];
  status?: 'VISIBLE' | 'HIDDEN' | 'DELETED';
  id: string;
  postId: string;
  author: {
    id: string;
    username: string;
    displayName: string;
    avatarUrl: string;
    isAuthor?: boolean;
    role?: UserRole;
  };
  content: string;
  parentCommentId: string | null;
  voteScore: number;
  userVote: 'UP' | 'DOWN' | null;
  replies?: Comment[];
  createdAt: string;
}

export type ReportContentType = ReportTargetType | 'USER';
export type ReportTargetType = 'POST' | 'COMMENT' | 'COMMUNITY' | 'MESSAGE';
export type ReportReason = 'SPAM' | 'HARASSMENT' | 'HATE_SPEECH' | 'INAPPROPRIATE_CONTENT' | 'MISINFORMATION' | 'OTHER';
export interface CreateReportRequest {
  targetType: ReportTargetType;
  targetId: number;
  reason: ReportReason;
  description?: string;
}
export type ReportStatus = 'PENDING' | 'RESOLVED' | 'REJECTED';

export interface MyReport {
  id: number;
  targetType: ReportTargetType;
  targetId: number;
  communityName: string;
  reason: ReportReason;
  description: string | null;
  status: ReportStatus;
  createdAt: string;
  resolvedAt: string | null;
}

export interface Report {
  id: string;
  contentType: ReportContentType;
  contentId: string;
  contentTitle?: string;
  contentSnippet?: string;
  communityName?: string;
  reporterUsername: string;
  targetUsername?: string;
  reason: string;
  description?: string;
  status: ReportStatus;
  resolutionNote?: string;
  createdAt: string;
}

export interface CommunityMember {
  id: string;
  username: string;
  displayName: string;
  avatarUrl: string;
  role: 'OWNER' | 'MODERATOR' | 'MEMBER';
  joinedAt: string;
  status: 'ACTIVE' | 'MUTED' | 'BANNED';
}

export type NotificationType = 'COMMUNITY_POST_CREATED' | 'POST_COMMENTED' | 'COMMENT_REPLIED'
  | 'REPORT_SUBMITTED' | 'REPORT_REVIEWED' | 'REPORT_WARNING'
  | 'COMMUNITY_JOIN_CONFIRMED' | 'COMMUNITY_MEMBER_JOINED'
  | 'COMMUNITY_JOIN_REQUEST_SENT' | 'COMMUNITY_JOIN_REQUEST_RECEIVED'
  | 'COMMUNITY_JOIN_APPROVED' | 'COMMUNITY_JOIN_REJECTED' | 'COMMUNITY_LOCKED' | 'COMMUNITY_UNLOCKED' | 'NEW_FOLLOWER' | 'REPUTATION_BADGE_EARNED';

export interface FollowSummary {
  following: boolean;
  followersCount: number;
  followingCount: number;
}

export interface FollowUser {
  id: string | number;
  username: string;
  displayName: string;
  avatarUrl: string | null;
}

export interface FollowUserPage {
  content: FollowUser[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface NotificationItem {
  id: string;
  type: NotificationType;
  actor: {
    username: string;
    displayName: string;
    avatarUrl: string;
  } | null;
  communityName?: string | null;
  communityAvatarUrl?: string | null;
  message: string;
  targetUrl: string;
  isRead: boolean;
  createdAt: string;
}
