import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ChevronDown, CornerDownRight, FileText, Flag, LoaderCircle, MoreHorizontal, Pencil, Send, Smile, Trash2, X } from 'lucide-react';
import { AnimatePresence, motion, useReducedMotion } from 'framer-motion';
import { useAuthStore } from '../../store/useAuthStore';
import { useCommunityStore } from '../../store/useCommunityStore';
import { usePostStore } from '../../store/usePostStore';
import { useSettingsStore } from '../../store/useSettingsStore';
import { useToastStore } from '../../store/useToastStore';
import { useCommentImageRefresh } from '../../hooks/useCommentImageRefresh';
import { COMMENTS_AVAILABLE } from '../../services';
import type { Comment, Post } from '../../types';
import Avatar from '../ui/Avatar';
import ConfirmDialog from '../ui/ConfirmDialog';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '../ui/dropdown-menu';
import ReportModal from '../post/ReportModal';
import { CommentAttachmentList, CommentFileList, CommentFileTrigger } from './CommentAttachments';
import CommentVotes from './CommentVotes';
import { COMMENT_BATCH, commentBatch, commentPath, compareComments, comparePriorityComments, preferredComment, visibleCommentTree } from './commentThreads';
import './commentSection.css';

const EMPTY_COMMENTS: Comment[] = [];
const EMPTY_DRAFT = { text: '', files: [] as File[] };
type Draft = typeof EMPTY_DRAFT;
const EMOJI_GROUPS: [string, string][] = [
  ['Khuôn mặt', '😀 😃 😄 😁 😆 😅 😂 🤣 🙂 🙃 😉 😊 😇 🥰 😍 🤩 😘 😋 😛 😜 🤪 🤔 🤫 🫡 😐 🙄 😏 😴 😎 🤓 😮 😳 🥺 😢 😭 😤 😡'],
  ['Cử chỉ và trái tim', '👋 🤚 ✋ ✌️ 🤞 🤟 🤙 👌 🤌 👍 👎 👏 🙌 🫶 🤝 🙏 💪 ❤️ 🩷 🧡 💛 💚 💙 💜 🤍 🤎 🖤 💔 💕 💖'],
  ['Động vật và thiên nhiên', '🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐨 🐯 🦁 🐸 🐵 🐧 🐥 🦋 🐝 🌱 🌻 🌸 🌷 🌹 🍀 🌈 ☀️ 🌙 ⭐ ✨'],
];
const countComments = (comments: Comment[]): number => comments.reduce((total, comment) =>
  total + 1 + countComments(comment.replies ?? EMPTY_COMMENTS), 0);

