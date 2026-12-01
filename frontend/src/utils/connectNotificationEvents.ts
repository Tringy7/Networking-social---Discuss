import { API_BASE_URL } from '../services/apiClient';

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
      let type: unknown;
      try {
        type = JSON.parse(data)?.type;
      } catch {
        return;
      }
      if (type === 'ready') {
        window.clearTimeout(handshake);
        ready = true;
      } else if (!ready || (type !== 'notification.created' && type !== 'notification.changed')) {
        return;
      }
      pending = true;
      scheduleSync();
    };
  };

  open();
  return {
    isReady: () => ready,
    close: () => {
      stopped = true;
      ready = false;
      window.clearTimeout(retry);
      window.clearTimeout(handshake);
      window.clearTimeout(batch);
      socket?.close();
    },
  };
}
