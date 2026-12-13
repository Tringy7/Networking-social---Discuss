import React, { useEffect, useState } from 'react';
import { useParams, Link, useSearchParams } from 'react-router-dom';
import { useChatStore } from '../../store/useChatStore';
import { useAuthStore } from '../../store/useAuthStore';
import { usePostStore } from '../../store/usePostStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import { useToastStore } from '../../store/useToastStore';
import { followService, userService } from '../../services';
import { User } from '../../types';
import ContextPanel from '../../components/layout/ContextPanel';
import PostCard from '../../components/post/PostCardView';
import InfiniteScrollSentinel from '../../components/common/InfiniteScrollSentinel';
import { PostFeedSkeleton } from '../../components/common/LoadingSkeletons';
import Avatar from '../../components/ui/Avatar';
import EntityBanner from '../../components/ui/EntityBanner';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import EntityImageActions from '../../components/ui/EntityImageActions';
import { Tabs, TabsList, TabsTrigger, TabsContent } from '../../components/ui/tabs';
import SavedPostsPage from '../saved/SavedPostsPage';
import MyReportsPage from '../reports/MyReportsPage';
import './profileLibrary.css';
import ImageCropEditor from '../../components/profile/ImageCropEditor';
import UserFollowList from './UserFollowList';
import {
  Calendar,
  MapPin,
  Cake,
  Edit3,
  Share2,
  FileText,
  MessageSquare,
  BadgeCheck,
  Mail,
  UserRound,
  Bookmark,
  Flag,
  Users,
  UserPlus,
  Globe,
  BriefcaseBusiness,
  Heart,
  ExternalLink,
  Settings,
} from 'lucide-react';

const genderLabels: Record<string, string> = {
  MALE: 'Nam',
  FEMALE: 'Nữ',
  OTHER: 'Khác',
  PREFER_NOT_TO_SAY: 'Không muốn tiết lộ',
};

const reputationRankLabels = {
  MEMBER: 'Thành viên',
  CONTRIBUTOR: 'Người đóng góp',
  TRUSTED: 'Uy tín',
  HIGHLY_TRUSTED: 'Uy tín cao',
};

interface CachedProfileSnapshot {
  viewerKey: string;
  user: User;
  followSummary: { following: boolean; followersCount: number; followingCount: number } | null;
}
const profileCache = new Map<string, CachedProfileSnapshot>();

