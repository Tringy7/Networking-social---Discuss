import React, { useEffect, useState } from 'react';
import { useParams, Link, useSearchParams } from 'react-router-dom';
import { useChatStore } from '../../store/useChatStore';
import { useAuthStore } from '../../store/useAuthStore';
import { usePostStore } from '../../store/usePostStore';
import { useToastStore } from '../../store/useToastStore';
import { followService, userService } from '../../services';
import { User } from '../../types';
import ContextPanel from '../../components/layout/ContextPanel';
import PostCard from '../../components/post/PostCardView';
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
  Award,
  BadgeCheck,
  Mail,
  UserRound,
  Bookmark,
  Flag,
  Users,
  UserPlus,
} from 'lucide-react';

const genderLabels: Record<string, string> = {
  MALE: 'Nam',
  FEMALE: 'Nữ',
  OTHER: 'Khác',
};

const reputationRankLabels = {
  MEMBER: 'Thành viên',
  CONTRIBUTOR: 'Người đóng góp',
  TRUSTED: 'Uy tín',
  HIGHLY_TRUSTED: 'Uy tín cao',
};

export const UserProfilePage: React.FC = () => {
  const [params, setParams] = useSearchParams();
  const { username } = useParams<{ username: string }>();
  const { user: currentUser, authStatus, uploadAvatar, uploadBanner } = useAuthStore();
  const { posts, loadUserPosts } = usePostStore();
  const { addToast } = useToastStore();

  const [isAvatarEditorOpen, setIsAvatarEditorOpen] = useState(false);
  const [isSavingAvatar, setIsSavingAvatar] = useState(false);
  const [isBannerEditorOpen, setIsBannerEditorOpen] = useState(false);
  const [isSavingBanner, setIsSavingBanner] = useState(false);
  const [profileUser, setProfileUser] = useState<User | null>(null);
  const [profileLoading, setProfileLoading] = useState(true);
  const [followSummary, setFollowSummary] = useState<{ following: boolean; followersCount: number; followingCount: number } | null>(null);
  const [followSaving, setFollowSaving] = useState(false);

  const [postTotal, setPostTotal] = useState<number>();
  const [postPage, setPostPage] = useState(0);
  const [hasMorePosts, setHasMorePosts] = useState(false);
  const [postsLoading, setPostsLoading] = useState(false);
  useEffect(() => {
    if (!username) return;
    let active = true;
    setPostPage(0); setPostsLoading(true); setPostTotal(undefined);
    loadUserPosts(username).then(result => { if (active) { setHasMorePosts(!result.last); setPostTotal(result.totalElements); } })
      .catch((error: unknown) => { if (active) addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'); })
      .finally(() => { if (active) setPostsLoading(false); });
    return () => { active = false; };
  }, [username, currentUser?.username, loadUserPosts, addToast]);

  const isMe = Boolean(currentUser && currentUser.username === username);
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
    let active = true;
    setProfileLoading(true);
    // The URL contains a username for shareable profile links, but the signed-in
    // user's profile must come from the authenticated endpoint. This also keeps
    // the page fresh after profile edits in another tab/session.
    const request = isMe
      ? userService.getMe().then((response): User => ({
          id: String(response.id ?? currentUser?.id ?? response.username),
          username: response.username,
          displayName: response.profile?.displayName || response.username,
          email: response.email,
          avatarUrl: response.profile?.avatar || '',
          bannerUrl: response.profile?.banner || '',
          bio: response.profile?.bio || '',
          location: response.profile?.location || undefined,
          dateOfBirth: response.profile?.dateOfBirth || undefined,
          gender: response.profile?.gender || undefined,
          privacy: {
            showDateOfBirth: response.privacySettings?.showDateOfBirth ?? false,
            showLocation: response.privacySettings?.showLocation ?? false,
          },
          role: response.role,
          status: response.status,
          createdAt: response.createdAt || '',
          karma: response.reputation?.score ?? 0,
          reputation: response.reputation,
        }))
      : userService.getPublicProfile(username);
    request.then((profile) => {
      if (active) setProfileUser(profile);
    }).catch((error: unknown) => {
      if (active) {
        setProfileUser(null);
        addToast(error instanceof Error ? error.message : 'Không thể tải hồ sơ người dùng.', 'error');
      }
    }).finally(() => {
      if (active) setProfileLoading(false);
    });
    return () => {
      active = false;
    };
  }, [addToast, authStatus, currentUser, isMe, username]);

  useEffect(() => {
    if (!profileUser) return;
    let active = true;
    setFollowSummary(null);
    followService.getSummary(profileUser.id).then(summary => {
      if (active) setFollowSummary(summary);
    }).catch((error: unknown) => {
      if (active) addToast(error instanceof Error ? error.message : 'Không thể tải thông tin theo dõi.', 'error');
    });
    return () => { active = false; };
  }, [addToast, profileUser]);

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
    { label: 'Giới tính', value: genderLabel, icon: UserRound },
    { label: 'Địa điểm', value: (isMe || profileUser.privacy.showLocation) && profileUser.location, icon: MapPin },
    { label: 'Ngày sinh', value: (isMe || profileUser.privacy.showDateOfBirth) && birthDate, icon: Cake },
    { label: 'Email · Chỉ mình bạn', value: isMe && profileUser.email, icon: Mail },
  ];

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
        setParams(next);
      }}>
        <TabsList className="profile-tab-list" aria-label="Nội dung hồ sơ">
          <TabsTrigger value="posts"><FileText size={16} /> Bài viết</TabsTrigger>
          <TabsTrigger value="about"><UserRound size={16} /> Giới thiệu</TabsTrigger>
          <TabsTrigger value="followers"><Users size={16} /> Người theo dõi{followSummary ? ` · ${followSummary.followersCount}` : ''}</TabsTrigger>
          <TabsTrigger value="following"><UserPlus size={16} /> Đang theo dõi{followSummary ? ` · ${followSummary.followingCount}` : ''}</TabsTrigger>
          {isMe && <TabsTrigger value="saved"><Bookmark size={16} /> Đã lưu</TabsTrigger>}
          {isMe && <TabsTrigger value="reports"><Flag size={16} /> Báo cáo của tôi</TabsTrigger>}
        </TabsList>
        <TabsContent value="posts"><div className="workspace-columns">
        <section className="profile-activity min-w-0" aria-label="Bài viết">
          <div className="discussion-list discussion-cards">
            {userPosts.length > 0 ? (
              userPosts.map((p) => <PostCard key={p.id} post={p} />)
            ) : postsLoading ? (
              <p className="profile-empty" role="status">Đang tải bài viết…</p>
            ) : (
              <div className="profile-empty" role="status">
                <FileText size={24} aria-hidden="true" />
                <h2>Chưa có bài viết</h2>
                <p>Bài viết chia sẻ trong cộng đồng sẽ xuất hiện ở đây.</p>
                {isMe && <Link to="/explore" className="profile-empty-action">Khám phá cộng đồng</Link>}
              </div>
            )}
          </div>

          {hasMorePosts && <Button disabled={postsLoading} variant="secondary" onClick={async () => {
            setPostsLoading(true);
            try { const result = await loadUserPosts(profileUser.username, postPage + 1); setHasMorePosts(!result.last); setPostTotal(result.totalElements); setPostPage(postPage + 1); }
            catch (error) { addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'); }
            finally { setPostsLoading(false); }
          }}>Xem thêm bài viết</Button>}
        </section>
        <ContextPanel title="Tổng quan hồ sơ" subtitle={`@${profileUser.username}`} items={[
          { label: 'Bài viết', value: postTotal },
          { label: 'Điểm uy tín', value: reputation?.score },
          { label: 'Tham gia từ', value: joinedLabel },
        ]}>
          {profileUser.bio.trim() && <p className="workspace-context-bio">{profileUser.bio}</p>}
          {isMe && <Link to="/settings/profile">Chỉnh sửa hồ sơ</Link>}
        </ContextPanel>
        </div></TabsContent>
        <TabsContent value="followers"><UserFollowList userId={profileUser.id} relation="followers" /></TabsContent>
        <TabsContent value="following"><UserFollowList userId={profileUser.id} relation="following" /></TabsContent>
        <TabsContent value="about">
        <aside className="profile-about" aria-label="Giới thiệu người dùng">
          <section className="profile-about-content">
            <h2 className="font-semibold text-[var(--text-primary)]">Giới thiệu</h2>
            {profileUser.bio.trim() ? (
              <p className="entity-about-description whitespace-pre-wrap break-words">{profileUser.bio}</p>
            ) : isMe && (
              <Link to="/settings/profile" className="text-sm text-[var(--text-secondary)] underline underline-offset-4 hover:text-[var(--text-primary)]">
                Thêm tiểu sử
              </Link>
            )}
            {reputation && (
              <div className="profile-reputation">
                <Award className="h-5 w-5 shrink-0 text-[var(--color-orange-ink)]" aria-hidden="true" />
                <div>
                  <strong>{reputation.score.toLocaleString('vi-VN')} điểm uy tín</strong>
                  <span>{reputationRankLabels[reputation.rank]}</span>
                </div>
              </div>
            )}
            <dl className="profile-facts">
              {profileFacts.map(({ label, value, icon: Icon }) => value && (
                <div key={label} className="flex items-start gap-2.5">
                  <Icon className="h-4 w-4 shrink-0 text-[var(--text-muted)]" aria-hidden="true" />
                  <div className="min-w-0">
                    <dt>{label}</dt>
                    <dd>{value}</dd>
                  </div>
                </div>
              ))}
            </dl>
          </section>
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
