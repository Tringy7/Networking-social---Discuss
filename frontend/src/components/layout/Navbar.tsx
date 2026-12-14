import { useNotificationPreferences } from '../../store/useNotificationPreferences';
import { parseSearchQuery } from '../../utils/searchQuery';
import { ADMIN_AVAILABLE, communityService, userService, USER_SEARCH_AVAILABLE, type UserSearchResult } from '../../services';
import type { Community } from '../../types';
import { postPath } from '../../utils/postPath';
import ThemeToggle from '../ui/ThemeToggle';
import React, { useState, useRef, useEffect } from 'react';
import { Link, NavLink, useNavigate, useLocation } from 'react-router-dom';
import NotificationBadge from '../ui/NotificationBadge';
import NotificationPanel from './NotificationPanel';
import Logo from '../common/Logo';
import Avatar from '../ui/Avatar';
import { useChatStore } from '../../store/useChatStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import { usePostStore } from '../../store/usePostStore';
import { useToastStore } from '../../store/useToastStore';
import { notificationSyncKey, useNotificationStore } from '../../store/useNotificationStore';
import { addPostRealtimeListener, connectNotificationEvents } from '../../utils/connectNotificationEvents';
import { listenForNotificationSoundPermission } from '../../utils/notificationSound';
import {
  Search,
  TrendingUp,
  Plus,
  Bell,
  MessageSquare,
  Bookmark,
  Flag,
  User as UserIcon,
  Settings,
  LogOut,
  Shield,
  X,
  Clock,
  ChevronDown,
  Home,
  Compass,
  Users,
} from 'lucide-react';

