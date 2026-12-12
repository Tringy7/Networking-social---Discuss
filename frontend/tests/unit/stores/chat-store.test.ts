import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import type { ChatEntry, ChatThread } from '../../../src/services/chatService';

const service = vi.hoisted(() => ({
  subscribe: vi.fn(), list: vi.fn(), getConversation: vi.fn(),
}));

vi.mock('../../../src/services/chatService', () => ({
  chatService: {
    subscribeToChatEvents: service.subscribe,
    listConversations: service.list,
    getConversation: service.getConversation,
  },
}));

class FakeWebSocket {
  static OPEN = 1;
  readyState = FakeWebSocket.OPEN;
  onmessage: ((event: { data: string }) => void) | null = null;
  onclose: (() => void) | null = null;
  sent: string[] = [];
  close = vi.fn(() => { this.readyState = 3; this.onclose?.(); });
  send = vi.fn((payload: string) => this.sent.push(payload));
  emit(event: unknown) { this.onmessage?.({ data: JSON.stringify(event) }); }
}

import { useChatStore } from '../../../src/store/useChatStore';

const thread = (id: number): ChatThread => ({ id, participants: [], unreadCount: 0 } as never);
const message = (clientId: number): ChatEntry => ({ id: 88, conversationId: 4, clientId, text: 'hello' } as never);

describe('useChatStore', () => {
  let socket: FakeWebSocket | undefined;
  let disconnect: (() => void) | undefined;

  beforeEach(() => {
    vi.clearAllMocks();
    vi.useFakeTimers();
    useChatStore.getState().clear();
    socket = undefined;
    disconnect = undefined;
    vi.stubGlobal('WebSocket', FakeWebSocket as unknown as typeof WebSocket);
    service.subscribe.mockImplementation(() => {
      socket = new FakeWebSocket();
      return socket;
    });
  });

  afterEach(() => {
    disconnect?.();
    vi.unstubAllGlobals();
    vi.useRealTimers();
  });

  it('tracks open, minimized, targeted, and closed floating chat states', () => {
    const store = useChatStore.getState();
    store.openWindow('bob');
    expect(useChatStore.getState()).toMatchObject({ window: 'open', target: { to: 'bob' }, launch: 1 });
    useChatStore.getState().minimizeWindow();
    useChatStore.getState().toggleWindow();
    expect(useChatStore.getState().window).toBe('open');
    useChatStore.getState().closeWindow();
    expect(useChatStore.getState()).toMatchObject({ window: 'closed', target: {}, launch: 2 });
  });

  it('rejects sends while disconnected and resolves a send acknowledgement for the matching conversation', async () => {
    await expect(useChatStore.getState().sendText(4, 'hello', 17)).rejects.toThrow('Chat đang mất kết nối');
    service.list.mockResolvedValue([]);
    disconnect = useChatStore.getState().connectChatSocket();
    socket!.emit({ type: 'ready' });
    expect(useChatStore.getState().connection).toBe('connected');

    const sent = useChatStore.getState().sendText(4, 'hello', 17, 5);
    expect(JSON.parse(socket!.sent[0])).toEqual({
      type: 'chat.send', conversationId: 4, message: { text: 'hello', clientId: 17, replyToId: 5 },
    });
    socket!.emit({ type: 'chat.send.result', conversationId: 4, clientId: 17, message: message(17) });
    await expect(sent).resolves.toMatchObject({ id: 88, clientId: 17 });
  });

  it('ignores a stale conversation refresh when a newer request finishes first', async () => {
    let finishOld!: (value: ChatThread[]) => void;
    service.list.mockReturnValueOnce(new Promise(resolve => { finishOld = resolve; }))
      .mockResolvedValueOnce([thread(2)]);

    const oldRequest = useChatStore.getState().refreshConversations();
    const newRequest = useChatStore.getState().refreshConversations();
    await newRequest;
    finishOld([thread(1)]);
    await oldRequest;

    expect(useChatStore.getState().threads).toEqual([thread(2)]);
  });

  it('refreshes the affected conversation when a new-message socket event arrives', async () => {
    service.list.mockResolvedValue([]);
    service.getConversation.mockResolvedValue(thread(4));
    disconnect = useChatStore.getState().connectChatSocket();
    socket!.emit({ type: 'ready' });
    await vi.advanceTimersByTimeAsync(150);

    socket!.emit({ type: 'chat-message', conversationId: 4 });
    await vi.advanceTimersByTimeAsync(150);

    expect(service.getConversation).toHaveBeenCalledWith(4);
    expect(useChatStore.getState().threads).toEqual([thread(4)]);
    expect(useChatStore.getState().update.id).toBe(4);
    expect(useChatStore.getState().update.sequence).toBeGreaterThan(0);
  });

  it('cleans up the socket and pending send when the chat view disconnects', async () => {
    service.list.mockResolvedValue([]);
    disconnect = useChatStore.getState().connectChatSocket();
    socket!.emit({ type: 'ready' });
    const pending = useChatStore.getState().sendText(4, 'wait', 99);

    disconnect();
    await expect(pending).rejects.toThrow('Mất kết nối chat');
    expect(socket!.close).toHaveBeenCalledTimes(1);
  });
});