function Composer({ draft, avatar, name, label, placeholder, pending, editing, hasExistingAttachments, onChange, onSubmit, onCancel, onError }: {
  draft: Draft; avatar?: string; name?: string; label: string; placeholder: string; pending: boolean; editing?: boolean; hasExistingAttachments?: boolean;
  onChange: (draft: Draft) => void; onSubmit: () => void; onCancel?: () => void; onError: (message: string) => void;
}) {
  const textArea = useRef<HTMLTextAreaElement>(null);
  const emojiWrap = useRef<HTMLDivElement>(null);
  const [emojiOpen, setEmojiOpen] = useState(false);

  useEffect(() => {
    const element = textArea.current;
    if (!element) return;
    element.style.height = 'auto';
    element.style.height = Math.min(144, element.scrollHeight + 2) + 'px';
  }, [draft.text]);

  useEffect(() => {
    if (!emojiOpen) return;
    const onPointerDown = (event: PointerEvent) => {
      if (!emojiWrap.current?.contains(event.target as Node)) setEmojiOpen(false);
    };
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setEmojiOpen(false);
    };
    document.addEventListener('pointerdown', onPointerDown);
    document.addEventListener('keydown', onKeyDown);
    return () => {
      document.removeEventListener('pointerdown', onPointerDown);
      document.removeEventListener('keydown', onKeyDown);
    };
  }, [emojiOpen]);

  function insertEmoji(emoji: string) {
    if (draft.text.length + emoji.length > 10000) return;
    const element = textArea.current;
    if (element) {
      const start = element.selectionStart ?? draft.text.length;
      const end = element.selectionEnd ?? draft.text.length;
      const nextText = draft.text.slice(0, start) + emoji + draft.text.slice(end);
      onChange({ ...draft, text: nextText });
      requestAnimationFrame(() => {
        element.focus();
        const cursor = start + emoji.length;
        element.setSelectionRange(cursor, cursor);
      });
    } else {
      onChange({ ...draft, text: draft.text + emoji });
    }
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!pending && (draft.text.trim() || (!editing && draft.files.length) || (editing && hasExistingAttachments))) {
      setEmojiOpen(false);
      onSubmit();
    }
  }

  return (
    <form className="comment-composer" onSubmit={submit} aria-busy={pending}>
      <Avatar src={avatar} alt={name || 'Discuss'} size={onCancel ? 'xs' : 'sm'} />
      <div className="comment-composer-fields">
        <div className="comment-composer-input">
          <textarea ref={textArea} rows={1} value={draft.text} maxLength={10000} disabled={pending}
            aria-label={label} placeholder={placeholder} onChange={event => onChange({ ...draft, text: event.target.value })} />
          <div className="comment-composer-inline-actions">
            {!editing && <CommentFileTrigger files={draft.files} onChange={files => onChange({ ...draft, files })} disabled={pending} onError={onError} />}
            <div ref={emojiWrap} className="comment-emoji-wrap">
              <button type="button" className="comment-composer-icon" disabled={pending}
                aria-label="Chèn emoji" title="Chèn emoji" aria-expanded={emojiOpen}
                onClick={() => setEmojiOpen(open => !open)}>
                <Smile size={16} aria-hidden="true" />
              </button>
              {emojiOpen && (
                <div className="comment-emoji-popover" role="dialog" aria-label="Chọn emoji">
                  {EMOJI_GROUPS.map(([groupLabel, emojis]) => (
                    <section key={groupLabel} aria-label={groupLabel}>
                      <h3>{groupLabel}</h3>
                      <div className="comment-emoji-grid">
                        {emojis.split(' ').map(emoji => (
                          <button key={emoji} type="button" disabled={pending || draft.text.length + emoji.length > 10000}
                            onClick={() => insertEmoji(emoji)}>{emoji}</button>
                        ))}
                      </div>
                    </section>
                  ))}
                </div>
              )}
            </div>
            <button type="submit" className="comment-send" aria-label={editing ? 'Lưu bình luận' : label === 'Nội dung bình luận' ? 'Gửi bình luận' : 'Gửi phản hồi'}
              disabled={pending || (!draft.text.trim() && (editing ? !hasExistingAttachments : !draft.files.length))}>
              {pending ? <LoaderCircle size={15} className="comment-spinner" aria-hidden="true" /> : <Send size={15} aria-hidden="true" />}
            </button>
          </div>
        </div>
        {!editing && <CommentFileList files={draft.files} onChange={files => onChange({ ...draft, files })} disabled={pending} />}
        {onCancel && <div className="comment-composer-tools">
          <button type="button" className="comment-action" disabled={pending} onClick={onCancel}>Hủy</button>
        </div>}
      </div>
    </form>
  );
}