export const Navbar: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, isAuthenticated, logout, activeRole } = useAuthStore();
  const chatAlerts = useNotificationPreferences(state => !user?.id || state.accounts[user.id]?.chat !== false);
  const unreadMessages = useChatStore(state => chatAlerts ? state.threads.reduce((total, thread) => total + (thread.hidden || thread.muted ? 0 : thread.unread), 0) : 0);
  useEffect(() => {
    if (!isAuthenticated || !user?.id) return;
    const stop = useChatStore.getState().connectChatSocket();
    return () => {
      stop();
      useChatStore.getState().clear();
    };
  }, [isAuthenticated, user?.id]);
  const { communities } = useCommunityStore();
  const { posts } = usePostStore();
  const { unreadCount: unreadNotifs, hydrate: hydrateNotifications, syncUnreadCount, clear } = useNotificationStore();
  const addToast = useToastStore((state) => state.addToast);

  const [searchQuery, setSearchQuery] = useState('');
  useEffect(() => {
    if (location.pathname === '/search') setSearchQuery(new URLSearchParams(location.search).get('q') || '');
  }, [location.pathname, location.search]);
  const [recentSearches, setRecentSearches] = useState<string[]>(() => {
    try {
      const saved: unknown = JSON.parse(localStorage.getItem('discuss_searches') || '[]');
      return Array.isArray(saved) ? saved.filter((item): item is string => typeof item === 'string').slice(0, 5) : [];
    } catch { return []; }
  });
  const rememberSearch = (query: string) => {
    const next = [query, ...recentSearches.filter((item) => item !== query)].slice(0, 5);
    setRecentSearches(next);
    try { localStorage.setItem('discuss_searches', JSON.stringify(next)); } catch { /* Search still works without storage. */ }
  };
  const removeRecentSearch = (query: string) => {
    const next = recentSearches.filter((item) => item !== query);
    setRecentSearches(next);
    try { localStorage.setItem('discuss_searches', JSON.stringify(next)); } catch { /* ignore */ }
  };
  const clearRecentSearches = () => {
    setRecentSearches([]);
    try { localStorage.removeItem('discuss_searches'); } catch { /* ignore */ }
  };
  const [isSearchOpen, setIsSearchOpen] = useState(false);
  const [isMobileSearchOpen, setIsMobileSearchOpen] = useState(false);
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false);
  const [isNotifOpen, setIsNotifOpen] = useState(false);
  const [suggestedUsers, setSuggestedUsers] = useState<UserSearchResult[]>([]);
  const [suggestedCommunities, setSuggestedCommunities] = useState<Community[]>([]);

  const searchRef = useRef<HTMLDivElement>(null);
  const searchInputRef = useRef<HTMLInputElement>(null);
  const mobileSearchButtonRef = useRef<HTMLButtonElement>(null);
  const userMenuRef = useRef<HTMLDivElement>(null);
  const userMenuButtonRef = useRef<HTMLButtonElement>(null);
  const notifRef = useRef<HTMLDivElement>(null);
  const notificationButtonRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    const unsubscribePostEvents = addPostRealtimeListener((event) => {
      usePostStore.getState().applyRealtimeEvent(event);
    });
    clear();
    if (!isAuthenticated || !user?.id) {
      const guestSocket = connectNotificationEvents(() => Promise.resolve());
      return () => {
        unsubscribePostEvents();
        guestSocket.close();
      };
    }
    hydrateNotifications().catch((error: unknown) => {
      addToast(error instanceof Error ? error.message : 'Không thể tải thông báo.', 'error');
    });
    const refreshWhenVisible = () => {
      if (document.visibilityState === 'visible') void hydrateNotifications().catch(() => {});
    };
    const syncFromOtherTab = (event: StorageEvent) => {
      if (event.key !== notificationSyncKey || !event.newValue) return;
      try {
        if (JSON.parse(event.newValue)?.userId === user.id) {
          void hydrateNotifications().catch(() => {});
        }
      } catch {
        // Ignore malformed browser storage events.
      }
    };
    const stopListeningForSoundPermission = listenForNotificationSoundPermission();
    const notificationSocket = connectNotificationEvents(() => syncUnreadCount(true));
    const timer = window.setInterval(() => {
      if (!notificationSocket.isReady() && document.visibilityState === 'visible') {
        void syncUnreadCount().catch(() => {});
      }
    }, 60_000);
    window.addEventListener('focus', refreshWhenVisible);
    window.addEventListener('online', refreshWhenVisible);
    window.addEventListener('storage', syncFromOtherTab);
    document.addEventListener('visibilitychange', refreshWhenVisible);
    return () => {
      unsubscribePostEvents();
      stopListeningForSoundPermission();
      window.clearInterval(timer);
      notificationSocket.close();
      window.removeEventListener('focus', refreshWhenVisible);
      window.removeEventListener('online', refreshWhenVisible);
      window.removeEventListener('storage', syncFromOtherTab);
      document.removeEventListener('visibilitychange', refreshWhenVisible);
    };
  }, [addToast, clear, hydrateNotifications, isAuthenticated, syncUnreadCount, user?.id]);

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (searchRef.current && !searchRef.current.contains(e.target as Node) && !mobileSearchButtonRef.current?.contains(e.target as Node)) {
        setIsSearchOpen(false);
        setIsMobileSearchOpen(false);
      }
      if (userMenuRef.current && !userMenuRef.current.contains(e.target as Node)) {
        setIsUserMenuOpen(false);
      }
      if (notifRef.current && !notifRef.current.contains(e.target as Node)) {
        setIsNotifOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  useEffect(() => {
    if (isMobileSearchOpen) searchInputRef.current?.focus();
  }, [isMobileSearchOpen]);

  useEffect(() => {
    if (!isMobileSearchOpen && !isSearchOpen && !isUserMenuOpen && !isNotifOpen) return;
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape' && !event.isComposing) {
        if (isNotifOpen && notifRef.current?.contains(document.activeElement)) {
          notificationButtonRef.current?.focus();
        }
        if (isUserMenuOpen && userMenuRef.current?.contains(document.activeElement)) {
          userMenuButtonRef.current?.focus();
        }
        if (isMobileSearchOpen && searchRef.current?.contains(document.activeElement)) {
          mobileSearchButtonRef.current?.focus();
        }
        setIsMobileSearchOpen(false);
        setIsSearchOpen(false);
        setIsUserMenuOpen(false);
        setIsNotifOpen(false);
      }
    };
    window.addEventListener('keydown', closeOnEscape);
    return () => window.removeEventListener('keydown', closeOnEscape);
  }, [isMobileSearchOpen, isSearchOpen, isUserMenuOpen, isNotifOpen]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!searchQuery.trim()) return;
    setIsSearchOpen(false);
    setIsMobileSearchOpen(false);
    rememberSearch(searchQuery.trim());
    navigate(`/search?q=${encodeURIComponent(searchQuery.trim())}`, { state: { searchAt: Date.now() } });
  };

  const handleLogout = async () => {
    setIsUserMenuOpen(false);
    try {
      await logout();
      navigate('/login');
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Đăng xuất thất bại.', 'error');
    }
  };

  const search = parseSearchQuery(searchQuery);
  const keyword = search.keyword.toLowerCase();

  useEffect(() => {
    if (!isSearchOpen || !keyword) {
      setSuggestedUsers([]);
      setSuggestedCommunities([]);
      return;
    }
    let active = true;
    const timer = window.setTimeout(() => {
      if (search.type === 'people' && USER_SEARCH_AVAILABLE && isAuthenticated) {
        userService.search(search.keyword)
          .then(items => { if (active) setSuggestedUsers(items.slice(0, 5)); })
          .catch(() => { if (active) setSuggestedUsers([]); });
      } else {
        setSuggestedUsers([]);
      }
      if (search.type === 'communities') {
        communityService.search(search.keyword)
          .then(items => { if (active) setSuggestedCommunities(items.slice(0, 5)); })
          .catch(() => { if (active) setSuggestedCommunities([]); });
      } else {
        setSuggestedCommunities([]);
      }
    }, 200);
    return () => { active = false; window.clearTimeout(timer); };
  }, [isSearchOpen, search.type, search.keyword, keyword, isAuthenticated]);

  const localCommunities = (search.type === 'communities' && keyword ? communities : [])
    .filter(
      (c) =>
        c.displayName.toLowerCase().includes(keyword) ||
        c.name.toLowerCase().includes(keyword)
    )
    .slice(0, 5);
  const filteredCommunities = suggestedCommunities.length > 0 ? suggestedCommunities : localCommunities;

  const filteredPosts = (search.type === 'posts' && keyword ? posts : [])
    .filter((p) => p.title.toLowerCase().includes(keyword))
    .slice(0, 5);

  return (
    <header className="editorial-navbar">
      <div className="navbar-inner">
        <Logo showTagline={false} size="md" className="header-brand" />

        {/* ZONE 2: SEARCH INPUT & AUTOCOMPLETE */}
        <div ref={searchRef} className={`${isMobileSearchOpen ? 'absolute inset-x-0 top-full z-50 border-b border-[var(--border-color)] bg-[var(--bg-nav)] px-3 py-3 shadow-[var(--surface-shadow)] sm:static sm:border-0 sm:bg-transparent sm:p-0 sm:shadow-none' : 'hidden sm:relative'} w-full min-w-0 sm:flex sm:flex-1 sm:max-w-4xl sm:mx-auto`}>
          <form onSubmit={handleSearchSubmit} className="nav-search relative flex w-full items-center">
            <Search className="absolute left-3.5 w-4 h-4 text-[var(--text-muted)] pointer-events-none" />
            <input
              ref={searchInputRef}
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              onFocus={() => setIsSearchOpen(true)}
              placeholder="Tìm nội dung, u/người dùng, c/cộng đồng..."
              aria-label="Tìm nội dung, u/ để tìm người dùng, c/ để tìm cộng đồng"
              className="w-full min-h-10 pl-10 pr-20 sm:pr-9 bg-[var(--bg-surface)] border border-[var(--border-color)] hover:border-[var(--border-hover)] focus:border-[var(--color-orange-ink)] rounded-[var(--radius-control)] text-sm text-[var(--text-primary)] placeholder-[var(--text-muted)] outline-none transition-[border-color,box-shadow] duration-[var(--duration-fast)] focus:ring-2 focus:ring-[var(--focus-ring)]"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => setSearchQuery('')}
                aria-label="Xóa nội dung tìm kiếm"
                className={`${isMobileSearchOpen ? 'right-11' : 'right-3'} absolute p-1 rounded-full text-[var(--text-muted)] hover:text-[var(--text-primary)] transition-colors`}
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
            {isMobileSearchOpen && (
              <button type="button" onClick={() => { setIsMobileSearchOpen(false); setIsSearchOpen(false); mobileSearchButtonRef.current?.focus(); }} aria-label="Đóng tìm kiếm" className="absolute right-2 flex h-8 w-8 items-center justify-center rounded-full text-[var(--text-secondary)] hover:bg-[var(--bg-hover)] sm:hidden">
                <X className="h-4 w-4" />
              </button>
            )}
          </form>

          {/* Autocomplete Dropdown */}
          {isSearchOpen && (
            <div data-ui="popover" className="absolute top-12 left-0 right-0 border p-3 z-50 text-left space-y-3">
              {searchQuery.trim() ? (
                <>
                  {suggestedUsers.length > 0 && (
                    <div>
                      <div className="text-xs font-semibold text-[var(--text-muted)] px-2 mb-1.5">
                        Người dùng gợi ý
                      </div>
                      <div className="space-y-1">
                        {suggestedUsers.map((person) => (
                          <Link
                            key={person.id}
                            to={`/u/${encodeURIComponent(person.username)}`}
                            onClick={() => { setIsSearchOpen(false); setIsMobileSearchOpen(false); }}
                            className="flex items-center gap-2.5 p-2 rounded-xl hover:bg-[var(--bg-elevated)] transition-colors"
                          >
                            <Avatar src={person.avatarUrl || undefined} alt={person.displayName} size="xs" />
                            <div className="truncate">
                              <span className="text-xs font-semibold text-[var(--text-primary)] block truncate">
                                {person.displayName}
                              </span>
                              <span className="text-xs text-[var(--text-muted)]">
                                u/{person.username}
                              </span>
                            </div>
                          </Link>
                        ))}
                      </div>
                    </div>
                  )}

                  {filteredCommunities.length > 0 && (
                    <div>
                      <div className="text-xs font-semibold text-[var(--text-muted)] px-2 mb-1.5">
                        Cộng đồng gợi ý
                      </div>
                      <div className="space-y-1">
                        {filteredCommunities.map((c) => (
                          <Link
                            key={c.id}
                            to={`/c/${c.name}`}
                            onClick={() => { setIsSearchOpen(false); setIsMobileSearchOpen(false); }}
                            className="flex items-center gap-2.5 p-2 rounded-xl hover:bg-[var(--bg-elevated)] transition-colors"
                          >
                            <Avatar src={c.avatarUrl} alt={c.displayName} size="xs" shape="rounded" />
                            <div className="truncate">
                              <span className="text-xs font-semibold text-[var(--text-primary)] block truncate">
                                {c.displayName}
                              </span>
                              <span className="text-xs text-[var(--text-muted)]">
                                {c.memberCount.toLocaleString('vi-VN')} thành viên
                              </span>
                            </div>
                          </Link>
                        ))}
                      </div>
                    </div>
                  )}

                  {filteredPosts.length > 0 && (
                    <div>
                      <div className="text-xs font-semibold text-[var(--text-muted)] px-2 mb-1.5">
                        Bài viết
                      </div>
                      <div className="space-y-1">
                        {filteredPosts.map((p) => (
                          <Link
                            key={p.id}
                            to={postPath(p)}
                            onClick={() => { setIsSearchOpen(false); setIsMobileSearchOpen(false); }}
                            className="block p-2 rounded-xl hover:bg-[var(--bg-elevated)] transition-colors"
                          >
                            <div className="text-xs font-medium text-[var(--text-primary)] truncate">
                              {p.title}
                            </div>
                            <div className="text-xs text-[var(--text-muted)] mt-0.5">
                              {p.communityDisplayName} · {p.voteScore} điểm
                            </div>
                          </Link>
                        ))}
                      </div>
                    </div>
                  )}

                  {suggestedUsers.length === 0 && filteredCommunities.length === 0 && filteredPosts.length === 0 && (
                    <div className="py-6 text-center text-xs text-[var(--text-secondary)]">
                      {search.keyword ? `Nhấn Enter để tìm ${search.type === 'people' ? 'người dùng' : search.type === 'communities' ? 'cộng đồng' : 'nội dung'} “${search.keyword}”` : 'Nhập từ khóa sau u/ hoặc c/ để tìm kiếm'}
                    </div>
                  )}
                </>
              ) : (
                <div className="max-h-[420px] overflow-y-auto space-y-3">
                  {recentSearches.length > 0 && (
                    <div>
                      <div className="flex items-center justify-between px-2.5 pb-1.5 text-xs font-semibold text-[var(--text-secondary)]">
                        <span>Gần đây</span>
                        <button
                          type="button"
                          onClick={clearRecentSearches}
                          className="text-xs font-medium text-[var(--text-muted)] hover:text-[var(--text-primary)] transition-colors cursor-pointer"
                        >
                          Xóa tất cả
                        </button>
                      </div>
                      <div className="space-y-0.5">
                        {recentSearches.map((recent) => (
                          <div key={recent} className="group flex items-center gap-2 rounded-xl px-2.5 py-2 hover:bg-[var(--bg-elevated)] transition-colors">
                            <button
                              type="button"
                              onClick={() => {
                                setSearchQuery(recent);
                                rememberSearch(recent);
                                navigate(`/search?q=${encodeURIComponent(recent)}`, { state: { searchAt: Date.now() } });
                                setIsSearchOpen(false);
                                setIsMobileSearchOpen(false);
                              }}
                              className="flex min-w-0 flex-1 items-center gap-3 text-left text-sm text-[var(--text-primary)] cursor-pointer"
                            >
                              <Search className="h-4 w-4 shrink-0 text-[var(--text-muted)]" aria-hidden="true" />
                              <span className="truncate">{recent}</span>
                            </button>
                            <button
                              type="button"
                              aria-label={`Xóa ${recent}`}
                              onClick={() => removeRecentSearch(recent)}
                              className="grid h-6 w-6 shrink-0 place-items-center rounded-full text-[var(--text-muted)] hover:bg-[var(--bg-hover)] hover:text-[var(--text-primary)] transition-colors cursor-pointer"
                            >
                              <X className="h-3.5 w-3.5" aria-hidden="true" />
                            </button>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  {(() => {
                    const forYouItems = [
                      ...communities.slice(0, 2).map((c) => ({ key: `c-${c.id}`, label: `c/${c.name}`, trending: false })),
                      ...[...posts].sort((a, b) => b.voteScore - a.voteScore).slice(0, 4).map((p) => ({ key: `p-${p.id}`, label: p.title, trending: true })),
                    ].slice(0, 5);
                    if (!forYouItems.length) {
                      return recentSearches.length === 0
                        ? <p className="px-2.5 py-3 text-xs text-[var(--text-muted)]">Nhập từ khóa để tìm bài viết, u/người dùng hoặc c/cộng đồng.</p>
                        : null;
                    }
                    return (
                      <div className={recentSearches.length > 0 ? 'border-t border-[var(--border-color)] pt-2.5' : ''}>
                        <div className="px-2.5 pb-1.5 text-xs font-semibold text-[var(--text-secondary)]">
                          Dành cho bạn
                        </div>
                        <div className="space-y-0.5">
                          {forYouItems.map((item) => (
                            <button
                              key={item.key}
                              type="button"
                              onClick={() => {
                                setSearchQuery(item.label);
                                rememberSearch(item.label);
                                navigate(`/search?q=${encodeURIComponent(item.label)}`, { state: { searchAt: Date.now() } });
                                setIsSearchOpen(false);
                                setIsMobileSearchOpen(false);
                              }}
                              className="flex w-full items-center gap-3 rounded-xl px-2.5 py-2 text-left text-sm text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] transition-colors cursor-pointer"
                            >
                              {item.trending
                                ? <TrendingUp className="h-4 w-4 shrink-0 text-[var(--color-orange-ink)]" aria-hidden="true" />
                                : <Search className="h-4 w-4 shrink-0 text-[var(--text-muted)]" aria-hidden="true" />}
                              <span className="truncate">{item.label}</span>
                            </button>
                          ))}
                        </div>
                      </div>
                    );
                  })()}
                </div>
              )}
            </div>
          )}
        </div>

        {/* ZONE 3: ACTIONS & USER MENU */}
        <div className="navbar-actions">
          {isAuthenticated && user && (
            <Link to="/posts/create" className="navbar-create-post">
              <Plus size={18} aria-hidden="true" />
              Tạo bài viết
            </Link>
          )}
          <ThemeToggle />
          <button
            ref={mobileSearchButtonRef}
            type="button"
            onClick={() => {
              setIsMobileSearchOpen((open) => !open);
              setIsSearchOpen(!isMobileSearchOpen);
            }}
            className="flex h-10 w-10 items-center justify-center rounded-full text-[var(--text-secondary)] transition-colors hover:bg-[var(--bg-hover)] hover:text-[var(--text-primary)] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)] sm:hidden"
            aria-label={isMobileSearchOpen ? 'Đóng tìm kiếm' : 'Mở tìm kiếm'}
            aria-expanded={isMobileSearchOpen}
          >
            {isMobileSearchOpen ? <X className="h-5 w-5" /> : <Search className="h-5 w-5" />}
          </button>
          {isAuthenticated && user ? (
            <>
              <Link
                to="/messages"
                className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] transition-colors relative cursor-pointer"
                title="Tin nhắn riêng"
                aria-label={unreadMessages ? `Tin nhắn riêng, ${unreadMessages} chưa đọc` : "Tin nhắn riêng"}>
                <MessageSquare className="w-5 h-5" />
                {unreadMessages > 0 && <span className="absolute top-1.5 right-1.5 h-2 w-2 rounded-full bg-[var(--color-danger)]" />}
              </Link>

              {/* Notifications Dropdown */}
              <div ref={notifRef} className="relative hidden sm:block">
                <button
                  ref={notificationButtonRef}
                  type="button"
                  onClick={() => {
                    setIsNotifOpen(!isNotifOpen);
                    if (!isNotifOpen && isAuthenticated) {
                      hydrateNotifications().catch((error: unknown) => {
                        addToast(error instanceof Error ? error.message : 'Không thể tải thông báo.', 'error');
                      });
                    }
                  }}
                  className="p-2 rounded-full text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] transition-colors relative cursor-pointer"
                  title="Thông báo"
                  aria-label={`Thông báo${unreadNotifs > 0 ? `, ${unreadNotifs} chưa đọc` : ''}`}
                  aria-expanded={isNotifOpen}
                  aria-controls={isNotifOpen ? "navbar-notifications" : undefined}
                >
                  <Bell className="w-5 h-5" />
                  <NotificationBadge count={unreadNotifs} />
                </button>

                {isNotifOpen && <NotificationPanel
                  onClose={() => setIsNotifOpen(false)}
                  onDismiss={() => {
                    setIsNotifOpen(false);
                    notificationButtonRef.current?.focus();
                  }}
                />}
              </div>

              {/* User Dropdown */}
              <div ref={userMenuRef} className="relative">
                <button
                  ref={userMenuButtonRef}
                  type="button"
                  onClick={() => setIsUserMenuOpen(!isUserMenuOpen)}
                  className="flex items-center gap-2 p-1 pl-1.5 pr-2 rounded-full hover:bg-[var(--bg-elevated)] border border-transparent hover:border-[var(--border-color)] transition-[background-color,border-color] duration-[var(--duration-fast)] cursor-pointer"
                  aria-label="Mở menu tài khoản"
                  aria-expanded={isUserMenuOpen}
                  aria-controls={isUserMenuOpen ? 'navbar-account-menu' : undefined}
                >
                  <Avatar src={user.avatarUrl} alt={user.displayName} size="sm" isOnline />
                  <div className="hidden xl:flex flex-col text-left">
                    <span className="text-xs font-semibold text-[var(--text-primary)] truncate max-w-[110px]">
                      {user.displayName}
                    </span>

                  </div>
                  <ChevronDown className="w-3.5 h-3.5 text-[var(--text-muted)]" />
                </button>

                {isUserMenuOpen && (
                  <div id="navbar-account-menu" data-ui="popover" className="absolute right-0 top-12 w-64 border p-2 z-50 text-left space-y-1">
                    <div className="px-3 py-2 border-b border-[var(--border-color)] mb-1">
                      <div className="text-xs font-semibold text-[var(--text-primary)]">{user.displayName}</div>
                      <div className="text-xs text-[var(--text-muted)]">@{user.username}</div>
                    </div>

                    <Link
                      to={`/u/${user.username}`}
                      onClick={() => setIsUserMenuOpen(false)}
                      className="flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] rounded-xl transition-colors"
                    >
                      <UserIcon className="w-4 h-4 text-[var(--color-orange)]" />
                      <span>Hồ sơ cá nhân</span>
                    </Link>

                    <Link to="/reports/mine" onClick={() => setIsUserMenuOpen(false)}
                      className="flex items-center gap-2.5 rounded-xl px-3 py-2 text-xs font-medium text-[var(--text-secondary)] hover:bg-[var(--bg-elevated)]">
                      <Flag className="w-4 h-4" aria-hidden="true" /> Báo cáo của tôi
                    </Link>

                    <Link
                      to="/saved"
                      onClick={() => setIsUserMenuOpen(false)}
                      className="flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] rounded-xl transition-colors"
                    >
                      <Bookmark className="w-4 h-4" />
                      <span>Bài viết đã lưu</span>
                    </Link>

                    <Link
                      to="/settings"
                      onClick={() => setIsUserMenuOpen(false)}
                      className="flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] rounded-xl transition-colors"
                    >
                      <Settings className="w-4 h-4" />
                      <span>Cài đặt hệ thống</span>
                    </Link>

                    {ADMIN_AVAILABLE && activeRole === 'ADMIN' && (
                      <Link
                        to="/admin"
                        onClick={() => setIsUserMenuOpen(false)}
                        className="flex items-center gap-2.5 px-3 py-2 text-xs font-semibold text-[var(--color-danger)] hover:bg-[var(--color-danger)]/10 rounded-xl transition-colors border-t border-[var(--border-color)]"
                      >
                        <Shield className="w-4 h-4" />
                        <span>Admin Dashboard</span>
                      </Link>
                    )}

                    <div className="pt-1 border-t border-[var(--border-color)]">
                      <button
                        onClick={() => void handleLogout()}
                        className="w-full flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-[var(--color-danger)] hover:bg-[var(--color-danger)]/10 rounded-xl transition-colors cursor-pointer"
                      >
                        <LogOut className="w-4 h-4" />
                        <span>Đăng xuất</span>
                      </button>
                    </div>
                  </div>
                )}
              </div>
            </>
          ) : (
            <div className="flex items-center gap-2">
              <Link to="/login" className="inline-flex min-h-10 items-center rounded-[var(--radius-control)] px-3 text-sm font-semibold text-[var(--text-secondary)] hover:bg-[var(--bg-hover)] hover:text-[var(--text-primary)]">
                Đăng nhập
              </Link>
              <Link to="/register" className="hidden min-h-10 items-center rounded-[var(--radius-control)] bg-[var(--action-bg)] px-3 text-sm font-semibold text-[var(--action-ink)] hover:bg-[var(--action-hover)] sm:inline-flex">
                Đăng ký
              </Link>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};

export default Navbar;
