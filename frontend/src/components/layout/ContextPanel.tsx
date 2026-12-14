import type { ReactNode } from 'react';

export default function ContextPanel({ title, subtitle, items, children }: {
  title: string;
  subtitle?: string;
  items: { label: string; value: string | number | null | undefined }[];
  children?: ReactNode;
}) {
  return (
    <aside className="workspace-context" aria-label={title}>
      <header><h2>{title}</h2>{subtitle && <p>{subtitle}</p>}</header>
      <dl>{items.map(({ label, value }) => (
        <div key={label}><dt>{label}</dt><dd>{value == null ? '—' : typeof value === 'number' ? value.toLocaleString('vi-VN') : value}</dd></div>
      ))}</dl>
      {children && <div className="workspace-context-links">{children}</div>}
    </aside>
  );
}
