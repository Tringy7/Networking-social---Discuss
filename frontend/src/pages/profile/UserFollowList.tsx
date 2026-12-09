import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { followService } from '../../services';
import type { FollowUser } from '../../types';
import Avatar from '../../components/ui/Avatar';
import Button from '../../components/ui/Button';

export default function UserFollowList({ userId, relation }: {
  userId: string;
  relation: 'followers' | 'following';
}) {
  const [users, setUsers] = useState<FollowUser[]>([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    setUsers([]);
    setPage(0);
    setLoading(true);
    setError('');
    const request = relation === 'followers'
      ? followService.listFollowers(userId, 0)
      : followService.listFollowing(userId, 0);
    request.then((result) => {
      if (!active) return;
      setUsers(result.content);
      setHasMore(!result.last);
    }).catch((cause: unknown) => {
      if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải danh sách.');
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [relation, userId]);

  async function loadMore() {
    setLoading(true);
    setError('');
    try {
      const nextPage = page + 1;
      const result = relation === 'followers'
        ? await followService.listFollowers(userId, nextPage)
        : await followService.listFollowing(userId, nextPage);
      setUsers(current => [...current, ...result.content]);
      setPage(nextPage);
      setHasMore(!result.last);
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Không thể tải danh sách.');
    } finally {
      setLoading(false);
    }
  }

  if (loading && users.length === 0) return <p role="status" className="profile-empty">Đang tải danh sách…</p>;
  if (error && users.length === 0) return <p role="alert" className="profile-empty">{error}</p>;
  if (users.length === 0) return <p role="status" className="profile-empty">
    {relation === 'followers' ? 'Chưa có người theo dõi.' : 'Chưa theo dõi người dùng nào.'}
  </p>;

  return <section aria-label={relation === 'followers' ? 'Người theo dõi' : 'Đang theo dõi'} className="space-y-3">
    <ul className="divide-y divide-[var(--border-color)] rounded-[var(--radius-card)] border border-[var(--border-color)]">
      {users.map(user => <li key={user.id}>
        <Link to={`/u/${encodeURIComponent(user.username)}`} className="flex items-center gap-3 p-3 hover:bg-[var(--bg-hover)]">
          <Avatar src={user.avatarUrl ?? ''} alt={user.displayName} size="md" />
          <span className="min-w-0">
            <span className="block truncate text-sm font-semibold text-[var(--text-primary)]">{user.displayName}</span>
            <span className="block truncate text-xs text-[var(--text-secondary)]">@{user.username}</span>
          </span>
        </Link>
      </li>)}
    </ul>
    {error && <p role="alert" className="text-sm text-[var(--color-danger-ink)]">{error}</p>}
    {hasMore && <Button variant="secondary" size="sm" isLoading={loading} onClick={() => void loadMore()}>Xem thêm</Button>}
  </section>;
}
