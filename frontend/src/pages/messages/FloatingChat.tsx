import { useEffect, useRef, useState } from 'react';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationPreferences } from '../../store/useNotificationPreferences';
import { Maximize2, Minus, X } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useChatStore } from '../../store/useChatStore';
import { ChatContent } from './MessagesPage';

const FAB_SIZE = 52;
const EDGE_MARGIN = 16;
const STORAGE_KEY = 'discuss_chat_dock_pos';

type DockPos = { edge: 'left' | 'right'; y: number };

function clampY(y: number): number {
  if (typeof window === 'undefined') return 100;
  return Math.max(EDGE_MARGIN, Math.min(window.innerHeight - FAB_SIZE - EDGE_MARGIN, y));
}

function loadSavedPos(): DockPos {
  if (typeof window === 'undefined') return { edge: 'right', y: 100 };
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Partial<DockPos>;
      if ((parsed.edge === 'left' || parsed.edge === 'right') && typeof parsed.y === 'number') {
        return { edge: parsed.edge, y: clampY(parsed.y) };
      }
    }
  } catch { /* ignore */ }
  return { edge: 'right', y: clampY(window.innerHeight - FAB_SIZE - 24) };
}

function DiscussMark({ size = 24 }: { size?: number }) {
  return (
    <svg viewBox="0 0 32 32" width={size} height={size} fill="none" className="chat-dock-brand-mark" aria-hidden="true">
      <path d="M3 4h18v16H11l-8 7V4Z" fill="currentColor" />
      <path d="M24 10h5v18l-7-5h-8v-1h10V10Z" fill="currentColor" />
      <path d="M8 10h8M8 14h5" stroke="var(--mark-cut, var(--bg-surface))" strokeWidth="2" />
    </svg>
  );
}

