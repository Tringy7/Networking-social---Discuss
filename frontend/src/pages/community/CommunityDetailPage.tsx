import ReportModal from '../../components/post/ReportModal';
import CommunityRulesContent from '../../components/community/CommunityRulesContent';
import React, { useState } from 'react';
import { useParams, Link, useNavigate, useSearchParams, useNavigationType } from 'react-router-dom';
import { useCommunityStore } from '../../store/useCommunityStore';
import { usePostStore } from '../../store/usePostStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { POSTS_AVAILABLE } from '../../services';
import { subscribeToCommunityRealtime } from '../../utils/connectNotificationEvents';
import EditorialTabs from '../../components/ui/EditorialTabs';
import PostCard from '../../components/post/PostCardView';
import InfiniteScrollSentinel from '../../components/common/InfiniteScrollSentinel';
import { PostFeedSkeleton } from '../../components/common/LoadingSkeletons';
import Avatar from '../../components/ui/Avatar';
import Badge from '../../components/ui/Badge';
import { ApiError } from '../../services/apiClient';
import EntityBanner from '../../components/ui/EntityBanner';
import EntityImageActions from '../../components/ui/EntityImageActions';
import CommunityMediaEditor from '../../components/community/CommunityMediaEditor';
import CommunityMembershipButton from '../../components/community/CommunityMembershipButton';
import CommunityNotificationToggle from '../../components/community/CommunityNotificationToggle';
import type { ProfileImageKind } from '../../components/profile/ImageCropEditor';
import { canEditCommunityMedia, isCommunityOwner } from '../../utils/communityMedia';
import Button from '../../components/ui/Button';
import {
  Users,
  Settings,
  Plus,
  ShieldAlert,
  Flame,
  Clock,
  BookOpen,
  Share2,
  Calendar,
  Flag,
  ClipboardCheck,
  Lock,
} from 'lucide-react';

