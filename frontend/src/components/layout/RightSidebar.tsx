import { postPath } from '../../utils/postPath';
import React from 'react';
import { Link } from 'react-router-dom';
import { useCommunityStore } from '../../store/useCommunityStore';
import { usePostStore } from '../../store/usePostStore';
import CommunityMembershipButton from '../community/CommunityMembershipButton';
import Avatar from '../ui/Avatar';
import { ArrowUpRight, Hash, TrendingUp, UsersRound } from 'lucide-react';

export default function RightSidebar() {
  const communities = useCommunityStore((state) => state.communities);
  const posts = usePostStore((state) => state.posts);
  const trending = [...posts].sort((a, b) => b.voteScore - a.voteScore).slice(0, 4);
  const suggested = communities.filter((c) => c.currentUserRole === 'NONE').slice(0, 4);
  return <aside className="context-rail" aria-label="Khám phá thêm">
    <section className="context-section">
      <div className="context-title"><h2>Đang được quan tâm</h2><Link to="/?tab=trending">Xem thêm <ArrowUpRight size={14} aria-hidden="true" /></Link></div>
      {trending.length ? trending.map((post) => <Link key={post.id} to={postPath(post)} className="context-story">
        <span className="context-story-icon"><Hash size={16} aria-hidden="true" /></span>
        <div className="context-story-copy"><h3>{post.title}</h3><span>{post.commentCount} bình luận · {post.voteScore} điểm</span></div>
        <TrendingUp size={17} aria-hidden="true" />
      </Link>) : <p className="text-sm text-[var(--text-secondary)]">Chưa có thảo luận nổi bật.</p>}
    </section>
    <section className="context-section">
      <div className="context-title"><h2>Gợi ý cộng đồng</h2><Link to="/explore">Xem thêm <ArrowUpRight size={14} aria-hidden="true" /></Link></div>
      {suggested.map((c) => <div key={c.id} className="context-community">
        <Link to={`/c/${c.name}`}><Avatar src={c.avatarUrl} alt={c.displayName} size="sm" shape="rounded" /></Link>
        <div className="community-info"><Link to={`/c/${c.name}`}>{c.displayName}</Link><p>{c.memberCount.toLocaleString('vi-VN')} thành viên</p></div>
        <CommunityMembershipButton community={c} />
      </div>)}
      {!suggested.length && <Link to="/explore" className="text-sm text-[var(--text-secondary)]">Khám phá những mối quan tâm mới →</Link>}
    </section>
    <div className="context-note"><UsersRound className="context-note-icon" aria-hidden="true" /><h2>Tạo cộng đồng của bạn</h2><p>Mở một không gian thảo luận cho những người có cùng sở thích.</p><Link to="/communities/create">Tạo cộng đồng <ArrowUpRight size={15} aria-hidden="true" /></Link></div>
    <nav className="context-links" aria-label="Thông tin DISCUSS"><Link to="/terms">Điều khoản</Link><Link to="/settings/privacy">Quyền riêng tư</Link><span>DISCUSS © 2026</span></nav>
  </aside>;
}
