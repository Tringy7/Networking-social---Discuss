import { create } from 'zustand';
import { chatService, type ChatEntry, type ChatThread } from '../services/chatService';

export const useChatStore = create<{
  threads: ChatThread[];
  window: 'closed' | 'open' | 'minimized';
  target: Record<string, string>;
  launch: number;
  connection: 'connecting' | 'connected' | 'disconnected';
  openWindow: (peer?: string) => void;
  toggleWindow: () => void;
  minimizeWindow: () => void;
  closeWindow: () => void;
  selectTarget: (target: Record<string, string>) => void;
  update: { sequence: number; id: number; latestOnly: boolean };
  connectChatSocket: () => () => void;
  sendText: (id: number, text: string, clientId: number, replyToId?: number) => Promise<ChatEntry>;
  refreshConversations: () => Promise<void>;
  clear: () => void;
}>((set, get) => {
  let revision = 0;
  let fullRefresh: Promise<void> | undefined;
  let socket: WebSocket | undefined;
  const pendingSends = new Map<number, {
    socket: WebSocket;
    conversationId: number;
    finish: (message?: ChatEntry, error?: string) => void;
  }>();
  const rejectSends = (stream: WebSocket) => {
    for (const pending of pendingSends.values()) {
      if (pending.socket === stream) pending.finish(undefined, 'Mất kết nối chat. Bạn có thể thử gửi lại.');
    }
  };
  return {
    threads: [],
    window: 'closed',
    target: {},
    launch: 0,
    connection: 'connecting',
    openWindow: peer => set(state => ({ window: 'open', target: peer ? { to: peer } : state.target, launch: state.launch + (peer ? 1 : 0) })),
    toggleWindow: () => set(state => ({ window: state.window === 'open' ? 'minimized' : 'open' })),
    minimizeWindow: () => set({ window: 'minimized' }),
    closeWindow: () => set(state => ({ window: 'closed', target: {}, launch: state.launch + 1 })),
    selectTarget: target => set({ target }),
    update: { sequence: 0, id: 0, latestOnly: false },
    sendText: (id, text, clientId, replyToId) => {
      const stream = socket;
      if (!stream || stream.readyState !== WebSocket.OPEN || get().connection !== 'connected') {
        return Promise.reject(new Error('Chat đang mất kết nối. Vui lòng thử lại khi đã kết nối.'));
      }
      if (pendingSends.has(clientId)) {
        return Promise.reject(new Error('Tin nhắn đang được gửi.'));
      }
      return new Promise<ChatEntry>((resolve, reject) => {
        const finish = (message?: ChatEntry, error?: string) => {
          window.clearTimeout(timeout);
          pendingSends.delete(clientId);
          if (message) resolve(message);
          else reject(new Error(error || 'Không thể gửi tin nhắn.'));
        };
        const timeout = window.setTimeout(() => finish(undefined, 'Chưa nhận được xác nhận. Bạn có thể thử gửi lại.'), 10_000);
        pendingSends.set(clientId, { socket: stream, conversationId: id, finish });
        try {
          stream.send(JSON.stringify({ type: 'chat.send', conversationId: id, message: { text, clientId, replyToId } }));
        } catch {
          finish(undefined, 'Mất kết nối chat. Bạn có thể thử gửi lại.');
        }
      });
    },
    connectChatSocket: () => {
      let stream: WebSocket;
      let timer: number | undefined;
      let delay = 1000;
      let syncTimer: number | undefined;
      const pendingIds = new Set<number>();
      const pendingHistory = new Set<number>();
      let latestOnly = true;
      let refreshing = false;
      let active = true;
      const { refreshConversations } = get();
      const scheduleSync = () => {
        if (!active || refreshing || syncTimer !== undefined || pendingIds.size === 0) return;
        syncTimer = window.setTimeout(async () => {
          syncTimer = undefined;
          const ids = [...pendingIds];
          pendingIds.clear();
          const historyIds = [...pendingHistory];
          const newestOnly = latestOnly;
          pendingHistory.clear();
          latestOnly = true;
          refreshing = true;
          if (historyIds.length) {
            const id = historyIds.length === 1 ? historyIds[0] : 0;
            set(state => ({ update: { sequence: state.update.sequence + 1, id, latestOnly: newestOnly } }));
          }
          try {
            if (ids.includes(0)) {
              await refreshConversations();
            } else {
              await fullRefresh?.catch(() => {});
              if (!active) return;
              const request = revision;
              const refreshThread = async (id: number) => {
                const thread = await chatService.getConversation(id).catch(error => {
                  if (!active || request !== revision) throw error;
                  return chatService.getConversation(id);
                });
                if (active && request === revision) {
                  set(state => ({
                    threads: [...state.threads.filter(item => item.id !== id), thread]
                      .sort((a, b) => Number(b.pinned) - Number(a.pinned) || b.id - a.id),
                  }));
                }
              };
              await Promise.allSettled(ids.map(refreshThread));
            }
          } catch {
            // A later event or reconnect will reconcile the chat list.
          } finally {
            refreshing = false;
            scheduleSync();
          }
        }, 150);
      };
      const queueConversationSync = (id: number, kind: 'history' | 'message' | 'read' = 'history') => {
        pendingIds.add(id);
        if (kind !== 'read') pendingHistory.add(id);
        if (kind === 'history') latestOnly = false;
        scheduleSync();
      };
      const openChatSocket = () => {
        stream = socket = chatService.subscribeToChatEvents();
        const connection = stream;
        stream.onmessage = ({ data }) => {
          if (!active || typeof data !== 'string') return;
          let event;
          try {
            event = JSON.parse(data);
          } catch {
            return;
          }
          if (!event) return;
          if (event.type === 'ready') {
            delay = 1000;
            set({ connection: 'connected' });
            queueConversationSync(0);
            return;
          }
          const id = event.conversationId;
          if (!Number.isSafeInteger(id) || id < 0) return;
          if (event.type === 'chat.send.result') {
            const pending = pendingSends.get(event.clientId);
            if (pending?.socket === connection && pending.conversationId === id) {
              pending.finish(event.message, event.error);
            }
            return;
          }
          if (event.type === 'chat') queueConversationSync(id);
          if (event.type === 'chat-message') queueConversationSync(id, 'message');
          if (event.type === 'chat-read') queueConversationSync(id, 'read');
        };
        stream.onclose = () => {
          rejectSends(connection);
          if (socket === connection) socket = undefined;
          if (!active || timer !== undefined) return;
          set({ connection: 'disconnected' });
          timer = window.setTimeout(async () => {
            delay = Math.min(delay * 2, 30_000);
            try {
              // The authenticated REST request can refresh expired cookies before reconnecting.
              await refreshConversations();
            } catch {
              // The stream will retry after backoff if connectivity is still unavailable.
            } finally {
              timer = undefined;
              if (active) openChatSocket();
            }
          }, delay);
        };
      };
      openChatSocket();
      void refreshConversations().catch(() => {});
      return () => {
        active = false;
        window.clearTimeout(timer);
        window.clearTimeout(syncTimer);
        rejectSends(stream);
        if (socket === stream) socket = undefined;
        stream.close();
      };
    },
    refreshConversations: () => {
      const request = ++revision;
      const loading = chatService.listConversations().then(threads => {
        if (request === revision) set({ threads });
      }).finally(() => {
        if (fullRefresh === loading) fullRefresh = undefined;
      });
      fullRefresh = loading;
      return loading;
    },
    clear: () => {
      revision++;
      fullRefresh = undefined;
      set({ threads: [], window: 'closed', target: {}, connection: 'connecting', update: { sequence: 0, id: 0, latestOnly: false } });
    },
  };
});
