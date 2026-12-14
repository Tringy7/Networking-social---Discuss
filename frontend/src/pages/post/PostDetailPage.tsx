import { postPath } from '../../utils/postPath';
import { subscribeToPostRealtime } from '../../utils/connectNotificationEvents';
import PostVotes from '../../components/post/PostVotes';
import CommentSection from '../../components/comment/CommentSection';
import PostActionsMenu from '../../components/post/PostActionsMenu';
import React, { useEffect, useState } from 'react';
import { useParams, Link, useNavigate, useLocation, Navigate } from 'react-router-dom';
import { usePostStore } from '../../store/usePostStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { POSTS_AVAILABLE, POST_INTERACTIONS_AVAILABLE, postService, type TrashedPost } from '../../services';
import PostBody from '../../components/post/PostBody';
import { PostDetailSkeleton } from '../../components/common/LoadingSkeletons';
import ContextPanel from '../../components/layout/ContextPanel';
import RightSidebar from '../../components/layout/RightSidebar';
import Avatar from '../../components/ui/Avatar';
import Badge from '../../components/ui/Badge';
import Button from '../../components/ui/Button';
import ReportModal from '../../components/post/ReportModal';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import {
  MessageSquare,
  Bookmark,
  Share2,
  ArrowLeft,
  Trash2,
  RotateCcw,
  Pin,
} from 'lucide-react';

