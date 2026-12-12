import { API_BASE_URL } from '../services/apiClient';

const communitySubscriptions = new Set<string>();
const activeSenders = new Set<(type: string, communityName: string) => void>();
let homeFeedSubscribers = 0;

export function subscribeToHomeFeedRealtime() {
  homeFeedSubscribers++;
  if (homeFeedSubscribers === 1) activeSenders.forEach(send => send('feed.subscribe', ''));
  return () => {
    homeFeedSubscribers = Math.max(0, homeFeedSubscribers - 1);
    if (homeFeedSubscribers === 0) activeSenders.forEach(send => send('feed.unsubscribe', ''));
  };
}

export function subscribeToCommunityRealtime(communityName: string) {
  const name = communityName.trim();
  if (!name) return () => {};
  communitySubscriptions.add(name);
  activeSenders.forEach(send => send('community.subscribe', name));
  return () => {
    communitySubscriptions.delete(name);
    activeSenders.forEach(send => send('community.unsubscribe', name));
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
  const sendCommunityCommand = (type: string, communityName: string) => {
    if (socket?.readyState === WebSocket.OPEN && ready) {
      socket.send(JSON.stringify(communityName ? { type, communityName } : { type }));
    }
  };
  activeSenders.add(sendCommunityCommand);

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
      let parsed: { type?: unknown; communityName?: unknown };
      try {
        parsed = JSON.parse(data);
      } catch {
        return;
      }
      const type = parsed?.type;
      if (type === 'ready') {
        window.clearTimeout(handshake);
        ready = true;
        communitySubscriptions.forEach(name => sendCommunityCommand('community.subscribe', name));
        if (homeFeedSubscribers > 0) sendCommunityCommand('feed.subscribe', '');
      } else if (!ready || (type !== 'notification.created' && type !== 'notification.changed')) {
        if (!ready || type !== 'post.created') return;
      }
      if (type === 'notification.created') {
        window.dispatchEvent(new CustomEvent('discuss:realtime-content-change', { detail: { type } }));
      } else if (type === 'post.created') {
        window.dispatchEvent(new CustomEvent('discuss:realtime-content-change', {
          detail: { type, communityName: parsed?.communityName },
        }));
      }
      if (type === 'notification.created' || type === 'notification.changed') {
        pending = true;
        scheduleSync();
      }
    };
  };

  open();
  return {
    isReady: () => ready,
    close: () => {
      stopped = true;
      ready = false;
      activeSenders.delete(sendCommunityCommand);
      window.clearTimeout(retry);
      window.clearTimeout(handshake);
      window.clearTimeout(batch);
      socket?.close();
    },
  };
}
