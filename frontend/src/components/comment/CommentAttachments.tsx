import { useEffect, useRef, useState } from 'react';
import { ChevronLeft, ChevronRight, FileText, ImagePlus, Play, X } from 'lucide-react';
import { imageRequestError } from '../../utils/imageUploadLimits';
import type { CommentAttachment } from '../../types';
import ImageLightbox from '../post/ImageLightbox';
import '../post/postContent.css';

export const MAX_COMMENT_FILE_SIZE = 10 * 1024 * 1024;

function FilePreview({ file }: { file: File }) {
  const [url, setUrl] = useState('');
  useEffect(() => {
    if (!file.type.startsWith('image/') && file.type !== 'video/mp4') return;
    const next = URL.createObjectURL(file); setUrl(next);
    return () => URL.revokeObjectURL(next);
  }, [file]);
  if (url && file.type === 'video/mp4') return <video src={url} muted playsInline preload="metadata" className="h-full w-full object-cover" />;
  return url ? <img src={url} alt={file.name} className="h-full w-full object-cover" />
    : <FileText className="h-6 w-6 text-[var(--text-muted)]" />;
}

export function CommentFileTrigger({ files, onChange, disabled, onError }: {
  files: File[]; onChange: (files: File[]) => void; disabled?: boolean; onError: (message: string) => void;
}) {
  const images = useRef<HTMLInputElement>(null);
  const select = (selected: FileList | null) => {
    const next = [...files, ...Array.from(selected || [])];
    if (next.some(file => !['image/jpeg', 'image/png', 'image/webp', 'image/gif', 'video/mp4'].includes(file.type))) {
      onError('Bình luận hỗ trợ ảnh JPEG, PNG, WebP, GIF và video MP4.'); return;
    }
    if (next.some(file => file.size > MAX_COMMENT_FILE_SIZE || file.size === 0)) {
      onError('Chọn tệp có dung lượng lớn hơn 0 và không quá 10 MB.'); return;
    }
    const sizeError = imageRequestError(next);
    if (sizeError) { onError(sizeError); return; }
    onChange(next);
  };
  return <>
    <button type="button" disabled={disabled} onClick={() => images.current?.click()}
      className="comment-composer-icon"
      aria-label="Đính kèm ảnh hoặc video" title="Đính kèm ảnh hoặc video">
      <ImagePlus size={16} aria-hidden="true" />
    </button>
    <input ref={images} type="file" multiple accept="image/jpeg,image/png,image/webp,image/gif,video/mp4" className="hidden" aria-label="Chọn ảnh hoặc video đính kèm"
      onChange={e => { select(e.target.files); e.target.value = ''; }} />
  </>;
}

export function CommentFileList({ files, onChange, disabled }: {
  files: File[]; onChange: (files: File[]) => void; disabled?: boolean;
}) {
  if (!files.length) return null;
  return <ul className="mt-2 flex flex-wrap gap-2" aria-label="Tệp đã chọn">
    {files.map((file, index) => <li key={`${file.name}-${index}`} title={file.name}
      className="relative h-16 w-16 shrink-0 overflow-hidden rounded-lg border border-[var(--border-color)] bg-[var(--bg-elevated)] flex items-center justify-center">
      <FilePreview file={file} />
      <button type="button" disabled={disabled} aria-label={`Gỡ ${file.name}`}
        onClick={() => onChange(files.filter((_, i) => i !== index))}
        className="absolute right-0.5 top-0.5 grid h-5 w-5 place-items-center rounded-full bg-black/65 text-white hover:bg-black/85 disabled:opacity-40">
        <X size={12} />
      </button>
    </li>)}
  </ul>;
}

export function CommentFilePicker({ files, onChange, disabled, onError, compact = false }: {
  files: File[]; onChange: (files: File[]) => void; disabled?: boolean; onError: (message: string) => void; compact?: boolean;
}) {
  return <div className="space-y-2 min-w-0">
    <div className="flex flex-wrap items-center gap-3 text-[13px] text-[var(--text-secondary)]">
      <CommentFileTrigger files={files} onChange={onChange} disabled={disabled} onError={onError} />
      {!compact && <span>Ảnh hoặc video</span>}
    </div>
    <CommentFileList files={files} onChange={onChange} disabled={disabled} />
  </div>;
}

