import React from 'react';
import type { ReactNode } from 'react';

interface Props {
  title: string;
  description?: string;
  icon?: ReactNode;
  actions?: ReactNode;
  variant?: 'compact' | 'default';
}

export default function PageHeader({ title, description, icon, actions, variant = 'default' }: Props) {
  return <header className={`page-header page-header--${variant}`}>
    <div className="page-header-copy">
      <div className="page-header-title-row">
        {icon && <span className="page-header-icon" aria-hidden="true">{icon}</span>}
        <h1>{title}</h1>
      </div>
      {description && <p>{description}</p>}
    </div>
    {actions && <div className="page-header-actions">{actions}</div>}
  </header>;
}