export const PostDetailPage: React.FC = () => {
  const { postId } = useParams<{ postId: string }>();
  const navigate = useNavigate();
  const location = useLocation();

  const { posts, loadPost, toggleSave, deletePost, openEditModal } =
    usePostStore();
  const { user, isAuthenticated } = useAuthStore();
  const { addToast } = useToastStore();

  const trashedPost = (location.state as { trashedPost?: TrashedPost } | null)?.trashedPost;
  const isDeletedView = Boolean(trashedPost && trashedPost.post.id === postId);

  const [savePending, setSavePending] = useState(false);
  const [restorePending, setRestorePending] = useState(false);
  const [isReportOpen, setIsReportOpen] = useState(false);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [isPostLoading, setIsPostLoading] = useState(!isDeletedView);

  useEffect(() => {
    if (!location.hash.startsWith('#comment-')) {
      window.scrollTo({ top: 0, behavior: 'instant' });
    }
  }, [postId, location.hash]);

  useEffect(() => {
    if (!postId || isDeletedView) return;
    return subscribeToPostRealtime(postId);
  }, [isDeletedView, postId]);

  useEffect(() => {
    if (!postId || isDeletedView) {
      setIsPostLoading(false);
      return;
    }
    let active = true;
    setIsPostLoading(true);
    loadPost(postId)
      .catch((error: unknown) => {
        if (active) {
          addToast(error instanceof Error ? error.message : 'Không thể tải bài viết.', 'error');
        }
      })
      .finally(() => {
        if (active) setIsPostLoading(false);
      });
    return () => {
      active = false;
    };
  }, [addToast, isDeletedView, loadPost, postId]);

  const post = isDeletedView ? trashedPost!.post : posts.find((p) => p.id === postId);

  if (!post) {
    if (isPostLoading) {
      return (
        <div className="feed-layout comment-detail-layout">
          <div className="post-reading-page space-y-4 text-left">
            <PostDetailSkeleton />
          </div>
        </div>
      );
    }
    return (
      <div className="py-12 text-center space-y-4">
        <h2 className="text-2xl font-semibold text-[var(--text-primary)]">
          Không tìm thấy bài viết
        </h2>
        <p className="text-sm text-[var(--text-secondary)]">
          Bài viết có thể đã bị xóa hoặc không còn khả dụng.
        </p>
        <Link to="/">
          <Button variant="primary" size="sm">
            Về trang chủ
          </Button>
        </Link>
      </div>
    );
  }

  const canonicalPath = postPath(post);
  if (location.pathname !== canonicalPath) {
    return <Navigate replace to={`${canonicalPath}${location.search}${location.hash}`} state={location.state} />;
  }

  const handleRestorePost = async () => {
    if (restorePending || !trashedPost?.canRestore) return;
    setRestorePending(true);
    try {
      await postService.restore(post.id);
      addToast('Đã khôi phục bài viết về cộng đồng.', 'success');
      navigate(canonicalPath, { replace: true, state: null });
    } catch (error) {
      addToast(error instanceof Error ? error.message : 'Không thể khôi phục bài viết.', 'error');
    } finally {
      setRestorePending(false);
    }
  };

  const handleSaveClick = async () => {
    if (savePending) return;
    if (!isAuthenticated) {
      addToast('Vui lòng đăng nhập để lưu bài viết', 'warning');
      navigate('/login');
      return;
    }
    setSavePending(true);
    try {
      await toggleSave(post.id);
      addToast(post.isSaved ? 'Đã bỏ lưu bài viết' : 'Đã lưu bài viết', 'info');
    } catch (error) {
      addToast(error instanceof Error ? error.message : 'Không thể lưu bài viết.', 'error');
    } finally { setSavePending(false); }
  };

  const handleShare = async () => {
    try {
      await navigator.clipboard.writeText(`${window.location.origin}${postPath(post)}`);
      addToast('Đã sao chép liên kết bài viết!', 'success');
    } catch { addToast('Không thể sao chép liên kết. Vui lòng thử lại.', 'error'); }
  };

  const handleDeletePost = async () => {
    try {
      await deletePost(post.id);
      addToast('Đã xóa bài viết thành công!', 'info');
      navigate('/');
    } catch (error) {
      addToast(error instanceof Error ? error.message : 'Không thể xóa bài viết.', 'error');
    }
  };

  return (
    <div className="feed-layout comment-detail-layout"><div className="post-reading-page space-y-4 text-left">
      {!POSTS_AVAILABLE && (
        <div role="status" className="feed-notice text-xs text-[var(--text-primary)]">
          Đang xem bài viết mẫu; thao tác chỉ được lưu trong phiên hiện tại.
        </div>
      )}
      {/* Back button */}
      <button
        onClick={() => navigate(-1)}
        className="inline-flex items-center gap-2 text-sm font-medium text-[var(--text-secondary)] hover:text-[var(--text-primary)] transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)] rounded"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>Quay lại</span>
      </button>

      <div className={`post-discussion-surface${post.pinned && !isDeletedView ? ' post-discussion-surface--pinned' : ''}`}>
      {isDeletedView && trashedPost && (
        <div
          role="status"
          className="mb-4 flex flex-wrap items-center justify-between gap-3 rounded-xl border border-[var(--color-danger)]/35 bg-[var(--color-danger)]/10 px-4 py-3 text-sm"
        >
          <div className="flex items-start gap-2.5 min-w-0">
            <Trash2 className="mt-0.5 h-4 w-4 shrink-0 text-[var(--color-danger)]" aria-hidden="true" />
            <div className="min-w-0 space-y-0.5">
              <div className="flex flex-wrap items-center gap-2">
                <span className="inline-flex items-center rounded-full bg-[var(--color-danger)] px-2.5 py-0.5 text-xs font-semibold text-white">
                  Đã xóa
                </span>
                {trashedPost.deletedAt && (
                  <span className="text-xs text-[var(--text-secondary)]">
                    Xóa lúc {new Date(trashedPost.deletedAt).toLocaleString('vi-VN')}
                  </span>
                )}
              </div>
              <p className="text-xs text-[var(--text-secondary)]">
                {trashedPost.canRestore
                  ? 'Bài viết này đang nằm trong thùng rác và không hiển thị trên bảng tin.'
                  : 'Bài viết bị kiểm duyệt xóa nên không thể tự khôi phục.'}
              </p>
            </div>
          </div>
          {trashedPost.canRestore && (
            <Button
              type="button"
              size="sm"
              variant="secondary"
              isLoading={restorePending}
              onClick={() => void handleRestorePost()}
              leftIcon={<RotateCcw size={14} />}
            >
              Khôi phục
            </Button>
          )}
        </div>
      )}
      <article className="post-reading-body space-y-5">
        {/* Community & Author Header */}
        <div className="flex items-center justify-between gap-4 pb-1">
          <div className="thread-author flex min-w-0 items-center gap-3">
            <Link to={`/c/${post.communityName}`} aria-label={`Cộng đồng c/${post.communityName}`}><Avatar src={post.communityAvatar} alt={post.communityDisplayName || post.communityName} size="sm" /></Link>
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-1.5 text-xs"><Link to={`/c/${post.communityName}`} className="font-semibold text-[var(--text-primary)] hover:text-[var(--color-orange-ink)]">c/{post.communityName}</Link><span className="text-[var(--text-muted)]" aria-hidden="true">·</span><time className="text-[var(--text-muted)]" dateTime={post.createdAt} title={new Date(post.createdAt).toLocaleString('vi-VN')}>{(() => {
                const d = new Date(post.createdAt);
                if (Number.isNaN(d.getTime())) return '';
                const sec = Math.max(0, Math.floor((Date.now() - d.getTime()) / 1000));
                const min = Math.floor(sec / 60);
                const hr = Math.floor(min / 60);
                const day = Math.floor(hr / 24);
                return sec < 60 ? 'Vừa xong' : min < 60 ? `${min} phút trước` : hr < 24 ? `${hr} giờ trước` : day < 7 ? `${day} ngày trước` : d.toLocaleDateString('vi-VN', { day: 'numeric', month: 'short' });
              })()}</time>{post.pinned && !isDeletedView && <span className="post-pinned"><Pin size={12} fill="currentColor" aria-hidden="true" />Đã ghim</span>}{isDeletedView && <span className="inline-flex items-center rounded-full border border-[var(--color-danger)]/35 bg-[var(--color-danger)]/12 px-2 py-0.5 text-[11px] font-semibold text-[var(--color-danger)]">Đã xóa</span>}</div>
              <div className="flex flex-wrap items-center gap-1.5 text-xs text-[var(--text-muted)]">
                <Link to={`/u/${post.author.username}`}>u/{post.author.username}</Link>
                {post.author.role === 'OWNER' && <Badge role="OWNER" size="sm" />}
                {post.author.role === 'MODERATOR' && <Badge role="MODERATOR" size="sm" />}
              </div>
            </div>
          </div>

          {!isDeletedView && <PostActionsMenu post={post} onEdit={() => openEditModal(post)}
            onDelete={() => setIsDeleteDialogOpen(true)} onReport={() => setIsReportOpen(true)}
            onShare={handleShare} />}
        </div>

        {/* Title */}
        <h1 className="editorial-title text-2xl sm:text-[32px] text-[var(--text-primary)] leading-snug">
          {post.title}
        </h1>

        <div className="post-detail-body"><PostBody post={post} /></div>

        {/* Actions Bar (Reddit-style pill row) */}
        {!isDeletedView && <div className="discussion-actions">
          <PostVotes post={post} />
          <a href="#comments" className="discussion-action" aria-label={`${post.commentCount} bình luận`}>
            <MessageSquare />
            <span>{post.commentCount.toLocaleString('vi-VN')}</span>
          </a>
          <button
            type="button"
            onClick={handleSaveClick}
            disabled={savePending || !POST_INTERACTIONS_AVAILABLE}
            aria-pressed={post.isSaved}
            className="discussion-action"
            title={post.isSaved ? 'Bỏ lưu bài viết' : 'Lưu bài viết'}
            aria-label={post.isSaved ? 'Bỏ lưu bài viết' : 'Lưu bài viết'}
          >
            <Bookmark fill={post.isSaved ? 'currentColor' : 'none'} />
            <span>{post.isSaved ? 'Đã lưu' : 'Lưu'}</span>
          </button>
          <button
            type="button"
            onClick={handleShare}
            className="discussion-action"
            title="Sao chép liên kết"
            aria-label="Sao chép liên kết bài viết"
          >
            <Share2 />
            <span>Chia sẻ</span>
          </button>
        </div>}
      </article>

      {!isDeletedView && <CommentSection key={post.id} post={post} anchor={location.hash} />}
      </div>

      <ReportModal isOpen={isReportOpen} onClose={() => setIsReportOpen(false)}
        contentType="POST" contentId={post.id} contentTitle={post.title}
        communityName={post.communityName} targetUsername={post.author.username} />

      {/* Confirm Delete Dialog */}
      <ConfirmDialog
        isOpen={isDeleteDialogOpen}
        onClose={() => setIsDeleteDialogOpen(false)}
        onConfirm={handleDeletePost}
        title="Xóa bài viết"
        message="Bạn có chắc chắn muốn xóa bài viết này không? Bạn có thể xem lại và khôi phục trong Cài đặt → Thùng rác."
        confirmLabel="Xóa bài viết"
        variant="danger"
      />
    </div>
    <div className="workspace-primary post-detail-context">
      <ContextPanel title="Bài viết" subtitle={`c/${post.communityName}`} items={[
        { label: 'Điểm bình chọn', value: post.voteScore },
        { label: 'Bình luận', value: post.commentCount },
      ]}><Link to={`/c/${post.communityName}`}>Xem cộng đồng</Link></ContextPanel>
      <RightSidebar />
    </div>
    </div>
  );
};

export default PostDetailPage;
