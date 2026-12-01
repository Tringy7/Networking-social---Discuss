import { useEffect, useRef, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { usePostStore } from '../../store/usePostStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import PostCard from '../../components/post/PostCardView';
import RightSidebar from '../../components/layout/RightSidebar';
import Avatar from '../../components/ui/Avatar';
import EditorialTabs from '../../components/ui/EditorialTabs';
import { Flame, Clock, Star, ArrowUpRight, TrendingUp } from 'lucide-react';
import { motion, useReducedMotion } from 'framer-motion';
import { useToastStore } from '../../store/useToastStore';
import { POSTS_AVAILABLE } from '../../services';

const tabs = [
  { id: 'for-you', label: 'Cho bạn', icon: Star },
  { id: 'latest', label: 'Mới nhất', icon: Clock },
  { id: 'popular', label: 'Phổ biến', icon: Flame },
  { id: 'trending', label: 'Xu hướng', icon: TrendingUp },
];
export default function HomePage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const requestedTab = searchParams.get('tab');
  const currentTab = tabs.find(({ id }) => id === requestedTab)?.id ?? 'for-you';
  const { posts, feedIds, feedTab, hasMore, loading, loadMore, hydrate } = usePostStore();
  const { user, isAuthenticated } = useAuthStore();
  const addToast = useToastStore((state) => state.addToast);
  const intensity = useSettingsStore((state) => state.settings.animationIntensity);
  const reduced = useReducedMotion();
  const quiet = reduced || intensity !== 'full';
  const [displayCount, setDisplayCount] = useState(6);
  const visibleCount = currentTab === 'trending' ? Infinity : displayCount;
  const loadMoreSentinel = useRef<HTMLDivElement>(null);
  const loadingMoreRef = useRef(false);
  const loadFailedRef = useRef(false);

  useEffect(() => {
    if (!isAuthenticated) return;
    hydrate(currentTab).catch((error: unknown) => addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error'));
  }, [addToast, currentTab, hydrate, isAuthenticated]);

  const postsById = new Map(posts.map((post) => [post.id, post]));
  const sorted = feedTab === currentTab ? feedIds.flatMap((id) => postsById.get(id) ?? []) : [];
  if (currentTab !== 'trending') {
    sorted.sort((a, b) => {
      if (currentTab === 'popular') return b.voteScore - a.voteScore;
      if (currentTab === 'for-you' && a.pinned !== b.pinned) return a.pinned ? -1 : 1;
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
        setDisplayCount((count) => Math.min(count + 20, sorted.length));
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
        onChange={(id) => { setSearchParams({ tab: id }); setDisplayCount(6); }} />
      {!POSTS_AVAILABLE && <p role="status" className="feed-notice">Bài viết mẫu · Tương tác được lưu trong phiên hiện tại.</p>}
      <div className="discussion-list discussion-cards">
        {sorted.slice(0, visibleCount).map((post) => <motion.div key={post.id}
          initial={quiet ? false : { opacity: 0.8 }} animate={{ opacity: 1 }}
          transition={{ duration: quiet ? 0 : 0.12 }}>
          <PostCard post={post} />
        </motion.div>)}
      </div>
      {!loading && sorted.length === 0 && <section className="editorial-empty">
        <h2>Chưa có bài viết để hiển thị</h2>
        <Link className="text-sm font-semibold text-[var(--color-orange-ink)]" to="/explore">Khám phá cộng đồng</Link>
      </section>}
      {(visibleCount < sorted.length || hasMore) && <div ref={loadMoreSentinel} className="h-2" aria-hidden="true" />}
      {loading && <p role="status" className="feed-notice">Đang tải thêm bài viết…</p>}
    </div>
    <RightSidebar />
  </div>;
}
