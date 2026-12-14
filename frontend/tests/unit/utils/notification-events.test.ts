import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

class FakeWebSocket {
  static CONNECTING = 0;
  static OPEN = 1;
  static CLOSING = 2;
  static CLOSED = 3;
  readyState = FakeWebSocket.OPEN;
  onmessage: ((event: { data: unknown }) => void) | null = null;
  onclose: (() => void) | null = null;
  sent: string[] = [];
  close = vi.fn(() => {
    this.readyState = FakeWebSocket.CLOSED;
    this.onclose?.();
  });

  constructor(readonly url: URL) {
    sockets.push(this);
  }

  send(payload: string) {
    this.sent.push(payload);
  }

  emit(payload: string) {
    this.onmessage?.({ data: payload });
  }
}

const sockets: FakeWebSocket[] = [];
let closeConnection: (() => void) | undefined;
let unsubscribeFeed: (() => void) | undefined;
let unsubscribeCommunity: (() => void) | undefined;

import {
  connectNotificationEvents,
  subscribeToCommunityRealtime,
  subscribeToHomeFeedRealtime,
} from '../../../src/utils/connectNotificationEvents';

describe('notification WebSocket events', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.stubGlobal('WebSocket', FakeWebSocket as unknown as typeof WebSocket);
    sockets.length = 0;
    unsubscribeFeed = undefined;
    unsubscribeCommunity = undefined;
  });

  afterEach(() => {
    closeConnection?.();
    unsubscribeCommunity?.();
    unsubscribeFeed?.();
    closeConnection = undefined;
    unsubscribeCommunity = undefined;
    unsubscribeFeed = undefined;
    vi.unstubAllGlobals();
    vi.useRealTimers();
  });

  it('subscribes once ready, syncs notification events in a batch, and emits post changes', async () => {
    const sync = vi.fn().mockResolvedValue(undefined);
    unsubscribeFeed = subscribeToHomeFeedRealtime();
    unsubscribeCommunity = subscribeToCommunityRealtime(' java ');
    const client = connectNotificationEvents(sync);
    closeConnection = client.close;
    const socket = sockets[0];

    expect(socket.url.toString()).toBe('ws://localhost:8080/notifications/events');
    expect(client.isReady()).toBe(false);
    socket.emit('{"type":"ready"}');
    expect(client.isReady()).toBe(true);
    expect(socket.sent.map(message => JSON.parse(message))).toEqual([
      { type: 'community.subscribe', communityName: 'java' },
      { type: 'feed.subscribe' },
    ]);

    const events: unknown[] = [];
    const listener = (event: Event) => events.push((event as CustomEvent).detail);
    window.addEventListener('discuss:realtime-content-change', listener);
    socket.emit('{"type":"notification.changed"}');
    socket.emit('{"type":"notification.created"}');
    socket.emit('{"type":"post.created","communityName":"java"}');
    socket.emit('{broken');
    await vi.advanceTimersByTimeAsync(150);

    expect(sync).toHaveBeenCalledTimes(1);
    expect(events).toEqual([
      { type: 'notification.created' },
      { type: 'post.created', communityName: 'java' },
    ]);
    window.removeEventListener('discuss:realtime-content-change', listener);

    client.close();
    expect(client.isReady()).toBe(false);
    expect(socket.close).toHaveBeenCalledTimes(1);
  });

  it('reconnects with backoff and restores active subscriptions after the ready handshake', async () => {
    unsubscribeCommunity = subscribeToCommunityRealtime('books');
    const client = connectNotificationEvents(vi.fn().mockResolvedValue(undefined));
    closeConnection = client.close;
    const first = sockets[0];
    first.emit('{"type":"ready"}');
    first.close();
    expect(client.isReady()).toBe(false);

    await vi.advanceTimersByTimeAsync(1250);
    expect(sockets).toHaveLength(2);
    sockets[1].emit('{"type":"ready"}');
    expect(sockets[1].sent.map(message => JSON.parse(message))).toEqual([
      { type: 'community.subscribe', communityName: 'books' },
    ]);
    client.close();
  });
});
