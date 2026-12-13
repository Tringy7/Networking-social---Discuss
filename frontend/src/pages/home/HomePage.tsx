import { useEffect, useRef, useState } from 'react';
import { useSearchParams, Link, useNavigationType } from 'react-router-dom';
import { usePostStore } from '../../store/usePostStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import PostCard from '../../components/post/PostCardView';
import { PostFeedSkeleton } from '../../components/common/LoadingSkeletons';
import RightSidebar from '../../components/layout/RightSidebar';
import Avatar from '../../components/ui/Avatar';
import EditorialTabs from '../../components/ui/EditorialTabs';
import { Clock, Star, ArrowUpRight, TrendingUp } from 'lucide-react';
import { motion, useReducedMotion } from 'framer-motion';
import { useToastStore } from '../../store/useToastStore';
import { POSTS_AVAILABLE } from '../../services';
import { subscribeToHomeFeedRealtime } from '../../utils/connectNotificationEvents';

const tabs = [
  { id: 'for-you', label: 'Cho bạn', icon: Star },
  { id: 'latest', label: 'Mới nhất', icon: Clock },
  { id: 'trending', label: 'Xu hướng', icon: TrendingUp },
];
export default function HomePage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const requestedTab = searchParams.get('tab') === 'popular' ? 'trending' : searchParams.get('tab');
  const currentTab = tabs.find(({ id }) => id === requestedTab)?.id ?? 'for-you';
  const {
    posts,
    feedIds,
    feedTab,
    feedHydratedTab,
    feedDisplayCount: displayCount,
    setFeedDisplayCount: setDisplayCount,
    hasMore,
    loading,
    loadMore,
    hydrate,
  } = usePostStore();
  const { user, isAuthenticated } = useAuthStore();
  const addToast = useToastStore((state) => state.addToast);
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const reduced = useReducedMotion();
  const navigationType = useNavigationType();
  const quiet = reduced || intensity !== 'full' || navigationType === 'POP';
  const [hasRealtimeUpdates, setHasRealtimeUpdates] = useState(false);
  const visibleCount = currentTab === 'trending' ? Infinity : displayCount;
  const loadMoreSentinel = useRef<HTMLDivElement>(null);
  const loadingMoreRef = useRef(false);
  const loadFailedRef = useRef(false);
  const realtimeReloadTimer = useRef<number | undefined>(undefined);

  useEffect(() => {
    if (currentTab !== 'for-you') return;
    const unsubscribe = subscribeToHomeFeedRealtime();
    const refreshAfterRealtimeEvent = () => {
      window.clearTimeout(realtimeReloadTimer.current);
      realtimeReloadTimer.current = window.setTimeout(() => {
        if (usePostStore.getState().loading) {
          refreshAfterRealtimeEvent();
          return;
        }
        void usePostStore.getState().loadMore(true, Date.now()).then(() => setDisplayCount(usePostStore.getState().feedIds.length)).catch((error: unknown) => addToast(
          error instanceof Error ? error.message : 'Không thể tải bài viết mới.', 'error'));
      }, 250);
    };
    const onContentChange = (event: Event) => {
      const detail = (event as CustomEvent<{ type?: string }>).detail;
      if (detail?.type === 'post.created') {
        refreshAfterRealtimeEvent();
        return;
      }
      setHasRealtimeUpdates(true);
    };
    window.addEventListener('discuss:realtime-content-change', onContentChange);
    return () => {
      unsubscribe();
      window.clearTimeout(realtimeReloadTimer.current);
      window.removeEventListener('discuss:realtime-content-change', onContentChange);
    };
  }, [addToast, currentTab]);

  useEffect(() => {
    const state = usePostStore.getState();
    if (state.feedHydratedTab === currentTab || (state.loading && state.feedTab === currentTab)) {
      return;
    }
    hydrate(currentTab).catch((error: unknown) => addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'));
  }, [addToast, currentTab, feedHydratedTab, hydrate]);

  const postsById = new Map(posts.map((post) => [post.id, post]));
  const sorted = feedTab === currentTab ? feedIds.flatMap((id) => postsById.get(id) ?? []) : [];
  if (currentTab === 'latest') {
    sorted.sort((a, b) => {
      return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
    });
  }

  useEffect(() => {
    const target = loadMoreSentinel.current;
    if (!target || typeof IntersectionObserver === 'undefined') return;

    const observer = new IntersectionObserver(([entry]) => {
      if (!entry.isIntersecting) {
        loadFailedRef.current = false;
        return;
      }
      if (loading || loadingMoreRef.current || loadFailedRef.current) return;

      if (visibleCount < sorted.length) {
        setDisplayCount((count) => Math.min(count + 10, sorted.length));
        return;
      }
      if (!hasMore) return;

      loadingMoreRef.current = true;
      loadMore()
        .catch((error: unknown) => {
          loadFailedRef.current = true;
          addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error');
        })
        .finally(() => { loadingMoreRef.current = false; });
    }, { rootMargin: '600px 0px' });

    observer.observe(target);
    return () => observer.disconnect();
  }, [addToast, visibleCount, hasMore, loadMore, loading, sorted.length]);

  return <div className="feed-layout home-feed">
    <div className="feed-column">
      <header className="home-welcome">
        <div className="home-welcome-copy">
          {isAuthenticated && user && <p>Chào mừng trở lại, {user.displayName || user.username}!</p>}
          <h1>Khám phá, chia sẻ và thảo luận cùng cộng đồng Discuss.</h1>
          <p>Tìm những người có cùng sở thích và chia sẻ góc nhìn của bạn.</p>
        </div>
      </header>
      {isAuthenticated && user ? <div className="composer-strip">
        <Avatar src={user.avatarUrl} alt={user.displayName} size="md" />
        <Link className="composer-prompt" to="/posts/create">Bạn đang nghĩ gì?</Link>
        <Link className="home-composer-action" to="/posts/create">Đăng bài</Link>
      </div> : <div className="guest-strip">
        <p><strong>Chào mừng đến với DISCUSS!</strong> Tìm cộng đồng của bạn và cùng trò chuyện.</p>
        <Link to="/login" className="home-composer-action inline-flex items-center gap-2">Đăng nhập <ArrowUpRight size={15} aria-hidden="true" /></Link>
      </div>}
      <EditorialTabs label="Sắp xếp bảng tin" value={currentTab}
        options={tabs.map(({ id, label, icon: Icon }) => ({ id, label, icon: <Icon aria-hidden="true" /> }))}
        onChange={(id) => {
          if (id === currentTab) return;
          setSearchParams({ tab: id });
          setDisplayCount(10);
        }} />
      {hasRealtimeUpdates && <button type="button" className="realtime-update-notice" onClick={() => {
        setHasRealtimeUpdates(false);
        hydrate(currentTab).catch((error: unknown) => addToast(error instanceof Error ? error.message : 'Không thể cập nhật bảng tin.', 'error'));
      }}>Có cập nhật mới · Làm mới bảng tin</button>}
      {!POSTS_AVAILABLE && <p role="status" className="feed-notice">Bài viết mẫu · Tương tác được lưu trong phiên hiện tại.</p>}
      {loading && sorted.length === 0 ? (
        <PostFeedSkeleton count={3} />
      ) : (
        <div key={currentTab} className={`discussion-list discussion-cards${navigationType === 'POP' ? '' : ' discuss-tab-panel'}`}>
          {sorted.slice(0, visibleCount).map((post) => <motion.div key={post.id}
            initial={quiet ? false : { opacity: 0.8 }} animate={{ opacity: 1 }}
            transition={{ duration: quiet ? 0 : 0.14 }}>
            <PostCard post={post} />
          </motion.div>)}
        </div>
      )}
      {!loading && sorted.length === 0 && <section className="editorial-empty">
        <h2>Chưa có bài viết để hiển thị</h2>
        <Link className="text-sm font-semibold text-[var(--color-orange-ink)]" to="/explore">Khám phá cộng đồng</Link>
      </section>}
      {(visibleCount < sorted.length || hasMore) && <div ref={loadMoreSentinel} className="h-2" aria-hidden="true" />}
      {loading && sorted.length > 0 && <p role="status" className="feed-notice">Đang tải thêm bài viết…</p>}
    </div>
    <RightSidebar />
  </div>;
}
