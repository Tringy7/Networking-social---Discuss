import { ADMIN_AVAILABLE } from '../../services';
import React from 'react';
import { NavLink, Link, useLocation, matchPath } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { useChatStore } from '../../store/useChatStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import Avatar from '../ui/Avatar';
import { Home, Compass, TrendingUp, Bookmark, Bell, MessageSquare, Users, Settings, ShieldAlert, ShieldCheck, Plus, LogIn, UserRound, PanelLeftClose, PanelLeftOpen, ArrowUpRight } from 'lucide-react';

export default function Sidebar() {
  const { user, isAuthenticated, activeRole } = useAuthStore();
  const { settings, toggleSidebar } = useSettingsStore();
  const communities = useCommunityStore((state) => state.communities);
  const location = useLocation();
  const reduced = useReducedMotion();
  const collapsed = settings.sidebarCollapsed;
  const quiet = reduced || settings.animationIntensity !== 'full';
  const joined = communities.filter((c) => ['OWNER', 'MODERATOR', 'MEMBER'].includes(c.currentUserRole));
  const managed = joined.find((c) => ['OWNER', 'MODERATOR'].includes(c.currentUserRole));
  const moderationActive = managed
    ? matchPath({ path: '/c/:name/moderation', end: true }, location.pathname)?.params.name === managed.name
      && (new URLSearchParams(location.search).has('type') || new URLSearchParams(location.search).get('tab') === 'reports')
    : false;
  const trending = location.pathname === '/' && ['trending', 'popular'].includes(new URLSearchParams(location.search).get('tab') ?? '');
  const link = (to: string, label: string, Icon: React.ElementType, active?: boolean) => {
    const props = { to, title: collapsed ? label : undefined, 'aria-label': label };
    const content = <>
      <Icon className="side-icon" aria-hidden="true" />
      {!collapsed && <span>{label}</span>}
    </>;
    return active === undefined
      ? <NavLink {...props} className={({ isActive }) => `side-link ${isActive ? 'is-active' : ''}`}>{content}</NavLink>
      : <Link {...props} aria-current={active ? 'page' : undefined} className={`side-link ${active ? 'is-active' : ''}`}>{content}</Link>;
  };
  return (
    <motion.aside aria-label="Điều hướng chính" className={`editorial-sidebar ${collapsed ? 'is-collapsed' : ''}`}
      initial={false} animate={{ width: collapsed ? 72 : 256 }}
      transition={quiet ? { duration: 0 } : { type: 'spring', stiffness: 340, damping: 36 }}>
      <div className="sidebar-top">
        {!collapsed && (user && isAuthenticated ? <Link className="sidebar-profile" to={`/u/${user.username}`}>
          <Avatar src={user.avatarUrl} alt={user.displayName || user.username} size="sm" />
          <span><strong>{user.displayName || user.username}</strong><small>@{user.username}</small></span>
        </Link> : <span className="sidebar-caption">Điều hướng</span>)}
        <button type="button" onClick={toggleSidebar} className="icon-button" aria-expanded={!collapsed}
          aria-label={collapsed ? 'Mở rộng thanh điều hướng' : 'Thu gọn thanh điều hướng'} title={collapsed ? 'Mở rộng' : 'Thu gọn'}>
          {collapsed ? <PanelLeftOpen size={18} /> : <PanelLeftClose size={18} />}
        </button>
      </div>
      {!collapsed && isAuthenticated && user && <div className="sidebar-profile-details"><dl className="sidebar-profile-stats">
        <div><dt>Cộng đồng</dt><dd>{joined.length.toLocaleString('vi-VN')}</dd></div>
        <div><dt>Điểm uy tín</dt><dd>{(user.reputation?.score ?? user.karma ?? 0).toLocaleString('vi-VN')}</dd></div>
      </dl><Link className="sidebar-profile-link" to={`/u/${user.username}`}>Xem hồ sơ <ArrowUpRight size={12} aria-hidden="true" /></Link></div>}
      <div className="sidebar-scroll">
        <nav className="side-group" aria-label="Bảng tin và khám phá">
          {link('/', 'Trang chủ', Home, location.pathname === '/' && !trending)}
          {link('/?tab=trending', 'Xu hướng', TrendingUp, trending)}
          {link('/explore', 'Khám phá cộng đồng', Compass)}
        </nav>
        {isAuthenticated && user ? <>
          <nav className="side-group" aria-label="Thư viện cá nhân">
            {!collapsed && <p className="sidebar-caption">Thư viện cá nhân</p>}
            {link('/saved', 'Bài viết đã lưu', Bookmark)}
            {link(`/u/${user.username}`, 'Hồ sơ của bạn', UserRound)}
            {link('/notifications', 'Thông báo', Bell)}
            <button type="button" className={`side-link ${location.pathname === '/messages' ? 'is-active' : ''}`}
              aria-label="Tin nhắn" title={collapsed ? 'Tin nhắn' : undefined} onClick={() => useChatStore.getState().toggleWindow()}>
              <MessageSquare className="side-icon" aria-hidden="true" />{!collapsed && <span>Tin nhắn</span>}
            </button>
          </nav>
          <nav className="side-group" aria-label="Cộng đồng của bạn">
            {!collapsed && <div className="side-group-title"><span className="sidebar-caption">Cộng đồng của bạn</span><Link to="/communities/create" className="icon-button" aria-label="Tạo cộng đồng"><Plus size={16} /></Link></div>}
            {joined.slice(0, 5).map((c) => <NavLink key={c.id} to={`/c/${c.name}`} end title={c.displayName} aria-label={c.displayName} className={({ isActive }) => `side-link community-link ${isActive ? 'is-active' : ''}`}>
              <Avatar src={c.avatarUrl} alt={c.displayName} size="xs" shape="rounded" />{!collapsed && <span className="truncate">{c.displayName}</span>}
            </NavLink>)}
            {link('/communities/mine', 'Tất cả cộng đồng', Users)}
            {collapsed && link('/communities/create', 'Tạo cộng đồng', Plus)}
          </nav>
          {(managed || (ADMIN_AVAILABLE && activeRole === 'ADMIN')) && <nav className="side-group" aria-label="Quản lý">
            {!collapsed && <p className="sidebar-caption">Quản lý</p>}
            {managed && link(`/c/${managed.name}/moderation?tab=reports`, 'Báo cáo cộng đồng', ShieldAlert, moderationActive)}
            {ADMIN_AVAILABLE && activeRole === 'ADMIN' && link('/admin', 'Trung tâm quản trị', ShieldCheck)}
          </nav>}
        </> : !collapsed ? <div className="sidebar-invitation">
          <p className="sidebar-invitation-title">Có cộng đồng dành cho bạn</p><p>Gặp những người cùng sở thích và chia sẻ câu chuyện của bạn.</p>
          <Link to="/register">Tham gia DISCUSS <ArrowUpRight size={16} /></Link>
        </div> : link('/login', 'Đăng nhập', LogIn)}
      </div>
      <div className="sidebar-bottom">
        {link('/settings', 'Cài đặt', Settings)}
      </div>
    </motion.aside>
  );
}
