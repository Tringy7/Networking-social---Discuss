import { postPath } from '../../utils/postPath';
import PostVotes from '../../components/post/PostVotes';
import CommentSection from '../../components/comment/CommentSection';
import PostActionsMenu from '../../components/post/PostActionsMenu';
import React, { useEffect, useState } from 'react';
import { useParams, Link, useNavigate, useLocation, Navigate } from 'react-router-dom';
import { usePostStore } from '../../store/usePostStore';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { POSTS_AVAILABLE, POST_INTERACTIONS_AVAILABLE } from '../../services';
import PostBody from '../../components/post/PostBody';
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
} from 'lucide-react';

export const PostDetailPage: React.FC = () => {
  const { postId } = useParams<{ postId: string }>();
  const navigate = useNavigate();
  const location = useLocation();

  const { posts, loadPost, toggleSave, deletePost, openEditModal } =
    usePostStore();
  const { user, isAuthenticated } = useAuthStore();
  const { addToast } = useToastStore();

  const [savePending, setSavePending] = useState(false);
  const [isReportOpen, setIsReportOpen] = useState(false);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [isPostLoading, setIsPostLoading] = useState(true);

  useEffect(() => {
    if (!postId) return;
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
  }, [addToast, loadPost, postId]);

  const post = posts.find((p) => p.id === postId);

  if (!post) {
    if (isPostLoading) {
      return <div role="status" className="py-12 text-center text-sm text-[var(--text-secondary)]">Đang tải bài viết...</div>;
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
    return <Navigate replace to={`${canonicalPath}${location.search}${location.hash}`} />;
  }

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

      <div className="post-discussion-surface">
      <article className="post-reading-body space-y-5">
        {/* Community & Author Header */}
        <div className="flex items-center justify-between gap-4 pb-1">
          <div className="thread-author flex min-w-0 items-center gap-3">
            <Link to={`/c/${post.communityName}`} aria-label={`Cộng đồng c/${post.communityName}`}><Avatar src={post.communityAvatar} alt={post.communityDisplayName || post.communityName} size="sm" /></Link>
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-1.5 text-xs"><Link to={`/c/${post.communityName}`} className="font-semibold text-[var(--text-primary)] hover:text-[var(--color-orange-ink)]">c/{post.communityName}</Link><span className="text-[var(--text-muted)]" aria-hidden="true">·</span><time className="text-[var(--text-muted)]" dateTime={post.createdAt}>{new Date(post.createdAt).toLocaleDateString('vi-VN', {day:'numeric',month:'short'})}</time></div>
              <div className="flex flex-wrap items-center gap-1.5 text-xs text-[var(--text-muted)]">
                <Link to={`/u/${post.author.username}`}>u/{post.author.username}</Link>
                {post.author.role === 'OWNER' && <Badge role="OWNER" size="sm" />}
                {post.author.role === 'MODERATOR' && <Badge role="MODERATOR" size="sm" />}
              </div>
            </div>
          </div>

          <PostActionsMenu post={post} onEdit={() => openEditModal(post)}
            onDelete={() => setIsDeleteDialogOpen(true)} onReport={() => setIsReportOpen(true)}
            onShare={handleShare} />
        </div>

        {/* Title */}
        <h1 className="editorial-title text-2xl sm:text-[32px] text-[var(--text-primary)] leading-snug">
          {post.title}
        </h1>

        <div className="post-content-divider"><PostBody post={post} /></div>


        {/* Actions Bar */}
        <div className="flex items-center justify-between pt-3 text-sm">
          <div className="flex items-center gap-3">
            <PostVotes post={post} />

            <div className="flex items-center gap-1.5 px-4 py-2 rounded-full bg-[var(--bg-elevated)] border border-[var(--bg-elevated)] text-[var(--text-secondary)]">
              <MessageSquare className="w-4 h-4" />
              <span className="tabular-nums">{post.commentCount} Bình luận</span>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={handleSaveClick} disabled={savePending || !POST_INTERACTIONS_AVAILABLE} aria-pressed={post.isSaved}
              className={`p-2.5 rounded-full border border-[var(--bg-elevated)] transition-colors ${
                post.isSaved
                  ? 'text-[var(--color-orange)] bg-[var(--color-orange-soft)] border-[var(--color-orange-border)]'
                  : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)]'
              }`}
              title="Lưu bài viết"
            >
              <Bookmark className={`w-4 h-4 ${post.isSaved ? 'fill-[var(--color-orange)]' : ''}`} />
            </button>

            <button
              onClick={handleShare}
              className="p-2.5 rounded-full border border-[var(--bg-elevated)] text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--bg-elevated)] transition-colors"
              title="Sao chép liên kết"
            >
              <Share2 className="w-4 h-4" />
            </button>
          </div>
        </div>
      </article>

      <CommentSection key={post.id} post={post} anchor={location.hash} />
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
