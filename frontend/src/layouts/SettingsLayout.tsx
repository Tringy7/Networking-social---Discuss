import React from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { ArrowLeft, User, Lock, Palette, Bell, KeyRound, Trash2, SlidersHorizontal } from 'lucide-react';
import PageTransition from '../components/layout/PageTransition';
import { useAuthStore } from '../store/useAuthStore';

export const SettingsLayout: React.FC = () => {
  const username = useAuthStore((state) => state.user?.username);
  const tabs = [
    { to: '/settings', label: 'Tổng quan cài đặt', icon: <SlidersHorizontal className="w-4 h-4" /> },
    { to: '/settings/profile', label: 'Hồ sơ cá nhân', icon: <User className="w-4 h-4" /> },
    { to: '/settings/account', label: 'Tài khoản & Bảo mật', icon: <KeyRound className="w-4 h-4" /> },
    { to: '/settings/privacy', label: 'Quyền riêng tư', icon: <Lock className="w-4 h-4" /> },
    { to: '/settings/appearance', label: 'Giao diện & Trải nghiệm', icon: <Palette className="w-4 h-4 text-[var(--color-orange)]" /> },
    { to: '/settings/notifications', label: 'Thông báo', icon: <Bell className="w-4 h-4" /> },
    { to: '/settings/trash', label: 'Thùng rác', icon: <Trash2 className="w-4 h-4" /> },
  ];

  return (
    <div className="settings-page user-settings-page text-left">
      <header className="user-settings-heading">
        <span className="user-settings-heading-icon"><SlidersHorizontal size={20} aria-hidden="true" /></span>
        <div>
          <p className="user-settings-eyebrow">DISCUSS · TÀI KHOẢN</p>
          <h1 className="editorial-title text-[var(--text-primary)]">Cài đặt</h1>
          <p className="text-sm text-[var(--text-secondary)] mt-1.5">
            Quản lý thông tin hồ sơ, tùy chỉnh giao diện, quyền riêng tư và thông báo của bạn.
          </p>
        </div>
        {username && <Link to={`/u/${encodeURIComponent(username)}`} className="user-settings-back-link">
          <ArrowLeft size={16} aria-hidden="true" /> Hồ sơ của bạn
        </Link>}
      </header>

      <div className="settings-workspace">
        <nav aria-label="Các mục cài đặt" className="settings-navigation">
          {tabs.map((tab) => (
            <NavLink
              key={tab.to}
              to={tab.to}
              end={tab.to === '/settings'}
              className={({ isActive }) =>
                `settings-tab flex shrink-0 items-center gap-2.5 text-sm font-medium transition-colors ${
                  isActive
                    ? 'is-selected'
                    : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-hover)]'
                }`
              }
            >
              <span className="shrink-0">{tab.icon}</span><span>{tab.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="settings-content">
          <PageTransition><Outlet /></PageTransition>
        </div>
      </div>
    </div>
  );
};

export default SettingsLayout;
