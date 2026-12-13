import { useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, ExternalLink } from 'lucide-react';
import type { Post } from '../../types';
import VideoPlayer from '../common/VideoPlayer';
import PostMarkdown from './PostMarkdown';
import ImageLightbox from './ImageLightbox';
import { httpUrl } from './postUrls';

type BodyPost = Pick<Post, 'title' | 'content' | 'type' | 'media' | 'linkUrl'>;

export default function PostBody({ post, preview = false, compact = false, hideContent = false }: { post: BodyPost; preview?: boolean; compact?: boolean; hideContent?: boolean }) {
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const openedHere = useRef(false);
  const [slideIndex, setSlideIndex] = useState(0);

  const media = post.media || [];
  const mediaUrl = (url: string) => httpUrl(url) || (preview && url.startsWith('blob:') ? url : undefined);
  const attachments = media.filter((item) => !item.inlineImage && (item.type === 'IMAGE' || item.type === 'VIDEO') && mediaUrl(item.url));
  const images = media.filter((item) => item.type === 'IMAGE' && mediaUrl(item.url));
  const selected = images.findIndex((item) => mediaUrl(item.url) === searchParams.get('image'));

  const currentIndex = attachments.length > 0 ? Math.min(slideIndex, attachments.length - 1) : 0;
  const currentItem = attachments[currentIndex];
  const currentUrl = currentItem ? mediaUrl(currentItem.url) : undefined;
  const hasMultiple = attachments.length > 1;

  const selectImage = (index: number, replace = false) => {
    const url = mediaUrl(images[index]?.url || '');
    if (!url) return;
    const params = new URLSearchParams(searchParams);
    params.set('image', url);
    setSearchParams(params, { replace, preventScrollReset: true });
  };
  const openImage = (url: string) => {
    const index = images.findIndex((item) => mediaUrl(item.url) === url);
    if (index >= 0) { openedHere.current = true; selectImage(index); }
  };
  const closeImage = () => {
    if (openedHere.current) { openedHere.current = false; navigate(-1); }
    else {
      const params = new URLSearchParams(searchParams);
      params.delete('image');
      setSearchParams(params, { replace: true, preventScrollReset: true });
    }
  };

  const goPrev = (e: React.MouseEvent) => {
    e.stopPropagation();
    setSlideIndex((prev) => Math.max(0, prev - 1));
  };
  const goNext = (e: React.MouseEvent) => {
    e.stopPropagation();
    setSlideIndex((prev) => Math.min(attachments.length - 1, prev + 1));
  };

  const link = httpUrl(post.linkUrl);
  return <div className={`post-body-content${compact ? ' post-body-compact' : ''}`}>
    {currentItem && currentUrl && (
      <div
        className="post-media-carousel"
        data-kind={currentItem.type.toLowerCase()}
        role="region"
        aria-roledescription={hasMultiple ? 'carousel' : undefined}
        aria-label={`${attachments.length} tệp đính kèm`}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="post-media-stage">
          {currentItem.type === 'IMAGE' ? (
            <>
              <img className="post-media-backdrop" src={currentUrl} alt="" aria-hidden="true" />
              <button
                type="button"
                className="post-media-slide-btn"
                aria-label={`Xem ảnh ${currentIndex + 1} kích thước lớn`}
                onClick={() => openImage(currentUrl)}
              >
                <img
                  src={currentUrl}
                  alt={currentItem.caption || `${post.title} — ảnh ${currentIndex + 1}`}
                  loading="lazy"
                />
              </button>
            </>
          ) : (
            <div className="post-media-video-wrap">
              <VideoPlayer compact src={currentUrl} label={currentItem.caption || post.title} />
            </div>
          )}

          {hasMultiple && (
            <span className="post-media-counter" aria-live="polite">
              {currentIndex + 1} / {attachments.length}
            </span>
          )}

          {hasMultiple && currentIndex > 0 && (
            <button
              type="button"
              className="post-media-nav post-media-nav--prev"
              aria-label="Tệp trước"
              onClick={goPrev}
            >
              <ChevronLeft size={20} aria-hidden="true" />
            </button>
          )}

          {hasMultiple && currentIndex < attachments.length - 1 && (
            <button
              type="button"
              className="post-media-nav post-media-nav--next"
              aria-label="Tệp tiếp theo"
              onClick={goNext}
            >
              <ChevronRight size={20} aria-hidden="true" />
            </button>
          )}

          {hasMultiple && (
            <div className="post-media-dots" role="tablist" aria-label="Chọn tệp đính kèm">
              {attachments.map((item, index) => (
                <button
                  key={item.objectKey || item.url || index}
                  type="button"
                  role="tab"
                  aria-selected={index === currentIndex}
                  aria-label={`Chuyển đến tệp ${index + 1}`}
                  className={index === currentIndex ? 'is-active' : undefined}
                  onClick={(e) => { e.stopPropagation(); setSlideIndex(index); }}
                />
              ))}
            </div>
          )}
        </div>
        {currentItem.caption && <p className="post-media-caption">{currentItem.caption}</p>}
      </div>
    )}

    {!hideContent && post.content && <PostMarkdown content={post.content} images={media.filter((item) => item.type === 'IMAGE')} onImageClick={openImage} />}

    {link && <a className="post-link-card" href={link} target="_blank" rel="noopener noreferrer">
      <ExternalLink size={20} /><span><strong>{new URL(link).hostname}</strong><span>{link}</span></span>
    </a>}
    {selected >= 0 && images[selected] && <ImageLightbox images={images.map((item) => ({ url: mediaUrl(item.url)!, alt: item.caption || post.title }))}
      index={selected} onChange={(index) => selectImage(index, true)} onClose={closeImage} />}
  </div>;
}