export const UserProfilePage: React.FC = () => {
  const [params, setParams] = useSearchParams();
  const { username } = useParams<{ username: string }>();
  const { user: currentUser, authStatus, uploadAvatar, uploadBanner } = useAuthStore();
  const { posts, userFeedMeta, loadUserPosts } = usePostStore();
  const myCommunities = useCommunityStore(state => state.myCommunities);
  const hydrateMine = useCommunityStore(state => state.hydrateMine);
  const { addToast } = useToastStore();

  const viewerKey = currentUser?.username ?? '';
  const cachedProfile = username ? profileCache.get(`${viewerKey}:${username}`) : undefined;
  const cachedFeedMeta = username ? userFeedMeta[username] : undefined;

  const [isAvatarEditorOpen, setIsAvatarEditorOpen] = useState(false);
  const [isSavingAvatar, setIsSavingAvatar] = useState(false);
  const [isBannerEditorOpen, setIsBannerEditorOpen] = useState(false);
  const [isSavingBanner, setIsSavingBanner] = useState(false);
  const [profileUser, setProfileUser] = useState<User | null>(() => cachedProfile?.user ?? null);
  const [profileLoading, setProfileLoading] = useState(() => !cachedProfile);
  const [followSummary, setFollowSummary] = useState<{ following: boolean; followersCount: number; followingCount: number } | null>(() => cachedProfile?.followSummary ?? null);
  const [followSaving, setFollowSaving] = useState(false);
  const [myCommunitiesLoading, setMyCommunitiesLoading] = useState(false);
  const [myCommunitiesFailed, setMyCommunitiesFailed] = useState(false);
  const [communityRetry, setCommunityRetry] = useState(0);

  const [postTotal, setPostTotal] = useState<number | undefined>(() => cachedFeedMeta?.total);
  const [postPage, setPostPage] = useState(() => cachedFeedMeta?.page ?? 0);
  const [hasMorePosts, setHasMorePosts] = useState(() => cachedFeedMeta?.hasMore ?? false);
  const [postsLoading, setPostsLoading] = useState(false);
  useEffect(() => {
    if (!username) return;
    const meta = usePostStore.getState().userFeedMeta[username];
    if (meta) {
      setPostPage(meta.page);
      setHasMorePosts(meta.hasMore);
      setPostTotal(meta.total);
      setPostsLoading(false);
      return;
    }
    let active = true;
    setPostPage(0); setPostsLoading(true); setPostTotal(undefined);
    loadUserPosts(username).then(result => { if (active) { setHasMorePosts(!result.last); setPostTotal(result.totalElements); } })
      .catch((error: unknown) => { if (active) addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'); })
      .finally(() => { if (active) setPostsLoading(false); });
    return () => { active = false; };
  }, [username, currentUser?.username, loadUserPosts, addToast]);

  const isMe = Boolean(currentUser && currentUser.username === username);
  useEffect(() => {
    if (!isMe || !currentUser?.id) {
      setMyCommunitiesLoading(false);
      setMyCommunitiesFailed(false);
      return;
    }
    let active = true;
    setMyCommunitiesLoading(true);
    setMyCommunitiesFailed(false);
    hydrateMine().catch((error: unknown) => {
      if (!active) return;
      setMyCommunitiesFailed(true);
      addToast(error instanceof Error ? error.message : 'Không thể tải cộng đồng của bạn.', 'error');
    }).finally(() => {
      if (active) setMyCommunitiesLoading(false);
    });
    return () => { active = false; };
  }, [addToast, communityRetry, currentUser?.id, hydrateMine, isMe]);

  const requestedTab = params.get('tab');
  const profileTab = requestedTab === 'about' || requestedTab === 'followers' || requestedTab === 'following'
    || (isMe && (requestedTab === 'saved' || requestedTab === 'reports'))
    ? requestedTab : 'posts';

  useEffect(() => {
    // Wait for session restoration so a link to our own profile does not first
    // issue a public-profile request using the username from the URL.
    if (authStatus === 'INITIALIZING') return;
    if (!username) {
      setProfileUser(null);
      setProfileLoading(false);
      return;
    }
    const cacheKey = `${viewerKey}:${username}`;
    const existing = profileCache.get(cacheKey);
    let active = true;
    if (existing) {
      setProfileUser(existing.user);
      setFollowSummary(existing.followSummary);
      setProfileLoading(false);
    } else {
      setProfileLoading(true);
    }
    // The URL contains a username for shareable profile links, but the signed-in
    // user's profile must come from the authenticated endpoint. This also keeps
    // the page fresh after profile edits in another tab/session.
    const request = isMe
      ? userService.getMe().then((response): User => ({
          id: String(response.id),
          username: response.username,
          displayName: response.profile?.displayName || response.username,
          email: response.email,
          avatarUrl: response.profile?.avatar || '',
          bannerUrl: response.profile?.banner || '',
          bio: response.profile?.bio || '',
          location: response.profile?.location || undefined,
          dateOfBirth: response.profile?.dateOfBirth || undefined,
          gender: response.profile?.gender || undefined,
          website: response.profile?.website || undefined,
          occupation: response.profile?.occupation || undefined,
          interests: response.profile?.interests || undefined,
          privacy: {
            showDateOfBirth: response.privacySettings?.showDateOfBirth ?? false,
            showLocation: response.privacySettings?.showLocation ?? false,
            showBio: response.privacySettings?.showBio ?? true,
            showEmail: response.privacySettings?.showEmail ?? false,
            showGender: response.privacySettings?.showGender ?? true,
            showWebsite: response.privacySettings?.showWebsite ?? true,
            showOccupation: response.privacySettings?.showOccupation ?? true,
            showInterests: response.privacySettings?.showInterests ?? true,
            showCommunities: response.privacySettings?.showCommunities ?? true,
          },
          role: response.role,
          status: response.status,
          createdAt: response.createdAt || '',
          karma: response.reputation?.score ?? 0,
          reputation: response.reputation,
        }))
      : userService.getPublicProfile(username);
    request.then((profile) => {
      if (active) {
        setProfileUser((prev) => {
          const next = prev && prev.username === profile.username && prev.communities && !profile.communities
            ? { ...profile, communities: prev.communities }
            : profile;
          profileCache.set(cacheKey, {
            viewerKey,
            user: next,
            followSummary: profileCache.get(cacheKey)?.followSummary ?? null,
          });
          return next;
        });
      }
    }).catch((error: unknown) => {
      if (active) {
        if (!existing) setProfileUser(null);
        addToast(error instanceof Error ? error.message : 'Không thể tải hồ sơ người dùng.', 'error');
      }
    }).finally(() => {
      if (active) setProfileLoading(false);
    });
    return () => {
      active = false;
    };
  }, [addToast, authStatus, currentUser, isMe, username, viewerKey]);

  useEffect(() => {
    if (!isMe || !profileUser || profileUser.username !== username) return;
    const communities = myCommunities.map(community => ({
      name: community.name,
      memberCount: community.memberCount,
      role: community.currentUserRole === 'OWNER' || community.currentUserRole === 'MODERATOR'
        ? community.currentUserRole : 'MEMBER',
    }));
    setProfileUser(current => {
      if (!current || current.username !== username
          || JSON.stringify(current.communities) === JSON.stringify(communities)) return current;
      const next = { ...current, communities };
      const cacheKey = `${viewerKey}:${username}`;
      const entry = profileCache.get(cacheKey);
      if (entry) profileCache.set(cacheKey, { ...entry, user: next });
      return next;
    });
  }, [isMe, myCommunities, profileUser?.id, username, viewerKey]);

  useEffect(() => {
    if (!profileUser) return;
    const cacheKey = `${viewerKey}:${profileUser.username}`;
    let active = true;
    followService.getSummary(profileUser.id).then(summary => {
      if (active) {
        setFollowSummary(summary);
        const entry = profileCache.get(cacheKey);
        if (entry) profileCache.set(cacheKey, { ...entry, followSummary: summary });
      }
    }).catch((error: unknown) => {
      if (active) addToast(error instanceof Error ? error.message : 'Không thể tải thông tin theo dõi.', 'error');
    });
    return () => { active = false; };
  }, [addToast, profileUser?.id, profileUser?.username, viewerKey]);

  const toggleFollow = async () => {
    if (!profileUser || !followSummary || followSaving) return;
    setFollowSaving(true);
    try {
      const updated = followSummary.following
        ? await followService.unfollow(profileUser.id)
        : await followService.follow(profileUser.id);
      setFollowSummary(updated);
    } catch (error) {
      addToast(error instanceof Error ? error.message : 'Không thể cập nhật theo dõi.', 'error');
    } finally {
      setFollowSaving(false);
    }
  };

  const closeAvatarEditor = () => setIsAvatarEditorOpen(false);
  const closeBannerEditor = () => setIsBannerEditorOpen(false);
  if (profileLoading) {
    return <div role="status" className="py-12 text-center text-sm text-[var(--text-secondary)]">Đang tải hồ sơ...</div>;
  }
  if (!profileUser) {
    return <div role="status" className="py-12 text-center text-sm text-[var(--text-secondary)]">Không tìm thấy người dùng.</div>;
  }

  const userPosts = posts.filter((p) => p.author.username === profileUser.username);
  const reputation = profileUser.reputation;
  const joinedDate = new Date(profileUser.createdAt);
  const joinedLabel = Number.isNaN(joinedDate.getTime())
    ? 'Chưa có thông tin'
    : joinedDate.toLocaleDateString('vi-VN');
  const genderLabel = genderLabels[profileUser.gender?.toUpperCase() ?? ''];
  const birthDate = profileUser.dateOfBirth?.replace(/^(\d{4})-(\d{2})-(\d{2})$/, '$3/$2/$1');
  const profileFacts = [
    { label: 'Tham gia từ', value: joinedLabel, icon: Calendar },
    { label: 'Giới tính', value: profileUser.privacy.showGender ? genderLabel : undefined, icon: UserRound },
    { label: 'Địa điểm', value: profileUser.privacy.showLocation ? profileUser.location : undefined, icon: MapPin },
    { label: 'Ngày sinh', value: profileUser.privacy.showDateOfBirth ? birthDate : undefined, icon: Cake },
    { label: 'Email', value: profileUser.privacy.showEmail ? profileUser.email : undefined, icon: Mail },
    { label: 'Website', value: profileUser.privacy.showWebsite ? profileUser.website : undefined, icon: Globe },
    { label: 'Nghề nghiệp / chuyên môn', value: profileUser.privacy.showOccupation ? profileUser.occupation : undefined, icon: BriefcaseBusiness },
    { label: 'Sở thích', value: profileUser.privacy.showInterests ? profileUser.interests : undefined, icon: Heart },
  ];
  const visibleCommunities = profileUser.privacy.showCommunities
    ? profileUser.communities ?? []
    : [];
  const visibleBio = profileUser.privacy.showBio ? profileUser.bio.trim() : '';
  const websiteHref = (profileUser.privacy.showWebsite) ? (() => {
    try {
      const website = new URL(profileUser.website ?? '');
      return website.protocol === 'http:' || website.protocol === 'https:' ? website.href : undefined;
    } catch {
      return undefined;
    }
  })() : undefined;

  const handleShareProfile = () => {
    navigator.clipboard?.writeText(`${window.location.origin}/u/${encodeURIComponent(profileUser.username)}`);
    addToast('Đã sao chép liên kết trang cá nhân!', 'success');
  };

  return (
    <div className="profile-page text-left">
      <section className="profile-editorial" aria-label="Hồ sơ người dùng">
        <header className="profile-masthead">
        <EntityBanner src={profileUser.bannerUrl} alt={`${profileUser.displayName} - ảnh bìa`} variant="user" className="profile-cover">
          <EntityImageActions key={`${profileUser.username}-banner`} src={profileUser.bannerUrl} kind="banner"
            name={profileUser.displayName} href={`/u/${profileUser.username}`} handle={`u/${profileUser.username}`} avatarUrl={profileUser.avatarUrl}
            onEdit={isMe ? () => setIsBannerEditorOpen(true) : undefined} />
        </EntityBanner>

        <div className="profile-identity">
          <div className="profile-avatar-position">
            <EntityImageActions key={`${profileUser.username}-avatar`} src={profileUser.avatarUrl} kind="avatar"
              name={profileUser.displayName} href={`/u/${profileUser.username}`} handle={`u/${profileUser.username}`} avatarUrl={profileUser.avatarUrl}
              onEdit={isMe ? () => setIsAvatarEditorOpen(true) : undefined}>
              <Avatar src={profileUser.avatarUrl} alt={profileUser.displayName} size="2xl" className="h-full w-full border-4 border-[var(--bg-surface)]" />
            </EntityImageActions>
          </div>
          <div className="profile-name-row">
            <div className="profile-name-wrap">
              <div className="profile-display-name">
                <h1 className="editorial-title profile-name text-[var(--text-primary)]">
                  {profileUser.displayName}
                </h1>
                {reputation?.hasReputationBadge && (
                  <span title="Uy tín cộng đồng" role="img" aria-label="Uy tín cộng đồng" className="shrink-0 text-[var(--color-info)]">
                    <BadgeCheck size={22} aria-hidden="true" />
                  </span>
                )}
                {profileUser.role === 'OWNER' && <Badge role="OWNER" />}
                {profileUser.role === 'MODERATOR' && <Badge role="MODERATOR" />}
                {profileUser.role === 'ADMIN' && <Badge role="ADMIN" />}
              </div>
              <p className="profile-handle">@{profileUser.username}</p>
            </div>
            <div className="profile-actions flex shrink-0 items-center gap-1.5 sm:gap-2">
              {isMe ? (
                <Link to="/settings/profile" className="profile-edit-link">
                  <Edit3 size={14} aria-hidden="true" /> Chỉnh sửa
                </Link>
              ) : (
                <>
                  {currentUser ? (
                    <Button onClick={() => useChatStore.getState().openWindow(username)} variant="primary" size="sm" leftIcon={<MessageSquare className="w-4 h-4" />}>
                      Nhắn tin
                    </Button>
                  ) : (
                  <Link to={`/messages?to=${encodeURIComponent(username ?? '')}`} className="profile-edit-link">
                    <MessageSquare size={14} aria-hidden="true" /> Nhắn tin
                  </Link>
                  )}
                  {currentUser ? <Button type="button" variant={followSummary?.following ? 'secondary' : 'primary'} size="sm"
                    disabled={!followSummary} isLoading={followSaving} aria-pressed={followSummary?.following ?? false}
                    leftIcon={<UserPlus className="h-4 w-4" />} onClick={() => void toggleFollow()}>
                    {followSummary?.following ? 'Đang theo dõi' : 'Theo dõi'}
                  </Button> : <Link to="/login" className="profile-edit-link"><UserPlus size={14} aria-hidden="true" /> Theo dõi</Link>}
                </>
              )}

              <button
                onClick={handleShareProfile}
                className="rounded-full border border-[var(--border-color)] bg-[var(--bg-main)] p-2 text-[var(--text-secondary)] transition-colors hover:bg-[var(--bg-hover)] hover:text-[var(--text-primary)] sm:p-2.5"
                title="Chia sẻ hồ sơ"
                aria-label="Chia sẻ hồ sơ"
              >
                <Share2 className="w-4 h-4" />
              </button>
            </div>
          </div>

        </div>
        </header>

      <Tabs value={profileTab} className="profile-tabs" onValueChange={value => {
        const next = new URLSearchParams(params);
        if (value === 'posts') next.delete('tab'); else next.set('tab', String(value));
        setParams(next, { preventScrollReset: true });
      }}>
        <TabsList className="profile-tab-list" aria-label="Nội dung hồ sơ">
          <TabsTrigger value="posts"><FileText size={16} /> Bài viết</TabsTrigger>
          <TabsTrigger value="about"><UserRound size={16} /> Giới thiệu</TabsTrigger>
          <TabsTrigger value="followers"><Users size={16} /> Người theo dõi</TabsTrigger>
          <TabsTrigger value="following"><UserPlus size={16} /> Đang theo dõi</TabsTrigger>
          {isMe && <TabsTrigger value="saved"><Bookmark size={16} /> Đã lưu</TabsTrigger>}
          {isMe && <TabsTrigger value="reports"><Flag size={16} /> Báo cáo của tôi</TabsTrigger>}
        </TabsList>
        <TabsContent value="posts"><div className="workspace-columns profile-workspace-columns">
        <section className="profile-activity min-w-0" aria-label="Bài viết">
          {postsLoading && userPosts.length === 0 ? (
            <PostFeedSkeleton count={3} />
          ) : (
            <div className="discussion-list discussion-cards">
              {userPosts.length > 0 ? (
                userPosts.map((p) => <PostCard key={p.id} post={p} />)
              ) : (
                <div className="profile-empty" role="status">
                  <FileText size={24} aria-hidden="true" />
                  <h2>Chưa có bài viết</h2>
                  <p>Bài viết chia sẻ trong cộng đồng sẽ xuất hiện ở đây.</p>
                  {isMe && <Link to="/explore" className="profile-empty-action">Khám phá cộng đồng</Link>}
                </div>
              )}
            </div>
          )}

          <InfiniteScrollSentinel
            hasMore={hasMorePosts}
            loading={postsLoading}
            onLoadMore={async () => {
              setPostsLoading(true);
              try {
                const result = await loadUserPosts(profileUser.username, postPage + 1);
                setHasMorePosts(!result.last);
                setPostTotal(result.totalElements);
                setPostPage((prev) => prev + 1);
              } catch (error) {
                addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error');
                throw error;
              } finally {
                setPostsLoading(false);
              }
            }}
          />
        </section>
        <ContextPanel title="Tổng quan hồ sơ" subtitle={`@${profileUser.username}`} items={[]}>
          {visibleBio && <p className="workspace-context-bio profile-ov-bio">{visibleBio}</p>}
          <ul className="profile-ov-stats" aria-label="Thống kê hồ sơ">
            <li><strong>{postTotal?.toLocaleString('vi-VN') ?? '—'}</strong><span>Bài viết</span></li>
            <li><strong>{(reputation?.score ?? profileUser.karma ?? 0).toLocaleString('vi-VN')}</strong><span>Điểm uy tín</span></li>
            <li><Link to={`/u/${encodeURIComponent(profileUser.username)}?tab=followers`}><strong>{followSummary?.followersCount?.toLocaleString('vi-VN') ?? '—'}</strong><span>Người theo dõi</span></Link></li>
            <li><Link to={`/u/${encodeURIComponent(profileUser.username)}?tab=following`}><strong>{followSummary?.followingCount?.toLocaleString('vi-VN') ?? '—'}</strong><span>Đang theo dõi</span></Link></li>
          </ul>
          <div className="profile-ov-rank">
            <BadgeCheck size={16} aria-hidden="true" />
            <span>{reputationRankLabels[reputation?.rank ?? 'MEMBER']}</span>
            {reputation?.hasReputationBadge && <small>Huy hiệu uy tín</small>}
          </div>
          <ul className="profile-ov-facts">
            {profileFacts.map(({ label, value, icon: Icon }) => value && (
              <li key={label} title={`${label}: ${value}`}>
                <Icon size={15} aria-hidden="true" />
                <span className="sr-only">{label}: </span>
                {label === 'Website' && websiteHref ? (
                  <a href={websiteHref} target="_blank" rel="noreferrer noopener">{value}</a>
                ) : <span>{label === 'Tham gia từ' ? `Tham gia ${value}` : label === 'Ngày sinh' ? `Sinh ngày ${value}` : value}</span>}
              </li>
            ))}
          </ul>
          {profileUser.privacy.showCommunities && <section className="profile-ov-communities" aria-labelledby="profile-community-heading">
            <h3 id="profile-community-heading">Cộng đồng <span>{visibleCommunities.length}</span></h3>
            {visibleCommunities.length ? (
              <ul>
                {visibleCommunities.map(community => (
                  <li key={community.name}>
                    <Link to={`/c/${encodeURIComponent(community.name)}`}>
                      <span className="profile-ov-avatar" aria-hidden="true">{community.name.charAt(0).toUpperCase()}</span>
                      <span><strong>c/{community.name}</strong><small>{community.memberCount.toLocaleString('vi-VN')} thành viên{community.role !== 'MEMBER' ? ` · ${community.role === 'OWNER' ? 'Chủ cộng đồng' : 'Điều hành viên'}` : ''}</small></span>
                    </Link>
                  </li>
                ))}
              </ul>
            ) : (
              <p>{isMe ? 'Tham gia cộng đồng để chúng xuất hiện ở đây.' : 'Chưa hiển thị cộng đồng nào.'}</p>
            )}
          </section>}
          {isMe && (
            <div className="profile-ov-actions">
              <Link to="/settings/profile"><Settings size={14} aria-hidden="true" />Chỉnh sửa hồ sơ</Link>
              <Link to="/settings/privacy">Quyền riêng tư</Link>
            </div>
          )}
        </ContextPanel>
        </div></TabsContent>
        <TabsContent value="followers"><UserFollowList userId={profileUser.id} relation="followers" /></TabsContent>
        <TabsContent value="following"><UserFollowList userId={profileUser.id} relation="following" /></TabsContent>
        <TabsContent value="about">
        <aside className="profile-about" aria-label="Giới thiệu người dùng">
          <div className="pa-head">
            <h2>Giới thiệu</h2>
            {isMe && <Link to="/settings/profile" className="pa-edit"><Settings size={14} aria-hidden="true" />Chỉnh sửa</Link>}
          </div>
          {visibleBio ? (
            <p className="pa-bio">{visibleBio}</p>
          ) : isMe && profileUser.privacy.showBio && (
            <Link to="/settings/profile" className="pa-bio-empty">Thêm tiểu sử để mọi người hiểu hơn về bạn</Link>
          )}

          <section className="pa-section" aria-labelledby="pa-info-heading">
            <h3 id="pa-info-heading">Thông tin</h3>
            <dl className="pa-facts">
              <div><dt><BadgeCheck size={15} aria-hidden="true" />Uy tín</dt><dd>{(reputation?.score ?? profileUser.karma ?? 0).toLocaleString('vi-VN')} điểm · {reputationRankLabels[reputation?.rank ?? 'MEMBER']}</dd></div>
              {profileFacts.map(({ label, value, icon: Icon }) => value && (
                <div key={label}>
                  <dt><Icon size={15} aria-hidden="true" />{label}</dt>
                  <dd>{label === 'Website' && websiteHref ? (
                    <a href={websiteHref} target="_blank" rel="noreferrer noopener">{value}<ExternalLink size={12} aria-hidden="true" /></a>
                  ) : value}</dd>
                </div>
              ))}
            </dl>
          </section>

          {profileUser.privacy.showCommunities && <section className="pa-section" aria-labelledby="pa-communities-heading" aria-busy={isMe && myCommunitiesLoading}>
            <h3 id="pa-communities-heading">
              {isMe ? 'Cộng đồng của tôi' : 'Cộng đồng tham gia'}
              <span>{isMe ? myCommunities.length : visibleCommunities.length}</span>
            </h3>
            {isMe ? (
              <>
                {myCommunitiesLoading && myCommunities.length === 0 && <p className="pa-note" role="status">Đang tải cộng đồng…</p>}
                {myCommunitiesFailed && (
                  <div className="profile-about-community-error" role="alert">
                    <span>Không tải được cộng đồng của bạn.</span>
                    <Button type="button" variant="secondary" size="sm" onClick={() => setCommunityRetry(retry => retry + 1)}>Thử lại</Button>
                  </div>
                )}
                {!myCommunitiesLoading && !myCommunitiesFailed && myCommunities.length === 0 && (
                  <p className="pa-note">Tham gia hoặc tạo cộng đồng để chúng xuất hiện ở đây.</p>
                )}
                {myCommunities.length > 0 && (
                  <ul className="pa-communities">
                    {myCommunities.map(community => {
                      const role = community.currentUserRole;
                      const roleLabel = role === 'OWNER' ? 'Chủ cộng đồng' : role === 'MODERATOR' ? 'Điều hành viên' : null;
                      return (
                        <li key={community.id}>
                          <Link to={`/c/${encodeURIComponent(community.name)}`} className="pa-community">
                            <Avatar src={community.avatarUrl} alt={community.displayName || community.name} size="sm" shape="rounded" />
                            <span className="pa-community-text">
                              <strong>{community.displayName || community.name}</strong>
                              <small>c/{community.name} · {community.memberCount.toLocaleString('vi-VN')} thành viên{community.visibility === 'PRIVATE' ? ' · Riêng tư' : ''}</small>
                            </span>
                          </Link>
                          {roleLabel && (
                            <Link className="pa-role" to={`/c/${encodeURIComponent(community.name)}/${role === 'OWNER' ? 'settings' : 'moderation'}`}>{roleLabel}</Link>
                          )}
                        </li>
                      );
                    })}
                  </ul>
                )}
              </>
            ) : visibleCommunities.length ? (
              <ul className="pa-communities">
                {visibleCommunities.map(community => (
                  <li key={community.name}>
                    <Link to={`/c/${encodeURIComponent(community.name)}`} className="pa-community">
                      <span className="profile-ov-avatar" aria-hidden="true">{community.name.charAt(0).toUpperCase()}</span>
                      <span className="pa-community-text">
                        <strong>c/{community.name}</strong>
                        <small>{community.memberCount.toLocaleString('vi-VN')} thành viên</small>
                      </span>
                    </Link>
                    {community.role !== 'MEMBER' && <span className="pa-role">{community.role === 'OWNER' ? 'Chủ cộng đồng' : 'Điều hành viên'}</span>}
                  </li>
                ))}
              </ul>
            ) : <p className="pa-note">Chưa hiển thị cộng đồng nào.</p>}
          </section>}
        </aside>
        </TabsContent>
        {isMe && <TabsContent value="saved"><SavedPostsPage embedded /></TabsContent>}
        {isMe && <TabsContent value="reports"><MyReportsPage embedded /></TabsContent>}
      </Tabs>
      </section>

      <footer className="site-footer flex flex-col gap-2 text-xs text-[var(--text-muted)] sm:flex-row sm:items-center sm:justify-between">
        <span>© 2026 DISCUSS Community Network</span>
        <nav aria-label="Liên kết chân trang" className="flex flex-wrap gap-x-4 gap-y-1">
          <Link to="/explore" className="transition-colors hover:text-[var(--text-primary)]">Cộng đồng</Link>
          <Link to="/settings/privacy" className="transition-colors hover:text-[var(--text-primary)]">Quyền riêng tư</Link>
          <Link to="/settings" className="transition-colors hover:text-[var(--text-primary)]">Cài đặt</Link>
        </nav>
      </footer>

      <ImageCropEditor
        kind="avatar"
        isOpen={isAvatarEditorOpen}
        isSaving={isSavingAvatar}
        onClose={closeAvatarEditor}
        onSave={async (file) => {
          setIsSavingAvatar(true);
          try {
            await uploadAvatar(file);
            const updatedUser = useAuthStore.getState().user;
            if (updatedUser) setProfileUser(updatedUser);
            addToast('Đã cập nhật ảnh đại diện.', 'success');
          } catch (error) {
            addToast(error instanceof Error ? error.message : 'Không thể cập nhật ảnh đại diện.', 'error');
            throw error;
          } finally { setIsSavingAvatar(false); }
        }}
      />
      <ImageCropEditor
        kind="banner"
        isOpen={isBannerEditorOpen}
        isSaving={isSavingBanner}
        onClose={closeBannerEditor}
        onSave={async (file) => {
          setIsSavingBanner(true);
          try {
            await uploadBanner(file);
            const updatedUser = useAuthStore.getState().user;
            if (updatedUser) setProfileUser(updatedUser);
            addToast('Đã cập nhật ảnh bìa.', 'success');
          } catch (error) {
            addToast(error instanceof Error ? error.message : 'Không thể cập nhật ảnh bìa.', 'error');
            throw error;
          } finally { setIsSavingBanner(false); }
        }}
      />
    </div>
  );
};

export default UserProfilePage;




