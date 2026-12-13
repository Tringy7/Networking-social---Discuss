import { Navigate, Link, useLocation } from 'react-router-dom';
import { useAuthStore } from '../store/useAuthStore';
import { AdminDataProvider } from '../components/admin/AdminDataContext.jsx';
import AdminHeader from '../components/admin/AdminHeader.jsx';
import AdminSidebar from '../components/admin/AdminSidebar.jsx';
import AdminContent from '../components/admin/AdminContent.jsx';
import { SidebarInset, SidebarProvider } from '../components/ui/sidebar';
import './admin.css';

export default function AdminLayout() {
  const { activeRole, isAuthenticated } = useAuthStore();
  const location = useLocation();
  if (!isAuthenticated) return <Navigate to="/login" state={{ from: location }} replace />;
  if (activeRole !== 'ADMIN') return (
    <main className="admin-workspace"><div className="admin-empty">
      <h1>Không có quyền quản trị</h1><p>Tài khoản của bạn không có quyền truy cập khu vực này.</p>
      <Link className="admin-button" to="/">Về trang người dùng</Link>
    </div></main>
  );
  return (
    <AdminDataProvider>
      <SidebarProvider className="admin-workspace" style={{ '--sidebar-width': '15rem', '--sidebar-width-icon': '3.5rem' }}>
        <a href="#main-content" className="admin-skip-link">Đến nội dung chính</a>
        <AdminSidebar />
        <SidebarInset className="admin-inset" id="main-content" tabIndex={-1}>
          <AdminHeader />
          <AdminContent />
        </SidebarInset>
      </SidebarProvider>
    </AdminDataProvider>
  );
}
