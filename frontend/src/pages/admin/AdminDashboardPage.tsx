import { Link } from 'react-router-dom';
import { ArrowUpRight, Users, MessagesSquare, FileText, MessageSquare } from 'lucide-react';
import { Card, CardHeader, CardContent } from '../../components/ui/Card';
import { AdminActivityPreview, AdminColumnChart } from '../../components/admin/AdminActivityCharts.tsx';
import AdminDashboardCharts from '../../components/admin/AdminDashboardCharts.tsx';
import { useAdminData } from '../../components/admin/AdminDataContext.tsx';
import { AdminErrorState, AdminPageHeader, adminNumber } from '../../components/admin/AdminUI.tsx';

export default function AdminDashboardPage() {
  const { stats, reports, reload } = useAdminData();
  const data = stats.data;
  const metrics = [
    { label: 'Người dùng', value: data?.users.total, active: data?.users.active, icon: Users, to: '/admin/users' },
    { label: 'Cộng đồng', value: data?.communities.total, active: data?.communities.active, icon: MessagesSquare, to: '/admin/communities' },
    { label: 'Bài viết', value: data?.posts.total, icon: FileText, to: '/admin/posts' },
    { label: 'Bình luận', value: data?.comments.total, icon: MessageSquare },
  ];

  return (
    <div className="admin-page admin-dashboard">
      <AdminPageHeader title="Tổng quan hệ thống" description="Số liệu hiện tại và hàng đợi kiểm duyệt." loading={stats.loading || reports.loading} onRefresh={reload} />
      {stats.error ? <AdminErrorState error={stats.error} retry={stats.reload} /> : (
        <section className="admin-metric-grid" aria-label="Thống kê hệ thống" aria-busy={stats.loading}>
          {metrics.map(({ label, value, active, icon: Icon, to }) => (
            <Card className="admin-metric-tile" key={label}>
              <CardHeader><span>{label}</span><Icon size={16} aria-hidden="true" /></CardHeader>
              <CardContent>
                <strong>{adminNumber(value)}</strong>
                {active != null && <small>{adminNumber(active)} đang hoạt động</small>}
              </CardContent>
              {to && <Link className="admin-metric-link" to={to} aria-label={`Quản lý ${label.toLowerCase()}`}><ArrowUpRight size={15} aria-hidden="true" /></Link>}
            </Card>
          ))}
        </section>
      )}
      <div className="admin-activity-grid">
        <AdminActivityPreview />
      </div>
      <AdminDashboardCharts stats={stats} reports={reports} metrics={metrics}>
        <AdminColumnChart title="Khối lượng nội dung" items={metrics.slice(2)} />
      </AdminDashboardCharts>
    </div>
  );
}