export default function CommentSection({ post, anchor }: { post: Post; anchor: string }) {
  const { id: postId, author } = post;
  const comments = usePostStore(state => state.comments[postId]);
  const { loadComments, addComment, editComment, deleteComment } = usePostStore();
  const { user, isAuthenticated } = useAuthStore();
  const communityRole = useCommunityStore(state => state.communities.find(community => community.name === post.communityName)?.currentUserRole);
  const toast = useToastStore(state => state.addToast);
  const intensity = useSettingsStore(state => state.settings.animationIntensity);
  const reduced = useReducedMotion();
  const threadDuration = reduced || intensity !== 'full' ? 0 : .17;
  const navigate = useNavigate();
  const refreshImages = useCommentImageRefresh(postId, comments);
  const [loadState, setLoadState] = useState<'loading' | 'ready' | 'error'>('loading');
  const [retry, setRetry] = useState(0);
  const [expanded, setExpanded] = useState(true);
  const [sort, setSort] = useState<'priority' | 'newest' | 'oldest'>('priority');
  const [rootLimit, setRootLimit] = useState(COMMENT_BATCH);
  const [openThreads, setOpenThreads] = useState<Record<string, boolean>>({});
  const [replyLimits, setReplyLimits] = useState<Record<string, number>>({});
  const [topDraft, setTopDraft] = useState(EMPTY_DRAFT);
  const [replyDrafts, setReplyDrafts] = useState<Record<string, Draft>>({});
  const [replyingTo, setReplyingTo] = useState<string | null>(null);
  const [editDraft, setEditDraft] = useState<{ id: string; text: string; removedAttachmentIds: string[] } | null>(null);
  const [reported, setReported] = useState<Comment | null>(null);
  const [deleting, setDeleting] = useState<Comment | null>(null);
  const [pending, setPending] = useState<string | null>(null);
  const mutation = useRef(false);
  const lastScrolled = useRef('');
  const [sentId, setSentId] = useState<string>();
  const [dismissedAnchor, setDismissedAnchor] = useState('');

  useEffect(() => {
    if (!COMMENTS_AVAILABLE) return;
    let active = true;
    loadComments(postId)
      .then(() => { if (active) setLoadState('ready'); })
      .catch(() => { if (active) setLoadState('error'); });
    return () => { active = false; };
  }, [loadComments, postId, retry, user?.id]);

  const roots = useMemo(() => visibleCommentTree(comments ?? EMPTY_COMMENTS), [comments]);
  const visibleCount = useMemo(() => countComments(roots), [roots]);
  const preferred = useMemo(() => preferredComment(roots, author.id), [roots, author.id]);
  const sorted = useMemo(() => [...roots].sort((a, b) =>
    sort === 'priority'
      ? comparePriorityComments(a, b, author.id)
      : sort === 'newest' ? compareComments(b, a) : compareComments(a, b)
  ), [roots, sort, author.id]);
  const anchorId = anchor.startsWith('#comment-') ? anchor.slice(9) : '';
  const anchorPath = useMemo(() => anchorId ? commentPath(roots, anchorId) : [], [roots, anchorId]);
  const sentPath = useMemo(() => sentId ? commentPath(roots, sentId) : [], [roots, sentId]);
  const showAnchor = anchorPath.length > 0 && dismissedAnchor !== anchor;
  const showAll = expanded || (showAnchor && anchorPath[0] !== preferred?.id);
  const revealPath = showAnchor ? anchorPath : sentPath;
  const displayed = showAll ? commentBatch(sorted, rootLimit, revealPath[0]) : preferred ? [preferred] : [];
  const moreRoots = roots.length > (preferred ? 1 : 0);

  useEffect(() => {
    if (!anchorId) {
      lastScrolled.current = '';
      return;
    }
    if (!showAnchor || lastScrolled.current === anchorId) return;
    const target = document.getElementById(`comment-${anchorId}`);
    if (target) {
      target.scrollIntoView({ block: 'center' });
      lastScrolled.current = anchorId;
    }
  }, [anchorId, showAnchor, anchorPath]);

  const requireLogin = () => {
    if (isAuthenticated) return true;
    toast('Vui lòng đăng nhập để tham gia thảo luận.', 'warning');
    navigate('/login');
    return false;
  };

  const runMutation = async (key: string, action: () => Promise<void>) => {
    if (mutation.current || !requireLogin()) return;
    mutation.current = true;
    setPending(key);
    try { await action(); }
    catch (error) { toast(error instanceof Error ? error.message : 'Không thể cập nhật bình luận.', 'error'); }
    finally { mutation.current = false; setPending(null); }
  };

  const submitComment = (draft: Draft, parentId?: string) => void runMutation(parentId ?? 'top', async () => {
    const id = await addComment(postId, draft.text.trim(), parentId, draft.files);
    if (!id) return;
    setSentId(id);
    setDismissedAnchor(anchor);
    if (parentId) {
      if (showAll) setExpanded(true);
      setOpenThreads(previous => ({ ...previous, [parentId]: true }));
      setReplyDrafts(previous => ({ ...previous, [parentId]: EMPTY_DRAFT }));
      setReplyingTo(null);
    } else {
      setTopDraft(EMPTY_DRAFT);
      setExpanded(true);
    }
    toast(parentId ? 'Đã gửi phản hồi.' : 'Đã đăng bình luận.', 'success');
  });

  const renderComment = (comment: Comment, depth = 0, inReplyGroup = depth > 0) => {
    const replies = comment.replies ?? EMPTY_COMMENTS;
    const nextOnPath = revealPath[revealPath.indexOf(comment.id) + 1];
    const onRevealPath = revealPath.includes(comment.id) && Boolean(nextOnPath);
    const open = openThreads[comment.id] ?? (depth === 0 || onRevealPath);
    const limit = replyLimits[comment.id] ?? COMMENT_BATCH;
    const visibleReplies = commentBatch(replies, limit, onRevealPath ? nextOnPath : undefined);
    const own = user?.id === comment.author.id;
    const canDelete = Boolean(user && (own || user.role === 'ADMIN' || communityRole === 'OWNER' || communityRole === 'MODERATOR'));
    const date = new Date(comment.createdAt);
    const edit = editDraft?.id === comment.id ? editDraft : null;

    return (
      <div key={comment.id} className="comment-branch">
        <article id={`comment-${comment.id}`} className={`compact-comment${inReplyGroup ? ' compact-comment-reply' : ''}`}>
          <Avatar src={comment.author.avatarUrl} alt={comment.author.displayName} size={inReplyGroup ? 'xs' : 'sm'} />
          <div className="compact-comment-main">
            <header className="compact-comment-meta">
              <Link to={`/u/${comment.author.username}`}>u/{comment.author.username}</Link>
              {comment.author.id === author.id && <span className="comment-author-label">Tác giả</span>}
              {!Number.isNaN(date.getTime()) && <time dateTime={comment.createdAt}>{date.toLocaleDateString('vi-VN', { day: 'numeric', month: 'short', year: 'numeric' })}</time>}
            </header>
            {edit ? (() => {
              const remainingAttachments = (comment.attachments ?? []).filter(att => !edit.removedAttachmentIds.includes(att.id));
              return <>
                <Composer draft={{ text: edit.text, files: [] }} avatar={user?.avatarUrl} name={user?.displayName}
                  label="Chỉnh sửa bình luận" placeholder="Chỉnh sửa bình luận…" editing
                  hasExistingAttachments={remainingAttachments.length > 0}
                  pending={pending === comment.id}
                  onChange={draft => setEditDraft({ ...edit, text: draft.text })} onCancel={() => setEditDraft(null)}
                  onSubmit={() => void runMutation(comment.id, async () => {
                    await editComment(postId, comment.id, edit.text.trim(), edit.removedAttachmentIds);
                    setEditDraft(null);
                    toast('Đã cập nhật bình luận.', 'success');
                  })} onError={message => toast(message, 'error')} />
                {remainingAttachments.length > 0 && (
                  <ul className="mt-2 flex flex-wrap gap-2" aria-label="Tệp đính kèm hiện tại">
                    {remainingAttachments.map(att => (
                      <li key={att.id} title={att.fileName}
                        className="relative h-16 w-16 shrink-0 overflow-hidden rounded-lg border border-[var(--border-color)] bg-[var(--bg-elevated)] flex items-center justify-center">
                        {att.contentType.startsWith('image/')
                          ? <img src={att.url} alt={att.fileName} className="h-full w-full object-cover" />
                          : att.contentType === 'video/mp4'
                            ? <video src={att.url} muted playsInline preload="metadata" className="h-full w-full object-cover" />
                            : <FileText className="h-6 w-6 text-[var(--text-muted)]" />}
                        <button type="button" disabled={pending === comment.id} aria-label={`Xóa ${att.fileName}`}
                          onClick={() => setEditDraft({ ...edit, removedAttachmentIds: [...edit.removedAttachmentIds, att.id] })}
                          className="absolute right-0.5 top-0.5 grid h-5 w-5 place-items-center rounded-full bg-black/65 text-white hover:bg-black/85 disabled:opacity-40">
                          <X size={12} />
                        </button>
                      </li>
                    ))}
                  </ul>
                )}
              </>;
            })() : <>
              <p className="compact-comment-text">{comment.content}</p>
              <CommentAttachmentList attachments={comment.attachments} onRefresh={refreshImages} />
            </>}
            <div className="compact-comment-actions">
              <CommentVotes comment={comment} />
              <button type="button" className="comment-action" aria-expanded={replyingTo === comment.id} disabled={pending !== null}
                onClick={() => { if (requireLogin()) setReplyingTo(replyingTo === comment.id ? null : comment.id); }}>
                <CornerDownRight size={14} aria-hidden="true" /> Trả lời
              </button>
              <DropdownMenu modal={false}>
                <DropdownMenuTrigger type="button" className="comment-action" aria-label={`Thao tác bình luận của ${comment.author.username}`}>
                  <MoreHorizontal size={16} aria-hidden="true" />
                </DropdownMenuTrigger>
                <DropdownMenuContent align="start" className="comment-menu">
                  {own && <DropdownMenuItem disabled={pending !== null} onClick={() => setEditDraft({ id: comment.id, text: comment.content, removedAttachmentIds: [] })}><Pencil size={14} /> Chỉnh sửa</DropdownMenuItem>}
                  {canDelete && <DropdownMenuItem disabled={pending !== null} variant="destructive" onClick={() => setDeleting(comment)}><Trash2 size={14} /> Xóa</DropdownMenuItem>}
                  {!own && <DropdownMenuItem onClick={() => setReported(comment)}><Flag size={14} /> Báo cáo</DropdownMenuItem>}
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
            {replyingTo === comment.id && <Composer draft={replyDrafts[comment.id] ?? EMPTY_DRAFT} avatar={user?.avatarUrl} name={user?.displayName}
              label={`Trả lời @${comment.author.username}`} placeholder={`Trả lời @${comment.author.username}…`}
              pending={pending === comment.id} onChange={draft => setReplyDrafts(previous => ({ ...previous, [comment.id]: draft }))}
              onSubmit={() => submitComment(replyDrafts[comment.id] ?? EMPTY_DRAFT, comment.id)} onCancel={() => setReplyingTo(null)}
              onError={message => toast(message, 'error')} />}
            {replies.length > 0 && <button type="button" className="comment-action comment-thread-toggle" aria-expanded={open}
              aria-controls={open ? `replies-${comment.id}` : undefined}
              onClick={() => setOpenThreads(previous => ({ ...previous, [comment.id]: !open }))}>
              <ChevronDown size={14} aria-hidden="true" /> {open ? 'Thu gọn phản hồi' : `Xem ${replies.length} phản hồi`}
            </button>}
          </div>
        </article>
        <AnimatePresence>
          {open && replies.length > 0 && <motion.div key="replies" id={`replies-${comment.id}`}
            className={`comment-replies${depth >= 2 ? ' comment-replies-flat' : ''}`}
            initial={threadDuration ? { opacity: 0 } : false} animate={{ opacity: 1 }}
            exit={{ opacity: 0 }} transition={{ duration: threadDuration }}>
            {visibleReplies.map(reply => renderComment(reply, depth + 1))}
            {visibleReplies.length < replies.length && <button className="comment-action comment-thread-toggle" type="button"
              onClick={() => setReplyLimits(previous => ({ ...previous, [comment.id]: limit + COMMENT_BATCH }))}>Xem thêm phản hồi</button>}
          </motion.div>}
        </AnimatePresence>
      </div>
    );
  };

  return (
    <section id="comments" className="compact-comments" aria-labelledby="comment-heading">
      <header className="compact-comments-header">
        <h2 id="comment-heading">Bình luận{loadState === 'ready' && ` (${visibleCount.toLocaleString('vi-VN')})`}</h2>
        {roots.length > 1 && <select aria-label="Sắp xếp bình luận" value={sort} onChange={event => {
          const next = event.target.value;
          setSort(next === 'oldest' ? 'oldest' : next === 'newest' ? 'newest' : 'priority');
          setRootLimit(COMMENT_BATCH);
        }}>
          <option value="priority">Nổi bật</option>
          <option value="newest">Mới nhất</option>
          <option value="oldest">Cũ nhất</option>
        </select>}
      </header>
      {!COMMENTS_AVAILABLE ? <p className="comment-empty">Bình luận hiện chưa khả dụng.</p> : <>
        {loadState === 'loading' && <p className="comment-empty" role="status">Đang tải bình luận…</p>}
        {loadState === 'error' && <div className="comment-empty" role="alert">Không thể tải bình luận. <button className="comment-action" type="button"
          onClick={() => { setLoadState('loading'); setRetry(value => value + 1); }}>Thử lại</button></div>}
        {loadState === 'ready' && <>
          {displayed.length === 0 && <p className="comment-empty">{roots.length ? 'Chưa có bình luận gốc khả dụng.' : 'Chưa có bình luận.'}</p>}
          <div id="comment-list" className="compact-comment-list">{displayed.map(comment => renderComment(comment, 0, comment.parentCommentId !== null))}</div>
          {showAll && displayed.length < roots.length && <button type="button" className="comment-action comment-load-more"
            onClick={() => setRootLimit(value => value + COMMENT_BATCH)}>Tải thêm bình luận</button>}
          {moreRoots && <button type="button" className="comment-action comment-list-toggle" aria-expanded={showAll} aria-controls="comment-list"
            onClick={() => { setExpanded(!showAll); if (showAll) { setDismissedAnchor(anchor); setSentId(undefined); setOpenThreads({}); } }}>
              <ChevronDown size={15} aria-hidden="true" /> {showAll ? 'Thu gọn bình luận' : 'Xem thêm bình luận'}
          </button>}
        </>}
        {isAuthenticated && loadState === 'ready' && <Composer draft={topDraft} avatar={user?.avatarUrl} name={user?.displayName} label="Nội dung bình luận"
          placeholder="Tham gia cuộc thảo luận..." pending={pending === 'top'} onChange={setTopDraft} onSubmit={() => submitComment(topDraft)}
          onError={message => toast(message, 'error')} />}
        {!isAuthenticated && <Link className="comment-login" to="/login">Đăng nhập để bình luận</Link>}
      </>}
      {reported && <ReportModal isOpen onClose={() => setReported(null)} contentType="COMMENT" contentId={reported.id}
        contentTitle={reported.content} communityName={post.communityName} targetUsername={reported.author.username} />}
      {deleting && <ConfirmDialog isOpen onClose={() => setDeleting(null)} title="Xóa bình luận"
        message="Bạn có chắc chắn muốn xóa bình luận này?" confirmLabel="Xóa bình luận" isLoading={pending === deleting.id}
        onConfirm={() => void runMutation(deleting.id, async () => {
          await deleteComment(postId, deleting.id);
          setDeleting(null);
          toast('Đã xóa bình luận.', 'success');
        })} />}
    </section>
  );
}
