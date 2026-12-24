import { API_BASE_URL } from '../services/apiClient';
import type { CommentMutationResponse } from '../services';
import type { Post } from '../types';

export type PostRealtimeEvent =
  | { type: 'post.voted'; postId: string; communityName?: string; voteScore: number }
  | { type: 'post.updated'; postId: string; communityName?: string; post: Post }
  | { type: 'post.pinned'; postId: string; communityName?: string; pinned: boolean }
  | { type: 'post.deleted'; postId: string; communityName?: string }
  | { type: 'post.restored'; postId: string; communityName?: string; post: Post }
  | { type: 'comment.created'; postId: string; communityName?: string; commentCount: number; comment: CommentMutationResponse }
  | { type: 'comment.updated'; postId: string; communityName?: string; commentCount: number; comment: CommentMutationResponse }
  | { type: 'comment.voted'; postId: string; communityName?: string; commentId: string; voteScore: number }
  | { type: 'comment.deleted'; postId: string; communityName?: string; commentId: string; commentCount: number };

const REALTIME_POST_EVENT_TYPES = new Set<string>([
  'post.voted',
  'post.updated',
  'post.pinned',
  'post.deleted',
  'post.restored',
  'comment.created',
  'comment.updated',
  'comment.voted',
  'comment.deleted',
]);

const communitySubscriptions = new Map<string, number>();
const postSubscriptions = new Map<string, number>();
const activeSenders = new Set<(payload: Record<string, string>) => void>();
const postEventListeners = new Set<(event: PostRealtimeEvent) => void>();
let homeFeedSubscribers = 0;

export function addPostRealtimeListener(listener: (event: PostRealtimeEvent) => void) {
  postEventListeners.add(listener);
  return () => {
    postEventListeners.delete(listener);
  };
}

export function subscribeToHomeFeedRealtime() {
  homeFeedSubscribers++;
  if (homeFeedSubscribers === 1) activeSenders.forEach(send => send({ type: 'feed.subscribe' }));
  return () => {
    homeFeedSubscribers = Math.max(0, homeFeedSubscribers - 1);
    if (homeFeedSubscribers === 0) activeSenders.forEach(send => send({ type: 'feed.unsubscribe' }));
  };
}

export function subscribeToCommunityRealtime(communityName: string) {
  const name = communityName.trim();
  if (!name) return () => {};
  const count = (communitySubscriptions.get(name) ?? 0) + 1;
  communitySubscriptions.set(name, count);
  if (count === 1) activeSenders.forEach(send => send({ type: 'community.subscribe', communityName: name }));
  return () => {
    const next = (communitySubscriptions.get(name) ?? 0) - 1;
    if (next <= 0) {
      communitySubscriptions.delete(name);
      activeSenders.forEach(send => send({ type: 'community.unsubscribe', communityName: name }));
    } else {
      communitySubscriptions.set(name, next);
    }
  };
}

export function subscribeToPostRealtime(postId: string) {
  const id = postId.trim();
  if (!id) return () => {};
  const count = (postSubscriptions.get(id) ?? 0) + 1;
  postSubscriptions.set(id, count);
  if (count === 1) activeSenders.forEach(send => send({ type: 'post.subscribe', postId: id }));
  return () => {
    const next = (postSubscriptions.get(id) ?? 0) - 1;
    if (next <= 0) {
      postSubscriptions.delete(id);
      activeSenders.forEach(send => send({ type: 'post.unsubscribe', postId: id }));
    } else {
      postSubscriptions.set(id, next);
    }
  };
}