export function CommentAttachmentList({ attachments, onRefresh }: { attachments?: CommentAttachment[]; onRefresh?: () => Promise<void> }) {
  const [failedMedia, setFailedMedia] = useState(new Set<string>());
  const [refreshing, setRefreshing] = useState(false);
  const [activeIndex, setActiveIndex] = useState(0);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const media = (attachments || []).filter(file => file.contentType.startsWith('image/') || file.contentType === 'video/mp4');
  const otherFiles = (attachments || []).filter(file => !file.contentType.startsWith('image/') && file.contentType !== 'video/mp4');
  const safeIndex = media.length ? Math.min(activeIndex, media.length - 1) : 0;
  const activeFile = media[safeIndex];
  const selectedIndex = media.findIndex(file => file.id === selectedId);
  if (!attachments?.length) return null;

  const step = (offset: number) => setActiveIndex(current => (current + offset + media.length) % media.length);

  return <div className="pl-8 min-w-0">
    {activeFile && (
      <div className="comment-media-carousel" aria-label="Tệp đính kèm bình luận">
        {activeFile.contentType.startsWith('image/')
          ? <button type="button" className="post-gallery-image post-media-tile comment-media-tile"
              aria-label={`Xem ${activeFile.fileName} kích thước lớn`} onClick={() => setSelectedId(activeFile.id)}>
              <img key={activeFile.id} src={activeFile.url} alt={activeFile.fileName} loading="lazy"
                onError={() => setFailedMedia(previous => new Set(previous).add(activeFile.id))}
                onLoad={() => setFailedMedia(previous => { const next = new Set(previous); next.delete(activeFile.id); return next; })}
              />
            </button>
          : <button type="button" className="post-gallery-image post-media-tile comment-media-tile comment-video-tile"
              aria-label={`Phát video ${activeFile.fileName}`} onClick={() => setSelectedId(activeFile.id)}>
              <video key={activeFile.id} src={activeFile.url} muted playsInline preload="metadata"
                onError={() => setFailedMedia(previous => new Set(previous).add(activeFile.id))}
                onLoadedMetadata={() => setFailedMedia(previous => { const next = new Set(previous); next.delete(activeFile.id); return next; })}
              />
              <span className="comment-video-play" aria-hidden="true"><Play size={20} fill="currentColor" /></span>
            </button>}
        {media.length > 1 && <>
          <span className="comment-carousel-counter" aria-live="polite">{safeIndex + 1} / {media.length}</span>
          <button type="button" className="comment-carousel-nav comment-carousel-prev" aria-label="Tệp trước"
            onClick={event => { event.stopPropagation(); step(-1); }}>
            <ChevronLeft size={16} />
          </button>
          <button type="button" className="comment-carousel-nav comment-carousel-next" aria-label="Tệp tiếp theo"
            onClick={event => { event.stopPropagation(); step(1); }}>
            <ChevronRight size={16} />
          </button>
          <div className="comment-carousel-dots" role="tablist" aria-label="Chọn ảnh hoặc video">
            {media.map((file, index) => (
              <button key={file.id} type="button" role="tab" aria-selected={index === safeIndex}
                aria-label={`Xem tệp ${index + 1}`}
                className={`comment-carousel-dot${index === safeIndex ? ' is-active' : ''}`}
                onClick={event => { event.stopPropagation(); setActiveIndex(index); }} />
            ))}
          </div>
        </>}
        {failedMedia.has(activeFile.id) && onRefresh && <button type="button" disabled={refreshing}
          className="mt-1 block text-xs text-[var(--text-secondary)] underline" onClick={async () => {
            setRefreshing(true);
            try { await onRefresh(); } catch { /* Keep the retry action visible. */ } finally { setRefreshing(false); }
          }}>{refreshing ? 'Đang tải lại…' : 'Tệp chưa tải được. Thử lại'}</button>}
      </div>
    )}
    {otherFiles.length > 0 && <ul className="mt-1.5 space-y-1">
      {otherFiles.map(file => <li key={file.id}>
        <a href={file.url} target="_blank" rel="noopener noreferrer" className="inline-flex items-center gap-2 text-sm">
          <FileText size={16} /><span className="break-all">{file.fileName}</span>
        </a>
      </li>)}
    </ul>}
    {selectedIndex >= 0 && <ImageLightbox
      images={media.map(file => ({
        url: file.url,
        alt: file.fileName,
        type: file.contentType === 'video/mp4' ? 'video' : 'image',
      }))}
      index={selectedIndex} onChange={index => { setActiveIndex(index); setSelectedId(media[index].id); }} onClose={() => setSelectedId(null)} />}
  </div>;
}
