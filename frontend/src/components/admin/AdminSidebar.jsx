import { Link, NavLink, useLocation } from 'react-router-dom';
import { Award, LayoutDashboard, Users, PanelsTopLeft, FileText, Tags, ShieldAlert, ChevronRight, ChevronsUpDown, LogOut, Settings, MessagesSquare } from 'lucide-react';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { Collapsible, CollapsibleTrigger, CollapsibleContent } from '../ui/collapsible';
import { DropdownMenu, DropdownMenuTrigger, DropdownMenuContent, DropdownMenuItem, DropdownMenuLabel } from '../ui/dropdown-menu';
import { Sidebar, SidebarHeader, SidebarContent, SidebarFooter, SidebarGroup, SidebarGroupLabel, SidebarMenu, SidebarMenuItem, SidebarMenuButton, SidebarMenuSub, SidebarRail, useSidebar } from '../ui/sidebar';
import { useAdminData } from './AdminDataContext.jsx';
import { AdminAvatar, adminNumber } from './AdminUI.jsx';

import { adminModules } from './adminModules.js';

const groups = [
  { label: 'Quản lý dữ liệu', icon: PanelsTopLeft, items: [
    { to: '/admin/users', label: 'Người dùng', icon: Users },
    { to: '/admin/communities', label: 'Cộng đồng', icon: MessagesSquare },
    { to: '/admin/posts', label: 'Bài viết', icon: FileText },
    { to: '/admin/categories', label: 'Danh mục', icon: Tags },
    ...adminModules.filter(module => module.group === 'data'),
  ] },
  { label: 'Vận hành', icon: Settings, items: [
    { to: '/admin/reports', label: 'Báo cáo', icon: ShieldAlert },
    { to: '/admin/reputation', label: 'Điểm uy tín', icon: Award },
    ...adminModules.filter(module => module.group === 'operations'),
  ] },
  { label: 'Cấu hình', icon: Settings, items: adminModules.filter(module => module.group === 'settings') },
];

export default function AdminSidebar() {
  const { pathname } = useLocation();
  const { state, isMobile, openMobile, setOpenMobile } = useSidebar();
  const user = useAuthStore(state => state.user);
  const logout = useAuthStore(state => state.logout);
  const addToast = useToastStore(state => state.addToast);
  const { reports } = useAdminData();
  const collapsed = !isMobile && state === 'collapsed';
  const name = user?.displayName?.trim() || user?.username || 'Quản trị viên';
  const pending = !reports.loading && !reports.error ? reports.data?.pending : 0;
  const closeMobile = () => { if (openMobile) setOpenMobile(false); };
  const renderItem = ({ to, label, icon: Icon }) => (
    <SidebarMenuItem key={to}>
      <SidebarMenuButton
        render={<NavLink to={to} end={to === '/admin'} onClick={closeMobile} aria-label={label} title={collapsed ? label : undefined} />}
        isActive={pathname === to || (to !== '/admin' && pathname.startsWith(to + '/'))}
      >
        <Icon aria-hidden="true" /><span>{label}</span>
        {to === '/admin/reports' && pending > 0 && !collapsed && <span className="admin-nav-count">{adminNumber(pending)}</span>}
      </SidebarMenuButton>
    </SidebarMenuItem>
  );

  return (
    <Sidebar collapsible="icon">
      <SidebarHeader>
        <Link to="/admin" aria-label="Discuss, tổng quan quản trị" className="admin-sidebar-brand" onClick={closeMobile}>
          <span className="admin-brand-icon"><MessagesSquare size={18} aria-hidden="true" /></span>
          {!collapsed && <span><strong>Discuss</strong><small>Quản trị hệ thống</small></span>}
        </Link>
      </SidebarHeader>
      <SidebarContent role="navigation" aria-label="Điều hướng quản trị">
        <SidebarGroup>
          <SidebarGroupLabel>Hệ thống</SidebarGroupLabel>
          <SidebarMenu>
            {renderItem({ to: '/admin', label: 'Tổng quan', icon: LayoutDashboard })}
            {groups.map(({ label, icon: Icon, items }) => collapsed ? items.map(renderItem) : (
              <SidebarMenuItem key={label}>
                <Collapsible defaultOpen>
                  <CollapsibleTrigger className="admin-nav-disclosure"><Icon size={16} aria-hidden="true" /><span>{label}</span><ChevronRight size={14} aria-hidden="true" /></CollapsibleTrigger>
                  <CollapsibleContent><SidebarMenuSub>{items.map(renderItem)}</SidebarMenuSub></CollapsibleContent>
                </Collapsible>
              </SidebarMenuItem>
            ))}
          </SidebarMenu>
        </SidebarGroup>
      </SidebarContent>
      <SidebarFooter>
        <DropdownMenu>
          <DropdownMenuTrigger className="admin-account-trigger" aria-label="Menu tài khoản quản trị">
            <AdminAvatar name={name} src={user?.avatarUrl} square />
            {!collapsed && <><span><strong>{name}</strong><small>@{user?.username}</small></span><ChevronsUpDown size={15} aria-hidden="true" /></>}
          </DropdownMenuTrigger>
          <DropdownMenuContent className="admin-account-menu" side={isMobile ? 'top' : 'right'} sideOffset={8} align="end">
            <DropdownMenuLabel>{name}</DropdownMenuLabel>
            <DropdownMenuItem render={<Link to="/settings/profile" />}><Settings size={16} />Hồ sơ và cài đặt</DropdownMenuItem>
            <DropdownMenuItem onClick={() => logout().catch(() => addToast('Phiên đăng nhập đã kết thúc trên thiết bị này.', 'info'))}><LogOut size={16} />Đăng xuất</DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </SidebarFooter>
      <SidebarRail aria-label="Bật hoặc tắt thanh điều hướng" title="Bật hoặc tắt thanh điều hướng" />
    </Sidebar>
  );
}
