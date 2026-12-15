import { adminNumber } from './AdminUI.jsx';

export function AdminColumnChart({ title, items, emptyMessage = 'Chưa có số liệu' }) {
  const available = items.filter(({ value }) => Number.isFinite(value));
  const max = Math.max(1, ...available.map(({ value }) => value));
  return (
    <section className="admin-surface admin-chart" aria-label={title}>
      <h2>{title}</h2>
      {available.length ? (
        <ul className="admin-column-plot">
          {available.map(({ label, value }) => (
            <li key={label}>
              <div className="admin-column-track">
                <strong>{adminNumber(value)}</strong>
                <div aria-hidden="true" style={{ height: `${value / max * 75}%` }} />
              </div>
              <span>{label}</span>
            </li>
          ))}
        </ul>
      ) : <p>{emptyMessage}</p>}
    </section>
  );
}

const distributionColors = ['#6037BF', '#E8A12C', '#087E8B'];

export function AdminDistributionChart({ title, items, emptyMessage = 'Chưa có số liệu' }) {
  const available = items.filter(({ value }) => Number.isFinite(value));
  const total = available.reduce((sum, { value }) => sum + value, 0);
  let position = 0;
  const stops = total ? available.map(({ value }, index) => {
    const start = position;
    position += value;
    return `${distributionColors[index]} ${start / total * 100}% ${position / total * 100}%`;
  }) : [];

  return (
    <section className="admin-surface admin-chart" aria-label={title}>
      <h2>{title}</h2>
      {available.length ? (
        <>
          <div className="admin-chart-donut" style={{
            background: total ? `conic-gradient(${stops.join(', ')})` : 'var(--admin-line)',
          }}>
            <div><strong>{adminNumber(total)}</strong><span>Tổng số</span></div>
          </div>
          <ul className="admin-chart-legend">
            {available.map(({ label, value }, index) => (
              <li key={label}><span><i style={{ background: distributionColors[index] }} />{label} <strong>{adminNumber(value)}</strong></span></li>
            ))}
          </ul>
        </>
      ) : <p>{emptyMessage}</p>}
    </section>
  );
}

const activityPreview = [
  12, 16, 14, 22, 19, 27, 24, 21, 18, 25,
  29, 26, 23, 20, 28, 31, 27, 24, 22, 26,
  30, 28, 25, 21, 24, 29, 32, 28, 26, 30,
];
const activityPoints = activityPreview.map((value, index) => ({
  x: (index + 0.5) * 400 / activityPreview.length,
  y: 104 - value * 2.6,
}));

export function AdminActivityPreview() {
  return (
    <section className="admin-surface admin-chart" aria-label="Xu hướng bài viết trong 1 tháng, dữ liệu minh họa">
      <h2>Xu hướng bài viết trong 1 tháng</h2>
      <p>Dữ liệu minh họa · Chờ API thống kê theo ngày</p>
      <figure className="admin-line-figure">
        <svg viewBox="0 0 400 110" preserveAspectRatio="none" aria-hidden="true" className="admin-line-plot">
          {[14, 44, 74, 104].map(y => <line key={y} x1="0" x2="400" y1={y} y2={y} />)}
          <polyline points={activityPoints.map(({ x, y }) => `${x},${y}`).join(' ')} />
          {activityPoints.map(({ x, y }) => <circle key={x} cx={x} cy={y} r="3" />)}
        </svg>
        <ol>{activityPreview.map((value, index) => (
          <li key={index} title={`Ngày ${index + 1}: ${adminNumber(value)} bài viết`}><span>{index + 1}</span><strong>{adminNumber(value)}</strong></li>
        ))}</ol>
      </figure>
    </section>
  );
}
