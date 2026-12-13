import { useEffect, useRef } from 'react';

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
    <div ref={sentinelRef} className="py-4 text-center" aria-hidden={!loading || undefined}>
      {loading && (
        <p role="status" className="text-xs text-[var(--text-muted)]">
          {label}
        </p>
      )}
    </div>
  );
}