export default function FloatingChat() {
  const mode = useChatStore(state => state.window);
  const connection = useChatStore(state => state.connection);
  const launch = useChatStore(state => state.launch);
  const target = useChatStore(state => state.target);
  const openChatWindow = useChatStore(state => state.openWindow);
  const minimize = useChatStore(state => state.minimizeWindow);
  const closeChatWindow = useChatStore(state => state.closeWindow);
  const select = useChatStore(state => state.selectTarget);
  const userId = useAuthStore(state => state.user?.id);
  const chatAlerts = useNotificationPreferences(state => !userId || state.accounts[userId]?.chat !== false);
  const unread = useChatStore(state => chatAlerts && state.threads.some(thread => !thread.hidden && !thread.muted && thread.unread > 0));

  const [dockPos, setDockPos] = useState<DockPos>(loadSavedPos);
  const [dragCoord, setDragCoord] = useState<{ x: number; y: number } | null>(null);
  const dragState = useRef<{
    pointerId: number;
    startX: number;
    startY: number;
    originX: number;
    originY: number;
    moved: boolean;
  } | null>(null);

  useEffect(() => {
    const onResize = () => setDockPos(prev => ({ ...prev, y: clampY(prev.y) }));
    window.addEventListener('resize', onResize);
    return () => window.removeEventListener('resize', onResize);
  }, []);

  const isCollapsed = mode !== 'open';
  const dockStyle = isCollapsed
    ? dragCoord
      ? { left: `${dragCoord.x}px`, top: `${dragCoord.y}px`, right: 'auto', bottom: 'auto' }
      : {
          top: `${dockPos.y}px`,
          bottom: 'auto',
          ...(dockPos.edge === 'left' ? { left: `${EDGE_MARGIN}px`, right: 'auto' } : { right: `${EDGE_MARGIN}px`, left: 'auto' }),
        }
    : dockPos.edge === 'left'
      ? { left: `${EDGE_MARGIN}px`, right: 'auto' }
      : undefined;

  const onFabPointerDown = (event: React.PointerEvent<HTMLButtonElement>) => {
    if (event.button !== 0) return;
    const rect = event.currentTarget.getBoundingClientRect();
    dragState.current = {
      pointerId: event.pointerId,
      startX: event.clientX,
      startY: event.clientY,
      originX: rect.left,
      originY: rect.top,
      moved: false,
    };
    event.currentTarget.setPointerCapture(event.pointerId);
  };

  const onFabPointerMove = (event: React.PointerEvent<HTMLButtonElement>) => {
    const state = dragState.current;
    if (!state || state.pointerId !== event.pointerId) return;
    const dx = event.clientX - state.startX;
    const dy = event.clientY - state.startY;
    if (!state.moved && Math.hypot(dx, dy) < 6) return;
    state.moved = true;
    const x = Math.max(EDGE_MARGIN, Math.min(window.innerWidth - FAB_SIZE - EDGE_MARGIN, state.originX + dx));
    const y = clampY(state.originY + dy);
    setDragCoord({ x, y });
  };

  const finishDrag = (event: React.PointerEvent<HTMLButtonElement>) => {
    const state = dragState.current;
    if (!state || state.pointerId !== event.pointerId) return;
    dragState.current = null;
    if (event.currentTarget.hasPointerCapture(event.pointerId)) {
      event.currentTarget.releasePointerCapture(event.pointerId);
    }
    if (state.moved) {
      const dx = event.clientX - state.startX;
      const dy = event.clientY - state.startY;
      const finalX = Math.max(EDGE_MARGIN, Math.min(window.innerWidth - FAB_SIZE - EDGE_MARGIN, state.originX + dx));
      const finalY = clampY(state.originY + dy);
      const edge: 'left' | 'right' = finalX + FAB_SIZE / 2 < window.innerWidth / 2 ? 'left' : 'right';
      const next: DockPos = { edge, y: finalY };
      setDockPos(next);
      setDragCoord(null);
      try { localStorage.setItem(STORAGE_KEY, JSON.stringify(next)); } catch { /* ignore */ }
    } else {
      setDragCoord(null);
      openChatWindow();
    }
  };

  if (isCollapsed) {
    return (
      <section
        className={`chat-dock chat-dock-${mode} chat-dock-fab${dragCoord ? ' is-dragging' : ''}`}
        style={dockStyle}
        aria-label="Mở cửa sổ tin nhắn"
      >
        <button
          type="button"
          className="chat-dock-fab-btn"
          title="Tin nhắn (kéo để di chuyển)"
          aria-label="Mở tin nhắn"
          aria-controls="floating-chat-content"
          aria-expanded={false}
          onPointerDown={onFabPointerDown}
          onPointerMove={onFabPointerMove}
          onPointerUp={finishDrag}
          onPointerCancel={finishDrag}
        >
          <DiscussMark size={24} />
          {unread && <span className="chat-notice-dot chat-fab-dot" aria-label="Có tin nhắn mới" />}
        </button>
        {mode === 'minimized' && (
          <div id="floating-chat-content" className="chat-dock-body" hidden>
            <ChatContent key={launch} floating active={false} target={target} onNavigate={minimize}
              onSelect={next => { if (useChatStore.getState().launch === launch) select(next); }} />
          </div>
        )}
      </section>
    );
  }

  return <section className={`chat-dock chat-dock-${mode}`} style={dockStyle} aria-label="Cửa sổ tin nhắn"
    onKeyDown={event => {
      if (event.key === 'Escape' && !event.defaultPrevented && mode === 'open') minimize();
    }}>
    <header className="chat-dock-header">
      <button type="button" className="chat-dock-title" onClick={() => mode === 'open' ? minimize() : openChatWindow()}
        aria-controls="floating-chat-content" aria-expanded={mode === 'open'}>
        <span className="chat-dock-brand"><DiscussMark size={18} /></span>
        <span className="chat-dock-name">Tin nhắn</span>
        {unread && <span className="chat-notice-dot" aria-label="Có tin nhắn mới" />}
      </button>
      <div className="chat-dock-actions">
        {mode === 'open' && <>
          <button type="button" className="chat-icon-button" data-tip="Thu nhỏ" aria-label="Thu nhỏ" onClick={minimize}><Minus size={18} /></button>
          <Link className="chat-icon-button" data-tip="Mở trang tin nhắn" aria-label="Mở trang tin nhắn"
            to={{ pathname: '/messages', search: new URLSearchParams(target).toString() }}><Maximize2 size={18} /></Link>
        </>}
        <button type="button" className="chat-icon-button" data-tip="Đóng chat" aria-label="Đóng chat" onClick={closeChatWindow}><X size={18} /></button>
      </div>
    </header>
    {mode === 'open' && connection === 'disconnected' &&
      <p className="chat-connection" role="status">Mất kết nối trực tiếp. Đang kết nối lại…</p>}
    <div id="floating-chat-content" className="chat-dock-body" hidden={mode !== 'open'}>
      <ChatContent key={launch} floating active={mode === 'open'} target={target} onNavigate={minimize}
        onSelect={next => { if (useChatStore.getState().launch === launch) select(next); }} />
    </div>
  </section>;
}
