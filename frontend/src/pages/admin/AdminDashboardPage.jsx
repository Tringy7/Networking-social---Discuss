import { Link } from 'react-router-dom';
import { ArrowUpRight, Users, MessagesSquare, FileText, MessageSquare, ShieldAlert, LockKeyhole } from 'lucide-react';
import { Card, CardHeader, CardContent } from '../../components/ui/Card';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from '../../components/ui/table';
import { AdminActivityPreview, AdminColumnChart } from '../../components/admin/AdminActivityCharts.jsx';
import AdminDashboardCharts from '../../components/admin/AdminDashboardCharts.jsx';
import { useAdminData } from '../../components/admin/AdminDataContext.jsx';
import { AdminErrorState, AdminLoadingSkeleton, AdminPageHeader, adminNumber } from '../../components/admin/AdminUI.jsx';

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
      <AdminDashboardCharts stats={stats} reports={reports} metrics={metrics} />
      <div className="admin-dashboard-grid admin-activity-grid">
        <AdminActivityPreview />
        <AdminColumnChart title="Khối lượng nội dung" items={metrics.slice(2)} />
      </div>
      <div className="admin-dashboard-grid">
        <section className="admin-surface" aria-labelledby="admin-review-title">
          <header className="admin-panel-heading">
            <div><h2 id="admin-review-title">Hàng đợi kiểm duyệt</h2>
              <p>{adminNumber(reports.data?.pending)} chờ xử lý · {adminNumber(reports.data?.resolved)} đã giải quyết</p>
            </div>
            <Link to="/admin/reports" className="admin-button">Xem báo cáo <ArrowUpRight size={14} aria-hidden="true" /></Link>
          </header>
          {reports.loading && <AdminLoadingSkeleton />}
          {reports.error && <AdminErrorState error={reports.error} retry={reports.reload} />}
          {!reports.loading && !reports.error && reports.data && (
            <Table className="admin-data-table" aria-label="Báo cáo theo loại đối tượng">
              <TableHeader><TableRow>
                <TableHead scope="col">Đối tượng</TableHead>
                <TableHead scope="col" className="admin-numeric">Chờ xử lý</TableHead>
                <TableHead scope="col" className="admin-numeric">Đã giải quyết</TableHead>
              </TableRow></TableHeader>
              <TableBody>{reports.data.byType.map(({ type, label, pending, resolved }) => (
                <TableRow key={type}>
                  <TableHead scope="row">{label}</TableHead>
                  <TableCell className="admin-numeric"><Link aria-label={`${label}, ${pending} báo cáo chờ xử lý`} to={`/admin/reports?type=${type}&status=PENDING`}>{adminNumber(pending)}</Link></TableCell>
                  <TableCell className="admin-numeric"><Link aria-label={`${label}, ${resolved} báo cáo đã giải quyết`} to={`/admin/reports?type=${type}&status=RESOLVED`}>{adminNumber(resolved)}</Link></TableCell>
                </TableRow>
              ))}</TableBody>
            </Table>
          )}
        </section>
        <section className="admin-surface" aria-labelledby="admin-restrictions-title">
          <header className="admin-panel-heading"><h2 id="admin-restrictions-title">Hạn chế đang áp dụng</h2></header>
          <div className="admin-restriction-list">
            <Link to="/admin/users?status=SUSPENDED"><LockKeyhole size={16} aria-hidden="true" /><span>Tài khoản bị khóa</span><strong>{adminNumber(data?.users.suspended)}</strong><ArrowUpRight size={14} aria-hidden="true" /></Link>
            <Link to="/admin/communities?status=BANED"><ShieldAlert size={16} aria-hidden="true" /><span>Cộng đồng bị cấm</span><strong>{adminNumber(data?.communities.suspended)}</strong><ArrowUpRight size={14} aria-hidden="true" /></Link>
          </div>
        </section>
      </div>
    </div>
  );
}
