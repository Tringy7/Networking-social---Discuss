import { useEffect, useRef } from 'react';
import { Loader2 } from 'lucide-react';

interface InfiniteScrollSentinelProps {
  hasMore: boolean;
  loading: boolean;
  onLoadMore: () => Promise<void> | void;
  label?: string;
}

export default function InfiniteScrollSentinel({
  hasMore,
  loading,
  onLoadMore,
  label = 'Đang tải thêm bài viết…',
}: InfiniteScrollSentinelProps) {
  const sentinelRef = useRef<HTMLDivElement>(null);
  const inFlightRef = useRef(false);
  const failedRef = useRef(false);
  const latestRef = useRef({ hasMore, loading, onLoadMore });
  latestRef.current = { hasMore, loading, onLoadMore };

  useEffect(() => {
    const target = sentinelRef.current;
    if (!target || typeof IntersectionObserver === 'undefined') return;

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (!entry.isIntersecting) {
          failedRef.current = false;
          return;
        }
        const { hasMore: more, loading: busy, onLoadMore: load } = latestRef.current;
        if (!more || busy || inFlightRef.current || failedRef.current) return;
        inFlightRef.current = true;
        Promise.resolve(load())
          .catch(() => {
            failedRef.current = true;
          })
          .finally(() => {
            inFlightRef.current = false;
          });
      },
      { rootMargin: '500px 0px' },
    );

    observer.observe(target);
    return () => observer.disconnect();
  }, [hasMore, loading]);

  if (!hasMore && !loading) return null;

  return (
    <div ref={sentinelRef} className="py-5 text-center" aria-hidden={!loading || undefined}>
      {loading && (
        <p role="status" className="inline-flex items-center gap-2 rounded-full border border-[var(--border-color)] bg-[var(--bg-surface)] px-3.5 py-1.5 text-xs font-medium text-[var(--text-secondary)]">
          <Loader2 className="h-3.5 w-3.5 animate-spin text-[var(--color-orange-ink)] motion-reduce:animate-none" aria-hidden="true" />
          <span>{label}</span>
        </p>
      )}
    </div>
  );
}