export function connectNotificationEvents(sync: () => Promise<void>) {
  if (typeof WebSocket === 'undefined') return { isReady: () => false, close: () => {} };

  let socket: WebSocket | undefined;
  let retry: number | undefined;
  let handshake: number | undefined;
  let batch: number | undefined;
  let delay = 1000;
  let stopped = false;
  let ready = false;
  let pending = false;
  let syncing = false;
  const sendCommand = (payload: Record<string, string>) => {
    if (socket?.readyState === WebSocket.OPEN && ready) {
      socket.send(JSON.stringify(payload));
    }
  };
  activeSenders.add(sendCommand);

  const scheduleSync = () => {
    if (stopped || !ready || syncing || !pending || batch !== undefined) return;
    batch = window.setTimeout(async () => {
      batch = undefined;
      pending = false;
      syncing = true;
      const connection = socket;
      try {
        await sync();
      } catch {
        // Reconnect and retry REST if the event could not be reflected in the store.
        if (!stopped && socket === connection) connection?.close();
      } finally {
        syncing = false;
        scheduleSync();
      }
    }, 150);
  };

  const reconnect = () => {
    if (stopped) return;
    ready = false;
    window.clearTimeout(handshake);
    window.clearTimeout(batch);
    batch = undefined;
    retry = window.setTimeout(open, delay + Math.random() * 250);
    delay = Math.min(delay * 2, 30_000);
  };

  const open = () => {
    if (stopped) return;
    let connection: WebSocket;
    try {
      const url = new URL(API_BASE_URL.replace(/\/$/, '') + '/notifications/events', window.location.href);
      url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';
      connection = new WebSocket(url);
    } catch {
      reconnect();
      return;
    }
    socket = connection;
    handshake = window.setTimeout(() => connection.close(), 10_000);
    connection.onclose = () => {
      if (socket === connection) reconnect();
    };
    connection.onmessage = ({ data }) => {
      if (stopped || socket !== connection || typeof data !== 'string') return;
      let parsed: Record<string, unknown>;
      try {
        parsed = JSON.parse(data) as Record<string, unknown>;
      } catch {
        return;
      }
      const type = typeof parsed?.type === 'string' ? parsed.type : '';
      if (type === 'ready') {
        window.clearTimeout(handshake);
        delay = 1000;
        ready = true;
        communitySubscriptions.forEach((_, name) => sendCommand({ type: 'community.subscribe', communityName: name }));
        postSubscriptions.forEach((_, id) => sendCommand({ type: 'post.subscribe', postId: id }));
        if (homeFeedSubscribers > 0) sendCommand({ type: 'feed.subscribe' });
        return;
      }
      if (!ready) return;

      if (type === 'session.revoked') {
        console.log('[AUTH] Nhận session.revoked qua WebSocket -> bắt đầu gọi /auth/logout');
        stopped = true;
        connection.close();
        fetch(API_BASE_URL.replace(/\/$/, '') + '/auth/logout', {
          method: 'POST',
          credentials: 'include',
        })
          .then((res) => {
            console.log('[AUTH] Đã chạy vào /auth/logout thành công, status =', res.status);
          })
          .catch((err) => {
            console.error('[AUTH] Gọi /auth/logout bị lỗi:', err);
          })
          .finally(() => {
            window.dispatchEvent(new CustomEvent('auth:expired', {
              detail: new Error('Phiên đăng nhập này đã bị đăng xuất từ thiết bị khác.'),
            }));
            if (window.location.pathname !== '/login') {
              window.location.replace('/login');
            }
          });
        return;
      }

      if (type === 'notification.created') {
        window.dispatchEvent(new CustomEvent('discuss:realtime-content-change', { detail: { type } }));
        pending = true;
        scheduleSync();
        return;
      }
      if (type === 'notification.changed') {
        pending = true;
        scheduleSync();
        return;
      }
      if (type === 'post.created') {
        window.dispatchEvent(new CustomEvent('discuss:realtime-content-change', {
          detail: { type, communityName: parsed.communityName },
        }));
        return;
      }
      if (REALTIME_POST_EVENT_TYPES.has(type)) {
        const event = parsed as unknown as PostRealtimeEvent;
        postEventListeners.forEach(listener => listener(event));
        window.dispatchEvent(new CustomEvent('discuss:realtime-post-event', { detail: event }));
      }
    };
  };

  open();
  return {
    isReady: () => ready,
    close: () => {
      stopped = true;
      ready = false;
      activeSenders.delete(sendCommand);
      window.clearTimeout(retry);
      window.clearTimeout(handshake);
      window.clearTimeout(batch);
      socket?.close();
    },
  };
}
