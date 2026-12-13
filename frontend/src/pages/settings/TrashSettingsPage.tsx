import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Trash2, RotateCcw, Clock, ArrowUpRight } from 'lucide-react';
import { postService, type TrashedPost } from '../../services';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { postPath } from '../../utils/postPath';
import Button from '../../components/ui/Button';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import './trashSettings.css';

export default function TrashSettingsPage() {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const userId = user?.id;
  const toast = useToastStore((state) => state.addToast);
  const [items, setItems] = useState<TrashedPost[]>([]);
  const [page, setPage] = useState(0);
  const [last, setLast] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [retry, setRetry] = useState(0);
  const [restoring, setRestoring] = useState<string | null>(null);
  const [restoreTarget, setRestoreTarget] = useState<TrashedPost | null>(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');
    setItems([]);
    if (!userId) { setLoading(false); return; }
    postService.trash(page).then((result) => {
      if (active) { setItems(result.content); setLast(result.last); }
    }).catch((cause: unknown) => {
      if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải thùng rác.');
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [page, retry, userId]);

  const restore = async (item: TrashedPost) => {
    if (restoring) return;
    setRestoring(item.post.id);
    try {
      await postService.restore(item.post.id);
      if (useAuthStore.getState().user?.id !== userId) return;
      setRestoreTarget(null);
      if (items.length === 1 && page > 0) setPage((value) => value - 1);
      else setRetry((value) => value + 1);
      toast('Đã khôi phục bài viết về cộng đồng.', 'success');
    } catch (cause) {
      toast(cause instanceof Error ? cause.message : 'Không thể khôi phục bài viết.', 'error');
    } finally { setRestoring(null); }
  };

  const openTrashedPost = (item: TrashedPost) => {
    navigate(postPath(item.post), { state: { trashedPost: item } });
  };

  return <section className="space-y-6">
    <header className="trash-page-header">
      <div className="space-y-1">
        <h2 className="text-xl font-semibold text-[var(--text-primary)]">Thùng rác</h2>
        <p className="text-sm text-[var(--text-secondary)]">Xem lại các bài viết đã xóa. Bài trong thùng rác không xuất hiện trên bảng tin.</p>
      </div>
      <Link className="trash-profile-link" to={`/u/${user?.username || ''}`}>
        <span>Trang cá nhân</span>
        <ArrowUpRight size={14} aria-hidden="true" />
      </Link>
    </header>

    {loading ? (
      <p role="status" className="text-sm text-[var(--text-secondary)]">Đang tải thùng rác…</p>
    ) : error ? (
      <div role="alert" className="space-y-3">
        <p className="text-sm text-[var(--color-danger)]">{error}</p>
        <Button onClick={() => setRetry((value) => value + 1)}>Thử lại</Button>
      </div>
    ) : (
      <>
        {!items.length && (
          <div className="trash-empty">
            <Trash2 size={28} aria-hidden="true" />
            <p>Không có bài viết nào trong thùng rác.</p>
          </div>
        )}
        <div className="trash-post-list">
          {items.map((item) => (
            <article
              key={item.post.id}
              className="trash-post"
              aria-labelledby={`trash-title-${item.post.id}`}
              onClick={() => openTrashedPost(item)}
            >
              <div className="trash-post-body">
                <div className="trash-post-meta">
                  <span className="trash-post-community">c/{item.post.communityName}</span>
                  <span className="trash-post-status">Đã xóa</span>
                  {item.deletedAt && (
                    <span className="trash-post-date">
                      <Clock size={12} aria-hidden="true" />
                      <time dateTime={item.deletedAt}>{new Date(item.deletedAt).toLocaleString('vi-VN')}</time>
                    </span>
                  )}
                </div>
                <h3 id={`trash-title-${item.post.id}`} className="trash-post-title">
                  <Link
                    to={postPath(item.post)}
                    state={{ trashedPost: item }}
                    onClick={(e) => e.stopPropagation()}
                  >
                    {item.post.title}
                  </Link>
                </h3>
                {!item.canRestore && (
                  <p className="trash-post-mod-note">Bài viết bị kiểm duyệt xóa không thể tự khôi phục.</p>
                )}
              </div>
              <div className="trash-post-right" onClick={(e) => e.stopPropagation()}>
                <Button
                  size="sm"
                  variant="secondary"
                  disabled={!item.canRestore || !!restoring}
                  title={!item.canRestore ? 'Bài viết bị kiểm duyệt xóa không thể tự khôi phục.' : 'Đưa bài viết trở lại cộng đồng'}
                  isLoading={restoring === item.post.id}
                  onClick={() => setRestoreTarget(item)}
                  leftIcon={<RotateCcw size={15} />}
                >
                  Khôi phục
                </Button>
              </div>
            </article>
          ))}
        </div>
        {(page > 0 || !last) && (
          <nav aria-label="Phân trang thùng rác" className="flex items-center gap-3">
            <Button variant="secondary" disabled={page === 0 || !!restoring} onClick={() => setPage((value) => value - 1)}>Trang trước</Button>
            <span className="text-sm text-[var(--text-secondary)]">Trang {page + 1}</span>
            <Button variant="secondary" disabled={last || !!restoring} onClick={() => setPage((value) => value + 1)}>Trang sau</Button>
          </nav>
        )}
      </>
    )}

    <ConfirmDialog
      isOpen={!!restoreTarget}
      onClose={() => { if (!restoring) setRestoreTarget(null); }}
      onConfirm={() => { if (restoreTarget) void restore(restoreTarget); }}
      title="Khôi phục bài viết"
      message={`Khôi phục “${restoreTarget?.post.title || ''}” về cộng đồng? Bài viết sẽ xuất hiện trở lại với những người có quyền xem.`}
      confirmLabel="Khôi phục bài viết"
      variant="primary"
      isLoading={!!restoring}
    />
  </section>;
}
