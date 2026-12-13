import { ADMIN_AVAILABLE } from '../../services';
import React from 'react';
import { NavLink, Link, useLocation } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { useChatStore } from '../../store/useChatStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import Avatar from '../ui/Avatar';
import { Home, Compass, TrendingUp, Bookmark, Bell, MessageSquare, Users, Settings, ShieldCheck, Plus, LogIn, UserRound, PanelLeftClose, PanelLeftOpen, ArrowUpRight } from 'lucide-react';

export default function Sidebar() {
  const { user, isAuthenticated, activeRole } = useAuthStore();
  const { settings, toggleSidebar } = useSettingsStore();
  const communities = useCommunityStore((state) => state.communities);
  const location = useLocation();
  const reduced = useReducedMotion();
  const collapsed = settings.sidebarCollapsed;
  const quiet = reduced || settings.animationIntensity !== 'full';
  const joined = communities.filter((c) => ['OWNER', 'MODERATOR', 'MEMBER'].includes(c.currentUserRole));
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
        {!collapsed && <span className="sidebar-caption">Điều hướng</span>}
        <button type="button" onClick={toggleSidebar} className="icon-button" aria-expanded={!collapsed}
          aria-label={collapsed ? 'Mở rộng thanh điều hướng' : 'Thu gọn thanh điều hướng'} title={collapsed ? 'Mở rộng' : 'Thu gọn'}>
          {collapsed ? <PanelLeftOpen size={18} /> : <PanelLeftClose size={18} />}
        </button>
      </div>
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
          {ADMIN_AVAILABLE && activeRole === 'ADMIN' && <nav className="side-group" aria-label="Quản lý">
            {!collapsed && <p className="sidebar-caption">Quản lý</p>}
            {link('/admin', 'Trung tâm quản trị', ShieldCheck)}
          </nav>}
        </> : !collapsed ? <div className="sidebar-invitation">
          <p className="sidebar-invitation-title">Có cộng đồng dành cho bạn</p><p>Gặp những người cùng sở thích và chia sẻ câu chuyện của bạn.</p>
          <Link to="/register">Tham gia DISCUSS <ArrowUpRight size={16} /></Link>
        </div> : link('/login', 'Đăng nhập', LogIn)}
        <nav className="side-group" aria-label="Cài đặt">
          {link('/settings', 'Cài đặt', Settings)}
        </nav>
      </div>
    </motion.aside>
  );
}
