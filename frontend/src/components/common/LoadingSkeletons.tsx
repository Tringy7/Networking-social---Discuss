import React from 'react';

export function PostCardSkeleton() {
  return (
    <div className="discussion-row skeleton-card" aria-hidden="true">
      <div className="flex items-center gap-3">
        <div className="shimmer-box h-8 w-8 rounded-full shrink-0" />
        <div className="space-y-1.5 flex-1 min-w-0">
          <div className="shimmer-box h-3 w-28 rounded" />
          <div className="shimmer-box h-2.5 w-20 rounded" />
        </div>
      </div>
      <div className="mt-3 space-y-2">
        <div className="shimmer-box h-5 w-3/4 rounded" />
        <div className="shimmer-box h-48 w-full rounded-xl mt-2.5" />
      </div>
      <div className="mt-3 flex items-center gap-2">
        <div className="shimmer-box h-8 w-20 rounded-full" />
        <div className="shimmer-box h-8 w-14 rounded-full" />
        <div className="shimmer-box h-8 w-16 rounded-full" />
        <div className="shimmer-box h-8 w-20 rounded-full" />
      </div>
    </div>
  );
}

export function PostFeedSkeleton({ count = 3 }: { count?: number }) {
  return (
    <div role="status" aria-label="Đang tải bài viết…" className="discussion-list discussion-cards">
      <span className="sr-only">Đang tải bài viết…</span>
      {Array.from({ length: count }, (_, idx) => (
        <PostCardSkeleton key={idx} />
      ))}
    </div>
  );
}

export function CommunityGridSkeleton({ count = 6 }: { count?: number }) {
  return (
    <div role="status" aria-label="Đang tải danh sách cộng đồng…" className="community-directory">
      <span className="sr-only">Đang tải danh sách cộng đồng…</span>
      {Array.from({ length: count }, (_, idx) => (
        <div key={idx} className="community-directory-row skeleton-card" aria-hidden="true">
          <div className="flex items-center gap-3">
            <div className="shimmer-box h-11 w-11 rounded-xl shrink-0" />
            <div className="space-y-1.5 flex-1 min-w-0">
              <div className="shimmer-box h-4 w-32 rounded" />
              <div className="shimmer-box h-3 w-20 rounded" />
            </div>
            <div className="shimmer-box h-8 w-20 rounded-full shrink-0" />
          </div>
          <div className="mt-3 space-y-2">
            <div className="shimmer-box h-5 w-24 rounded-full" />
            <div className="shimmer-box h-3.5 w-full rounded" />
          </div>
        </div>
      ))}
    </div>
  );
}

export function PostDetailSkeleton() {
  return (
    <div role="status" aria-label="Đang tải bài viết…" className="post-discussion-surface p-5 space-y-4">
      <span className="sr-only">Đang tải bài viết…</span>
      <div className="flex items-center gap-3" aria-hidden="true">
        <div className="shimmer-box h-9 w-9 rounded-full shrink-0" />
        <div className="space-y-1.5">
          <div className="shimmer-box h-3 w-32 rounded" />
          <div className="shimmer-box h-2.5 w-24 rounded" />
        </div>
      </div>
      <div className="shimmer-box h-7 w-4/5 rounded" aria-hidden="true" />
      <div className="shimmer-box h-72 w-full rounded-xl" aria-hidden="true" />
      <div className="space-y-2" aria-hidden="true">
        <div className="shimmer-box h-3.5 w-full rounded" />
        <div className="shimmer-box h-3.5 w-5/6 rounded" />
        <div className="shimmer-box h-3.5 w-2/3 rounded" />
      </div>
      <div className="flex items-center gap-2 pt-2" aria-hidden="true">
        <div className="shimmer-box h-8 w-20 rounded-full" />
        <div className="shimmer-box h-8 w-16 rounded-full" />
        <div className="shimmer-box h-8 w-16 rounded-full" />
        <div className="shimmer-box h-8 w-20 rounded-full" />
      </div>
    </div>
  );
}
