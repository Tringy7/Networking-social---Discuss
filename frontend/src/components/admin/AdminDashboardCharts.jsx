import { adminNumber } from './AdminUI.jsx';

const percent = (value, total) => total > 0 ? value / total * 100 : 0;

export default function AdminDashboardCharts({ stats, reports, metrics }) {
  const source = stats.error ? null : stats.data;
  const reportData = reports.error ? null : reports.data;
  const maxVolume = Math.max(1, ...metrics.map(({ value }) => value ?? 0));
  const active = source?.users.active ?? 0;
  const totalUsers = source?.users.total ?? 0;
  const activeShare = Math.round(percent(active, totalUsers));
  const maxReports = Math.max(1, ...(reportData?.byType.map(row => row.pending + row.resolved) ?? []));
  const unavailable = state => state.error ? 'Chưa tải được dữ liệu' : state.loading ? 'Đang tải dữ liệu…' : 'Chưa có dữ liệu';

  return (
    <div className="admin-chart-grid">
      <section className="admin-surface admin-chart" aria-labelledby="admin-volume-chart">
        <h2 id="admin-volume-chart">Quy mô hệ thống</h2>
        {source ? <ul className="admin-chart-rows">{metrics.map(({ label, value }) => (
          <li key={label}>
            <div><span>{label}</span><strong>{adminNumber(value)}</strong></div>
            <div className="admin-chart-track" aria-hidden="true">
              <span style={{ width: percent(value, maxVolume) + '%' }} />
            </div>
          </li>
        ))}</ul> : <p>{unavailable(stats)}</p>}
      </section>
      <section className="admin-surface admin-chart" aria-labelledby="admin-users-chart">
        <h2 id="admin-users-chart">Trạng thái người dùng</h2>
        {source ? (
          <>
            <div className="admin-chart-donut" style={{ '--active-share': activeShare + '%' }}>
              <div><strong>{totalUsers ? activeShare + '%' : '—'}</strong><span>Đang hoạt động</span></div>
            </div>
            <div className="admin-chart-legend">
              <span><i />Hoạt động <strong>{adminNumber(active)}</strong></span>
              <span><i className="is-neutral" />Còn lại <strong>{adminNumber(totalUsers - active)}</strong></span>
            </div>
          </>
        ) : <p>{unavailable(stats)}</p>}
      </section>
      <section className="admin-surface admin-chart" aria-labelledby="admin-reports-chart">
        <h2 id="admin-reports-chart">Báo cáo theo đối tượng</h2>
        {reportData ? (
          <>
            <ul className="admin-chart-rows">{reportData.byType.map(({ type, label, pending, resolved }) => (
              <li key={type}>
                <div><span>{label}</span><strong aria-label={`${pending} chờ xử lý, ${resolved} đã giải quyết`}>{adminNumber(pending)} / {adminNumber(resolved)}</strong></div>
                <div className="admin-chart-track" aria-hidden="true">
                  <span className="is-pending" style={{ width: percent(pending, maxReports) + '%' }} />
                  <span style={{ width: percent(resolved, maxReports) + '%' }} />
                </div>
              </li>
            ))}</ul>
            <div className="admin-chart-legend"><span><i className="is-pending" />Chờ xử lý</span><span><i />Đã giải quyết</span></div>
          </>
        ) : <p>{unavailable(reports)}</p>}
      </section>
    </div>
  );
}
