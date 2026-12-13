import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Bookmark, CalendarDays, Search } from 'lucide-react';
import { usePostStore } from '../../store/usePostStore';
import { useToastStore } from '../../store/useToastStore';
import type { Post } from '../../types';
import ContextPanel from '../../components/layout/ContextPanel';
import PostCard from '../../components/post/PostCardView';
import InfiniteScrollSentinel from '../../components/common/InfiniteScrollSentinel';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import PageHeader from '../../components/ui/PageHeader';
import '../profile/profileLibrary.css';

const formatDate = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'long' });

function groupBySavedDate(posts: Post[]) {
  const groups = new Map<string, Post[]>();
  for (const post of posts) {
    const savedAt = post.savedAt ? new Date(post.savedAt) : null;
    const day = savedAt && Number.isFinite(savedAt.getTime()) ? formatDate.format(savedAt) : 'Chưa rõ ngày lưu';
    const group = groups.get(day);
    if (group) group.push(post);
    else groups.set(day, [post]);
  }
  return Array.from(groups);
}

export function SavedPostsPage({ embedded = false }: { embedded?: boolean }) {
  const [params, setParams] = useSearchParams();
  const query = (params.get('q') ?? '').trim().slice(0, 200);
  const [draft, setDraft] = useState(query);
  const savedPosts = usePostStore(state => state.savedPosts);
  const savedMeta = usePostStore(state => state.savedMeta);
  const hydrateSaved = usePostStore(state => state.hydrateSaved);
  const addToast = useToastStore(state => state.addToast);
  const hasCachedSaved = savedMeta?.query === query;
  const [loadedQuery, setLoadedQuery] = useState<string | null>(() => hasCachedSaved ? query : null);
  const [loading, setLoading] = useState(() => !hasCachedSaved);
  const [error, setError] = useState('');
  const [retry, setRetry] = useState(0);
  const [page, setPage] = useState(() => hasCachedSaved ? savedMeta.page : 0);
  const [hasMore, setHasMore] = useState(() => hasCachedSaved ? savedMeta.hasMore : false);
  const request = useRef(0);
  const groups = useMemo(() => groupBySavedDate(savedPosts), [savedPosts]);

  useEffect(() => setDraft(query), [query]);
  useEffect(() => {
    const cached = usePostStore.getState().savedMeta;
    if (retry === 0 && cached?.query === query) {
      setLoadedQuery(query);
      setPage(cached.page);
      setHasMore(cached.hasMore);
      setLoading(false);
      return;
    }
    let active = true;
    setLoading(true); setError(''); setLoadedQuery(null);
    hydrateSaved(0, query).then(more => {
      if (active) { setHasMore(more); setPage(0); setLoadedQuery(query); }
    }).catch((cause: unknown) => {
      if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải bài viết đã lưu.');
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; request.current++; };
  }, [hydrateSaved, query, retry]);

  function changeSearch(value: string) {
    setDraft(value);
    const next = new URLSearchParams(params);
    if (value.trim()) next.set('q', value.trim());
    else next.delete('q');
    setParams(next);
  }

  const loadMore = async () => {
    if (loading || loadedQuery !== query) return;
    const token = ++request.current;
    setLoading(true);
    try {
      const more = await hydrateSaved(page + 1, query);
      if (token === request.current) { setHasMore(more); setPage(page + 1); }
    } catch (cause) {
      if (token === request.current) addToast(cause instanceof Error ? cause.message : 'Không thể tải thêm bài viết.', 'error');
    } finally {
      if (token === request.current) setLoading(false);
    }
  };

  return (
    <section className={`profile-library${embedded ? ' is-embedded' : ''}`} aria-label="Bài viết đã lưu" aria-busy={loading}>
      {!embedded && <PageHeader icon={<Bookmark size={18} />} title="Bài viết đã lưu" />}
      <div className="workspace-columns"><div className="workspace-primary">
      <form className="library-toolbar saved-search" role="search" onSubmit={(event: FormEvent) => {
        event.preventDefault(); changeSearch(draft);
      }}>
        <Input value={draft} aria-label="Tìm trong bài đã lưu" placeholder="Tìm theo tiêu đề hoặc nội dung…"
          maxLength={200} showClear onClear={() => changeSearch('')} onChange={event => setDraft(event.target.value)}
          leftIcon={<Search size={16} aria-hidden="true" />} />
        <Button variant="secondary" type="submit" size="md">Tìm kiếm</Button>
      </form>
      {error && <div role="alert" className="library-empty"><p>{error}</p><Button size="sm" onClick={() => setRetry(value => value + 1)}>Thử lại</Button></div>}
      {loading && <p role="status" className="library-status">Đang tải bài viết đã lưu…</p>}
      {loadedQuery === query && groups.map(([date, posts]) => (
        <section key={date} className="saved-date-group" aria-label={date}>
          <h2><CalendarDays size={15} aria-hidden="true" />{date}</h2>
          <div className="discussion-list discussion-cards">{posts.map(post => <PostCard key={post.id} post={post} />)}</div>
        </section>
      ))}
      {!loading && !error && loadedQuery === query && !groups.length && <div className="library-empty">
        <Bookmark size={20} aria-hidden="true" />
        <h2>{query ? 'Không tìm thấy bài đã lưu phù hợp' : 'Chưa có bài viết đã lưu'}</h2>
        {query ? <Button size="sm" variant="outline" onClick={() => changeSearch('')}>Xóa tìm kiếm</Button>
          : <Link className="library-link" to="/explore">Khám phá cộng đồng</Link>}
      </div>}
      <InfiniteScrollSentinel
        hasMore={loadedQuery === query && hasMore && !error}
        loading={loading && savedPosts.length > 0}
        onLoadMore={loadMore}
        label="Đang tải thêm bài đã lưu…"
      />
      </div>
      <ContextPanel title="Thư viện đã lưu" items={[
        { label: query ? 'Kết quả đã tải' : 'Bài đã tải', value: loadedQuery === query ? savedPosts.length : undefined },
        { label: 'Ngày lưu đã tải', value: loadedQuery === query ? groups.filter(([day]) => day !== 'Chưa rõ ngày lưu').length : undefined },
      ]}><Link to="/explore">Khám phá cộng đồng</Link></ContextPanel>
      </div>
    </section>
  );
}

export default SavedPostsPage;
