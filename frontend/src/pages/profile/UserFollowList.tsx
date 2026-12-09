import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight, Search, UserPlus, Users } from 'lucide-react';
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
  const [total, setTotal] = useState(0);
  const [hasMore, setHasMore] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [retry, setRetry] = useState(0);

  useEffect(() => {
    let active = true;
    setUsers([]);
    setPage(0);
    setTotal(0);
    setHasMore(false);
    setQuery('');
    setLoading(true);
    setError('');
    const request = relation === 'followers'
      ? followService.listFollowers(userId, 0)
      : followService.listFollowing(userId, 0);
    request.then(result => {
      if (!active) return;
      setUsers(result.content);
      setTotal(result.totalElements);
      setHasMore(!result.last);
    }).catch((cause: unknown) => {
      if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải danh sách.');
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [relation, retry, userId]);

  const filteredUsers = useMemo(() => {
    const normalized = query.trim().toLocaleLowerCase('vi-VN');
    if (!normalized) return users;
    return users.filter(user => `${user.displayName} ${user.username}`
      .toLocaleLowerCase('vi-VN').includes(normalized));
  }, [query, users]);

  async function loadMore() {
    if (loading || !hasMore) return;
    setLoading(true);
    setError('');
    try {
      const nextPage = page + 1;
      const result = relation === 'followers'
        ? await followService.listFollowers(userId, nextPage)
        : await followService.listFollowing(userId, nextPage);
      setUsers(current => [...current, ...result.content]);
      setTotal(result.totalElements);
      setPage(nextPage);
      setHasMore(!result.last);
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Không thể tải thêm người dùng.');
    } finally {
      setLoading(false);
    }
  }

  const isFollowers = relation === 'followers';
  const title = isFollowers ? 'Người theo dõi' : 'Đang theo dõi';

  return <section aria-label={title} className="user-follow-list">
    <header className="user-follow-header">
      <div className="user-follow-heading">
        <span className="user-follow-icon"><Users size={19} aria-hidden="true" /></span>
        <div><h2>{title}</h2><p>{loading ? 'Đang cập nhật danh sách…' : `${total.toLocaleString('vi-VN')} thành viên`}</p></div>
      </div>
      <label className="user-follow-search">
        <Search size={16} aria-hidden="true" />
        <input type="search" value={query} onChange={event => setQuery(event.target.value)}
          placeholder="Tìm theo tên hoặc username" aria-label={`Tìm trong danh sách ${title.toLocaleLowerCase('vi-VN')}`} />
      </label>
    </header>

    {loading && users.length === 0 && <div className="user-follow-empty" role="status">
      <span className="user-follow-icon"><Users size={19} aria-hidden="true" /></span>
      <p>Đang tải danh sách…</p>
    </div>}

    {error && users.length === 0 && <div className="user-follow-empty" role="alert">
      <p>{error}</p><Button size="sm" variant="secondary" onClick={() => setRetry(value => value + 1)}>Thử lại</Button>
    </div>}

    {!loading && !error && users.length === 0 && <div className="user-follow-empty" role="status">
      <span className="user-follow-icon">{isFollowers ? <Users size={19} aria-hidden="true" /> : <UserPlus size={19} aria-hidden="true" />}</span>
      <h3>{isFollowers ? 'Chưa có người theo dõi' : 'Chưa theo dõi ai'}</h3>
      <p>{isFollowers ? 'Khi có người theo dõi hồ sơ này, họ sẽ xuất hiện ở đây.' : 'Những hồ sơ bạn theo dõi sẽ được tập hợp tại đây.'}</p>
    </div>}

    {users.length > 0 && filteredUsers.length === 0 && <div className="user-follow-empty" role="status">
      <span className="user-follow-icon"><Search size={19} aria-hidden="true" /></span>
      <h3>Không tìm thấy thành viên</h3>
      <p>Thử một tên khác hoặc xóa nội dung tìm kiếm.</p>
    </div>}

    {filteredUsers.length > 0 && <ul className="user-follow-grid">
      {filteredUsers.map(user => <li key={user.id}>
        <Link to={`/u/${encodeURIComponent(user.username)}`} className="user-follow-card">
          <Avatar src={user.avatarUrl ?? ''} alt={user.displayName} size="md" />
          <span className="user-follow-card-copy">
            <strong>{user.displayName || user.username}</strong>
            <small>@{user.username}</small>
          </span>
          <ArrowUpRight size={16} aria-hidden="true" />
        </Link>
      </li>)}
    </ul>}

    {error && users.length > 0 && <p role="alert" className="user-follow-inline-error">{error}</p>}
    {hasMore && <Button variant="secondary" size="sm" isLoading={loading} onClick={() => void loadMore()}>
      Xem thêm {isFollowers ? 'người theo dõi' : 'đang theo dõi'}
    </Button>}
  </section>;
}
