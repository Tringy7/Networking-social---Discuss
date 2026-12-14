import { useEffect, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { CheckCircle2, ExternalLink, FileText, Flag, MessageSquare, ShieldCheck, XCircle } from 'lucide-react';
import Button from '../ui/Button';
import apiClient from '../../services/apiClient';
import { useToastStore } from '../../store/useToastStore';
import type { ReportStatus } from '../../types';

const reportTypes = { POST: 'Bài viết', COMMENT: 'Bình luận' } as const;
const reportStatuses = { PENDING: 'Chờ xử lý', RESOLVED: 'Đã giải quyết', REJECTED: 'Đã bác bỏ' } as const;
const reasons: Record<string, string> = {
  SPAM: 'Spam', HARASSMENT: 'Quấy rối', HATE_SPEECH: 'Ngôn từ thù ghét',
  INAPPROPRIATE_CONTENT: 'Nội dung không phù hợp', MISINFORMATION: 'Thông tin sai lệch', OTHER: 'Khác',
};
type ReportType = keyof typeof reportTypes;
type Decision = 'resolve' | 'reject';
type CommunityReport = {
  id: number;
  targetId: number;
  reporterUsername: string;
  reason: string;
  description: string | null;
  status: ReportStatus;
  resolutionNote: string | null;
  resolvedBy: string | null;
};
type ReportPage = { content: CommunityReport[]; totalPages: number };
const statusBadgeStyle: Record<ReportStatus, string> = {
  PENDING: 'bg-amber-500/12 text-amber-700 dark:text-amber-300 border-amber-500/25',
  RESOLVED: 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300 border-emerald-500/25',
  REJECTED: 'bg-[var(--bg-hover)] text-[var(--text-secondary)] border-[var(--border-color)]',
};
const control = 'rounded-xl border border-[var(--border-color)] bg-[var(--bg-surface)] px-3 py-2 text-sm text-[var(--text-primary)] outline-none focus:border-[var(--color-orange-ink)]';

export default function CommunityReportsPanel({ name, canReview }: { name: string; canReview: boolean }) {
  const [params, setParams] = useSearchParams();
  const [type, setType] = useState<ReportType>(() => params.get('type') === 'COMMENT' ? 'COMMENT' : 'POST');
  const [status, setStatus] = useState<ReportStatus | ''>(() => {
    const saved = params.get('status');
    if (saved === 'ALL') return '';
    return saved === 'RESOLVED' || saved === 'REJECTED' || saved === 'PENDING' ? saved : 'PENDING';
  });

  const updateFilter = (nextType: ReportType, nextStatus: ReportStatus | '') => {
    setType(nextType);
    setStatus(nextStatus);
    setPage(0);
    setDecision(null);
    setResult(null);
    const next = new URLSearchParams(params);
    next.set('type', nextType);
    next.set('status', nextStatus || 'ALL');
    setParams(next, { replace: true });
  };
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [result, setResult] = useState<ReportPage | null>(null);
  const [error, setError] = useState('');
  const [decision, setDecision] = useState<{ id: number; action: Decision } | null>(null);
  const [note, setNote] = useState('');
  const [reviewError, setReviewError] = useState('');
  const [saving, setSaving] = useState(false);
  const notify = useToastStore(state => state.addToast);
  const base = `/communities/${encodeURIComponent(name)}/reports`;

  useEffect(() => {
    let active = true;
    setResult(null);
    setError('');
    const query = new URLSearchParams({ type, page: String(page), size: '10' });
    if (status) query.set('status', status);
    apiClient.get<ReportPage>(`${base}?${query}`)
      .then(data => {
        if (!active) return;
        const lastPage = Math.max(0, data.totalPages - 1);
        if (page > lastPage) setPage(lastPage);
        else setResult(data);
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải báo cáo.');
      });
    return () => { active = false; };
  }, [base, type, status, page, revision]);

  const beginReview = (id: number, action: Decision) => {
    setDecision({ id, action });
    setNote('');
    setReviewError('');
  };

  const review = async (event: FormEvent) => {
    event.preventDefault();
    if (!canReview || !decision || !note.trim() || saving) return;
    setSaving(true);
    setReviewError('');
    try {
      await apiClient.patch(`${base}/${type}/${decision.id}/${decision.action}`, { resolutionNote: note.trim() });
      setDecision(null);
      setResult(null);
      setRevision(value => value + 1);
      notify(decision.action === 'resolve' ? 'Đã giải quyết báo cáo.' : 'Đã bác bỏ báo cáo.', 'success');
    } catch (cause) {
      setReviewError(cause instanceof Error ? cause.message : 'Không thể xử lý báo cáo.');
    } finally {
      setSaving(false);
    }
  };

  return <div className="space-y-5 p-4 sm:p-6">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div className="inline-flex rounded-xl border border-[var(--border-color)] bg-[var(--bg-main)] p-1" role="group" aria-label="Loại báo cáo">
        {(Object.entries(reportTypes) as [ReportType, string][]).map(([value, label]) => (
          <button
            key={value}
            type="button"
            disabled={saving}
            aria-pressed={type === value}
            onClick={() => updateFilter(value, status)}
            className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold transition-colors cursor-pointer ${
              type === value
                ? 'bg-[var(--color-orange-soft)] text-[var(--color-orange-ink)]'
                : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)]'
            }`}
          >
            {value === 'POST' ? <FileText size={14} aria-hidden="true" /> : <MessageSquare size={14} aria-hidden="true" />}
            {label}
          </button>
        ))}
      </div>

      <div className="flex flex-wrap items-center gap-1.5" role="group" aria-label="Trạng thái">
        {([['PENDING', 'Chờ xử lý'], ['RESOLVED', 'Đã giải quyết'], ['REJECTED', 'Đã bác bỏ'], ['', 'Tất cả']] as const).map(([value, label]) => (
          <button
            key={value || 'ALL'}
            type="button"
            disabled={saving}
            aria-pressed={status === value}
            onClick={() => updateFilter(type, value)}
            className={`rounded-full border px-3 py-1 text-xs font-medium transition-colors cursor-pointer ${
              status === value
                ? 'border-[var(--color-orange-border)] bg-[var(--color-orange-soft)] text-[var(--color-orange-ink)]'
                : 'border-[var(--border-color)] bg-transparent text-[var(--text-secondary)] hover:bg-[var(--bg-hover)] hover:text-[var(--text-primary)]'
            }`}
          >
            {label}
          </button>
        ))}
      </div>
    </div>

    {error ? <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[var(--border-color)] bg-[var(--bg-main)] p-4 text-sm text-[var(--color-danger)]" role="alert">
      <p>{error}</p>
      <Button size="sm" variant="secondary" onClick={() => setRevision(value => value + 1)}>Thử lại</Button>
    </div> : !result ? <div className="space-y-3" role="status" aria-label="Đang tải báo cáo">
      {[0, 1].map(i => <div key={i} className="h-28 animate-pulse rounded-2xl border border-[var(--border-color)] bg-[var(--bg-main)]" />)}
    </div> : result.content.length === 0 ? (
      <div role="status" className="flex flex-col items-center justify-center gap-2 rounded-2xl border border-dashed border-[var(--border-color)] bg-[var(--bg-main)] py-10 text-center">
        <ShieldCheck size={28} className="text-[var(--text-muted)]" aria-hidden="true" />
        <p className="text-sm font-medium text-[var(--text-primary)]">Không có báo cáo phù hợp</p>
        <p className="text-xs text-[var(--text-secondary)]">Mọi thứ trong cộng đồng đều đang ổn định.</p>
      </div>
    ) : (
      <div className="space-y-3">
        {result.content.map(report => (
          <article key={report.id} className="space-y-3 rounded-2xl border border-[var(--border-color)] bg-[var(--bg-main)] p-4 transition-colors hover:border-[var(--border-hover)]">
            <header className="flex flex-wrap items-start justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <span className="grid h-8 w-8 shrink-0 place-items-center rounded-xl bg-[var(--color-orange-soft)] text-[var(--color-orange-ink)]">
                  {type === 'POST' ? <FileText size={16} aria-hidden="true" /> : <MessageSquare size={16} aria-hidden="true" />}
                </span>
                <div className="min-w-0">
                  <h3 className="text-sm font-bold text-[var(--text-primary)]">
                    {type === 'POST' ? (
                      <Link className="inline-flex items-center gap-1 hover:text-[var(--color-orange-ink)] hover:underline" to={`/post/${report.targetId}`}>
                        Bài viết #{report.targetId}
                        <ExternalLink size={13} aria-hidden="true" />
                      </Link>
                    ) : `Bình luận #${report.targetId}`}
                  </h3>
                  <div className="mt-0.5 flex flex-wrap items-center gap-1.5 text-xs text-[var(--text-secondary)]">
                    <span className="inline-flex items-center gap-1 rounded-md bg-[var(--bg-hover)] px-1.5 py-0.5 font-medium text-[var(--text-primary)]">
                      <Flag size={11} aria-hidden="true" />
                      {reasons[report.reason] || report.reason}
                    </span>
                    <span>·</span>
                    <Link to={`/u/${encodeURIComponent(report.reporterUsername)}`} className="hover:text-[var(--color-orange-ink)] hover:underline">
                      @{report.reporterUsername}
                    </Link>
                  </div>
                </div>
              </div>
              <span className={`inline-flex shrink-0 items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${statusBadgeStyle[report.status]}`}>
                {reportStatuses[report.status]}
              </span>
            </header>

            {report.description && (
              <p className="rounded-xl bg-[var(--bg-surface)] px-3 py-2 text-xs leading-relaxed text-[var(--text-secondary)] whitespace-pre-wrap break-words border border-[var(--border-color)]">
                {report.description}
              </p>
            )}

            {report.resolutionNote && (
              <p className="rounded-xl bg-[var(--bg-surface)] px-3 py-2 text-xs leading-relaxed text-[var(--text-primary)] whitespace-pre-wrap break-words border border-[var(--border-color)]">
                <strong>Ghi chú xử lý:</strong> {report.resolutionNote}
                {report.resolvedBy && <span className="text-[var(--text-secondary)]"> · @{report.resolvedBy}</span>}
              </p>
            )}

            {canReview && report.status === 'PENDING' && (decision?.id === report.id ?
              <form className="space-y-2 rounded-xl border border-[var(--border-color)] bg-[var(--bg-surface)] p-3" onSubmit={review}>
                <label className="grid gap-1.5 text-xs font-semibold text-[var(--text-primary)]">Ghi chú xử lý
                  <textarea className={control} rows={2} value={note} onChange={event => setNote(event.target.value)}
                    placeholder="Nhập lý do giải quyết hoặc bác bỏ báo cáo…"
                    required maxLength={2000} disabled={saving} aria-keyshortcuts="Control+Enter Meta+Enter"
                    onKeyDown={event => {
                      if (event.key !== 'Enter' || !(event.ctrlKey || event.metaKey) || event.nativeEvent.isComposing) return;
                      event.preventDefault();
                      if (!event.repeat) event.currentTarget.form?.requestSubmit();
                    }} />
                  <small className="font-normal text-[var(--text-muted)]">Ctrl + Enter hoặc ⌘ + Enter để xác nhận</small>
            </label>
            {reviewError && <p role="alert" className="text-sm text-[var(--color-danger)]">{reviewError}</p>}
            <div className="flex flex-wrap gap-2">
              <Button type="button" size="sm" variant="secondary" disabled={saving} onClick={() => setDecision(null)}>Hủy</Button>
              <Button type="submit" size="sm" disabled={!note.trim()} isLoading={saving}>
                {decision.action === 'resolve' ? 'Xác nhận giải quyết' : 'Xác nhận bác bỏ'}
              </Button>
            </div>
          </form> :
          <div className="flex flex-wrap justify-end gap-2 pt-1">
            <Button type="button" size="sm" variant="secondary" disabled={saving} leftIcon={<XCircle size={15} />} onClick={() => beginReview(report.id, 'reject')}>Bác bỏ</Button>
            <Button type="button" size="sm" disabled={saving} leftIcon={<CheckCircle2 size={15} />} onClick={() => beginReview(report.id, 'resolve')}>Giải quyết</Button>
          </div>)}
      </article>))}
      </div>
    )}

    {result && result.totalPages > 1 && <nav aria-label="Phân trang báo cáo" className="flex flex-wrap items-center gap-3 text-sm">
      <Button size="sm" variant="secondary" disabled={saving || page === 0} onClick={() => {
        setDecision(null); setResult(null); setPage(page - 1);
      }}>Trang trước</Button>
      <span>Trang {page + 1} / {result.totalPages}</span>
      <Button size="sm" variant="secondary" disabled={saving || page + 1 >= result.totalPages} onClick={() => {
        setDecision(null); setResult(null); setPage(page + 1);
      }}>Trang sau</Button>
    </nav>}
  </div>;
}