export const CommunityDetailPage: React.FC = () => {
  const { communityName } = useParams<{ communityName: string }>();
  const [searchParams] = useSearchParams();

  const navigate = useNavigate();
  const navigationType = useNavigationType();
  const createPostPath = '/posts/create?community=' + encodeURIComponent(communityName || '');

  const { communities, hydrateCommunity } = useCommunityStore();
  const { posts, communityFeedMeta, setCommunityFeedTab, loadCommunityPosts, setPinned } = usePostStore();
  const { isAuthenticated, user } = useAuthStore();
  const { addToast } = useToastStore();

  const cachedMeta = communityName ? communityFeedMeta[communityName] : undefined;
  const hasCachedCommunity = Boolean(communityName && communities.some((c) => c.name === communityName));

  const [postPage, setPostPage] = useState(() => cachedMeta?.page ?? 0);
  const [hasMorePosts, setHasMorePosts] = useState(() => cachedMeta?.hasMore ?? false);
  const [postsLoading, setPostsLoading] = useState(false);
  const [postListRevision, setPostListRevision] = useState(0);
  const [hasRealtimeUpdates, setHasRealtimeUpdates] = useState(false);
  const [pinPending, setPinPending] = useState(false);
  const [tab, setTabState] = useState<'latest' | 'popular'>(() => cachedMeta?.tab ?? 'latest');
  const [isCommunityLoading, setIsCommunityLoading] = useState(() => !hasCachedCommunity);
  const [lockedCommunity, setLockedCommunity] = useState<string>();
  const [communityLoadFailed, setCommunityLoadFailed] = useState(false);
  const [isReportOpen, setIsReportOpen] = useState(false);
  const [mediaKind, setMediaKind] = useState<ProfileImageKind | null>(null);

  const setTab = React.useCallback((nextTab: 'latest' | 'popular') => {
    setTabState(nextTab);
    if (communityName) setCommunityFeedTab(communityName, nextTab);
  }, [communityName, setCommunityFeedTab]);

  React.useEffect(() => {
    const onContentChange = (event: Event) => {
      const detail = (event as CustomEvent<{ type?: string; communityName?: string }>).detail;
      if (detail?.type === 'post.created' && detail.communityName?.toLowerCase() !== communityName?.toLowerCase()) return;
      setHasRealtimeUpdates(true);
    };
    window.addEventListener('discuss:realtime-content-change', onContentChange);
    return () => window.removeEventListener('discuss:realtime-content-change', onContentChange);
  }, [communityName]);

  React.useEffect(() => {
    if (!communityName) return;
    let active = true;
    const alreadyCached = useCommunityStore.getState().communities.some((c) => c.name === communityName);
    if (!alreadyCached) setIsCommunityLoading(true);
    setCommunityLoadFailed(false);
    setLockedCommunity(undefined);
    hydrateCommunity(communityName)
      .catch((error: unknown) => {
        if (!active) return;
        if (error instanceof ApiError && error.code === 'COMMUNITY_LOCKED') {
          setLockedCommunity(communityName);
          return;
        }
        if (!alreadyCached) setCommunityLoadFailed(true);
        addToast(error instanceof Error ? error.message : 'Không thể tải cộng đồng.', 'error');
      })
      .finally(() => {
        if (active) setIsCommunityLoading(false);
      });
    return () => { active = false; };
  }, [addToast, communityName, hydrateCommunity, isAuthenticated, user?.id]);

  const community = communities.find((c) => c.name === communityName);
  const isOwner = Boolean(community && !isCommunityLoading && isCommunityOwner(community, user, isAuthenticated));
  const isJoined = Boolean(community && isAuthenticated && (isOwner || community.currentUserRole !== 'NONE'));
  const privateContentLocked = community?.visibility === 'PRIVATE' && (!isJoined || isCommunityLoading || communityLoadFailed);
  const canLoadPosts = Boolean(lockedCommunity !== communityName && community && !isCommunityLoading && !privateContentLocked && !communityLoadFailed);

  React.useEffect(() => {
    if (!communityName || !canLoadPosts) return;
    return subscribeToCommunityRealtime(communityName);
  }, [communityName, canLoadPosts]);

  React.useEffect(() => {
    if (!communityName || !canLoadPosts) return;
    const meta = usePostStore.getState().communityFeedMeta[communityName];
    if (meta && postListRevision === 0) {
      setPostPage(meta.page);
      setHasMorePosts(meta.hasMore);
      setTabState(meta.tab);
      setPostsLoading(false);
      return;
    }
    let active = true;
    setPostPage(0); setPostsLoading(true);
    loadCommunityPosts(communityName).then((more) => { if (active) setHasMorePosts(more); })
      .catch((error: unknown) => { if (active) addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'); })
      .finally(() => { if (active) setPostsLoading(false); });
    return () => { active = false; };
  }, [communityName, canLoadPosts, loadCommunityPosts, addToast, postListRevision]);

  // Auto-open composer if ?action=create is in URL
  React.useEffect(() => {
    if (searchParams.get('action') === 'create' && community && isJoined && lockedCommunity !== communityName) {
      navigate(createPostPath, { replace: true });
    }
  }, [searchParams, community, isJoined, createPostPath, navigate, lockedCommunity, communityName]);

  if (lockedCommunity === communityName && lockedCommunity) {
    return <section className="editorial-empty" aria-live="polite">
      <h1>Cộng đồng đã bị khóa</h1>
      <p>Quản trị viên đã khóa c/{communityName}. Nội dung của cộng đồng hiện không khả dụng.</p>
      <Link to="/explore" className="underline">Khám phá cộng đồng</Link>
    </section>;
  }

  if (!community) {
    return (
      <section className="mx-auto flex min-h-64 max-w-xl flex-col items-center justify-center gap-4 px-4 py-16 text-center" aria-live="polite">
        <div className="text-sm font-medium text-[var(--text-muted)]">DISCUSS · Cộng đồng</div>
        <h1 className="text-xl sm:text-2xl font-semibold tracking-tight text-[var(--text-primary)]">
          {communityLoadFailed ? 'Chưa thể tải cộng đồng' : isCommunityLoading ? 'Đang mở cộng đồng' : 'Không tìm thấy cộng đồng'}
        </h1>
        <p className="text-sm leading-6 text-[var(--text-secondary)]">
          {communityLoadFailed
            ? 'Đã xảy ra sự cố khi kết nối. Hãy thử tải lại hoặc quay lại khám phá cộng đồng.'
            : isCommunityLoading
              ? `Đang tải c/${communityName}.`
              : `Không tìm thấy c/${communityName}.`}
        </p>
        <div className="flex flex-wrap justify-center gap-2">
          {communityLoadFailed && (
            <Button variant="secondary" size="sm" onClick={() => {
              if (!communityName) return;
              setIsCommunityLoading(true);
              setCommunityLoadFailed(false);
              hydrateCommunity(communityName)
                .catch((error: unknown) => {
                  setCommunityLoadFailed(true);
                  addToast(error instanceof Error ? error.message : 'Không thể tải cộng đồng.', 'error');
                })
                .finally(() => setIsCommunityLoading(false));
            }}>
              Thử lại
            </Button>
          )}
          <Link to="/explore">
          <Button variant="primary" size="sm">
            Khám phá cộng đồng khác
          </Button>
          </Link>
        </div>
      </section>
    );
  }

  const isManager = isAuthenticated && (isOwner || community.currentUserRole === 'MODERATOR');
  const canPinPosts = isManager && canLoadPosts && POSTS_AVAILABLE;
  const canReviewJoinRequests = isAuthenticated && (community.visibility === 'PRIVATE' || community.requiresJoinApproval)
    && (community.currentUserRole === 'OWNER' || community.currentUserRole === 'MODERATOR');
  const canEditMedia = !isCommunityLoading && canEditCommunityMedia(community, user, isAuthenticated);
  const viewerRole = isOwner ? 'OWNER' : community.currentUserRole;
  const shareCommunity = async () => {
    try {
      await navigator.clipboard.writeText(window.location.href);
      addToast('Đã sao chép liên kết cộng đồng!', 'success');
    } catch {
      addToast('Không thể sao chép liên kết.', 'error');
    }
  };

  const communityPosts = posts.filter((p) => p.communityName === community.name);
  const sortedPosts = [...communityPosts].sort((a, b) => {
    const pinOrder = Number(Boolean(b.pinned)) - Number(Boolean(a.pinned));
    if (pinOrder !== 0) return pinOrder;
    if (tab === 'popular') return b.voteScore - a.voteScore;
    return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
  });

  const changePin = async (id: string, pinned: boolean) => {
    if (pinPending || postsLoading) return;
    setPinPending(true);
    try {
      await setPinned(id, pinned);
      setPostsLoading(true);
      setHasMorePosts(false);
      setPostListRevision(revision => revision + 1);
      addToast(pinned ? 'Đã ghim bài viết.' : 'Đã bỏ ghim bài viết.', 'success');
    } catch (error) {
      addToast(error instanceof Error ? error.message : 'Không thể cập nhật ghim bài viết.', 'error');
    } finally {
      setPinPending(false);
    }
  };

  return (
    <div className="community-page">
      <header className="community-masthead">
        <EntityBanner src={community.bannerUrl} alt={`Ảnh bìa ${community.displayName}`} variant="community">
          <EntityImageActions key={`${community.name}-banner`} src={community.bannerUrl} kind="banner"
            name={community.displayName} href={`/c/${community.name}`} handle={`c/${community.name}`} avatarUrl={community.avatarUrl}
            menuOnImage onEdit={canEditMedia ? () => setMediaKind('banner') : undefined} />
        </EntityBanner>
        <div className="community-identity">
          <div className="community-avatar-slot">
            <EntityImageActions key={`${community.name}-avatar`} src={community.avatarUrl} kind="avatar"
              name={community.displayName} href={`/c/${community.name}`} handle={`c/${community.name}`} avatarUrl={community.avatarUrl}
              onEdit={canEditMedia ? () => setMediaKind('avatar') : undefined}>
              <Avatar src={community.avatarUrl} alt={community.displayName} size="xl" className="community-avatar" />
            </EntityImageActions>
          </div>
          <div className="community-heading"><h1 className="editorial-title">{community.displayName || community.name}</h1><p className="community-handle">c/{community.name}</p></div>
          <div className="community-actions">
            {(canReviewJoinRequests || isManager) && <div className="community-actions-group community-actions-group--management" aria-label="Công cụ quản lý">
              {canReviewJoinRequests && <Link to={`/c/${encodeURIComponent(community.name)}/moderation`} className="community-action-review"
                aria-label="Duyệt yêu cầu tham gia" title="Duyệt yêu cầu tham gia">
                <ShieldAlert size={16} aria-hidden="true" /><span>Duyệt yêu cầu</span>
              </Link>}
              {isManager && <Link className="icon-button" aria-label="Xử lý báo cáo" title="Xử lý báo cáo"
                to={`/c/${encodeURIComponent(community.name)}/moderation?tab=reports`}><ClipboardCheck size={18} /></Link>}
            </div>}
            {(!privateContentLocked || (isJoined && community.status === 'ACTIVE')) && <div className="community-actions-group community-actions-group--primary" aria-label="Thao tác cộng đồng">
              {!privateContentLocked && <CommunityMembershipButton community={community} />}
              {isJoined && !privateContentLocked && community.status === 'ACTIVE' && <Button variant="outline" size="sm" onClick={() => navigate(createPostPath)} leftIcon={<Plus size={15} />}>Đăng bài</Button>}
            </div>}
            <div className="community-actions-group community-actions-group--utility" aria-label="Thao tác khác">
              {isJoined && !isCommunityLoading && <CommunityNotificationToggle key={`${user?.id}:${community.name}`} name={community.name} iconOnly />}
              <button type="button" className="icon-button" aria-label="Chia sẻ cộng đồng" title="Chia sẻ cộng đồng" onClick={shareCommunity}><Share2 size={18} /></button>
              <button type="button" className="icon-button" aria-label="Báo cáo cộng đồng" title="Báo cáo cộng đồng" onClick={() => setIsReportOpen(true)}><Flag size={18} /></button>
              {isOwner && <Link className="icon-button" aria-label="Cài đặt cộng đồng" title="Cài đặt cộng đồng" to={`/c/${community.name}/settings`}><Settings size={18} /></Link>}
            </div>
          </div>
        </div>
      </header>
      <div className="community-columns">
        <section className="min-w-0" aria-label="Bài viết cộng đồng">
          {privateContentLocked ? <div className="editorial-empty">
            <h2>Cộng đồng riêng tư</h2>
            <p>{isAuthenticated && community.joinRequestPending ? 'Yêu cầu của bạn đang chờ duyệt.' : 'Bạn cần được duyệt tham gia để xem bài viết.'}</p>
            {!isCommunityLoading && !communityLoadFailed && <div className="mt-4"><CommunityMembershipButton community={community} /></div>}
          </div> : <>
            <div className="community-feed-tabs-frame">
              <EditorialTabs label="Sắp xếp bài viết cộng đồng" options={[{ id: 'latest', label: 'Mới nhất', icon: <Clock /> }, { id: 'popular', label: 'Sôi nổi', icon: <Flame /> }]} value={tab} onChange={setTab} />
            </div>
            {hasRealtimeUpdates && <button type="button" className="realtime-update-notice" onClick={() => {
              setHasRealtimeUpdates(false);
              setPostListRevision((revision) => revision + 1);
            }}>Có cập nhật mới · Làm mới bài viết</button>}
            {!POSTS_AVAILABLE && <p className="feed-notice">Bài viết mẫu · Tương tác được lưu trong phiên hiện tại.</p>}
            {postsLoading && !sortedPosts.length ? (
              <PostFeedSkeleton count={3} />
            ) : (
              <div key={tab} className={`discussion-list discussion-cards${navigationType === 'POP' ? '' : ' discuss-tab-panel'}`}>{sortedPosts.map((post) => <PostCard key={post.id} post={post} showCommunity={false} showPinned
                onTogglePin={canPinPosts ? () => { void changePin(post.id, !post.pinned); } : undefined}
                pinDisabled={pinPending || postsLoading} />)}</div>
            )}
            <InfiniteScrollSentinel
              hasMore={hasMorePosts}
              loading={postsLoading || pinPending}
              onLoadMore={async () => {
                setPostsLoading(true);
                try {
                  setHasMorePosts(await loadCommunityPosts(community.name, postPage + 1));
                  setPostPage((prev) => prev + 1);
                } catch (error) {
                  addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error');
                  throw error;
                } finally {
                  setPostsLoading(false);
                }
              }}
            />
            {!postsLoading && !sortedPosts.length && <div className="editorial-empty"><h2>Chia sẻ bài viết đầu tiên</h2><p>Chia sẻ câu hỏi hoặc góc nhìn đầu tiên cùng cộng đồng.</p>{isJoined && community.status === 'ACTIVE' && <Button size="sm" className="mt-4" onClick={() => navigate(createPostPath)}>Viết bài đầu tiên</Button>}</div>}
          </>}
        </section>
        <aside className="community-context" aria-label="Thông tin cộng đồng">
          <section className="context-section community-about-card">
            <div className="context-title"><h2>Thông tin cộng đồng</h2></div>
            <dl className="community-about-facts">
              <div><dt><Users size={15} aria-hidden="true" /> Thành viên</dt><dd>{community.memberCount.toLocaleString('vi-VN')}</dd></div>
              {community.category && <div><dt>Danh mục</dt><dd>{community.category}</dd></div>}
              <div><dt><Calendar size={15} aria-hidden="true" /> Ngày tạo</dt><dd>{new Date(community.createdAt).toLocaleDateString('vi-VN', { month: 'long', year: 'numeric' })}</dd></div>
              <div><dt><span className={`community-visibility-dot${community.visibility === 'PRIVATE' ? ' is-private' : ''}`} aria-hidden="true" /> Quyền riêng tư</dt><dd>{community.visibility === 'PRIVATE' ? 'Riêng tư' : 'Công khai'}</dd></div>
              {isJoined && !isCommunityLoading && !communityLoadFailed && viewerRole !== 'NONE' && <div><dt>Vai trò của bạn</dt><dd><Badge role={viewerRole} /></dd></div>}
            </dl>
          </section>
          <section className="context-section">
            <div className="context-title"><h2>Giới thiệu</h2></div>
            <p className="entity-about-description">{community.description || 'Cộng đồng chưa có mô tả.'}</p>
          </section>
          <section className="context-section"><div className="context-title"><h2>Nội quy cộng đồng</h2><BookOpen size={16} /></div>
            <CommunityRulesContent markdown={community.rules} omitTitle />
          </section>
          <section className="context-section"><div className="context-title"><h2>Ban quản trị</h2>{isOwner && <Link to={`/c/${community.name}/settings?tab=members`}>Quản lý</Link>}</div>
            {community.ownerUsername && <Link to={`/u/${community.ownerUsername}`} className="context-community"><Avatar alt={community.ownerUsername} size="sm" /><div className="community-info"><span className="text-sm font-semibold">@{community.ownerUsername}</span><p>Chủ cộng đồng</p></div></Link>}
          </section>
        </aside>
      </div>
      <ReportModal isOpen={isReportOpen} onClose={() => setIsReportOpen(false)} contentType="COMMUNITY"
        contentId={community.id} contentTitle={community.displayName} communityName={community.name} />
      {mediaKind && canEditMedia && <CommunityMediaEditor key={`${community.name}-${mediaKind}`} communityName={community.name} kind={mediaKind} onClose={() => setMediaKind(null)} />}
    </div>
  );
};
export default CommunityDetailPage;
