import { Link } from 'react-router-dom';
import { ArrowUpRight } from 'lucide-react';
import ThemeToggle from '../ui/ThemeToggle';
import { SidebarTrigger } from '../ui/sidebar';
import { AdminBreadcrumb } from './AdminContent.jsx';

export default function AdminHeader() {
  return (
    <header className="admin-topbar">
      <div className="admin-top-path">
        <SidebarTrigger aria-label="Bật hoặc tắt thanh điều hướng" />
        <AdminBreadcrumb />
      </div>
      <div className="admin-top-actions">
        <Link to="/" className="admin-button" aria-label="Về cộng đồng"><span>Về cộng đồng</span><ArrowUpRight size={14} aria-hidden="true" /></Link>
        <ThemeToggle />
      </div>
    </header>
  );
}
