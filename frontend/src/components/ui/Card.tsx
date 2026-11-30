import type { ComponentProps } from 'react';

// Slot structure adapted from https://ui.shadcn.com/docs/components/card.
export function Card({ className = '', ...props }: ComponentProps<'div'>) {
  return <div data-slot="card" className={`min-w-0 rounded-[var(--radius-card)] border border-[var(--border-color)] bg-[var(--bg-surface)] text-[var(--text-primary)] ${className}`} {...props} />;
}

export function CardHeader(props: ComponentProps<'header'>) {
  return <header data-slot="card-header" {...props} />;
}

export function CardContent(props: ComponentProps<'div'>) {
  return <div data-slot="card-content" {...props} />;
}
