import { create } from 'zustand';
import { NotificationItem } from '../types';
import { notificationService } from '../services';
import { useAuthStore } from './useAuthStore';
import { excludedNotificationTypes } from './useNotificationPreferences';
import { playNotificationSound } from '../utils/notificationSound';

interface NotificationState {
  notifications: NotificationItem[];
  unreadCount: number;
  page: number;
  hasMore: boolean;
  hydrate: () => Promise<void>;
  syncUnreadCount: (fresh?: boolean) => Promise<void>;
  loadMore: () => Promise<void>;
  clear: () => void;
  markRead: (id: string) => Promise<void>;
  markAllRead: () => Promise<void>;
  deleteReadNotifications: () => Promise<void>;
  deleteNotification: (id: string) => Promise<void>;
}

let sessionRevision = 0;
let queue: Promise<void> = Promise.resolve();
let syncing: Promise<void> | undefined;
let polling: Promise<void> | undefined;
let listSignature: string | undefined;
let latestSeenId: number | undefined;
const signatureOf = ({ unreadCount, totalCount, latestId, lastReadAt }: Awaited<ReturnType<typeof notificationService.getUnreadNotificationCount>>) =>
  JSON.stringify([unreadCount, totalCount, latestId, lastReadAt]);
const currentUserId = () => useAuthStore.getState().user?.id;
export const notificationSyncKey = 'discuss:notifications-changed';

function enqueue(task: (isCurrent: () => boolean) => Promise<void>) {
  const userId = currentUserId();
  const revision = sessionRevision;
  const isCurrent = () => !!userId && userId === currentUserId() && revision === sessionRevision;
  const result = queue.then(async () => {
    if (isCurrent()) await task(isCurrent);
  });
  queue = result.catch(() => {});
  return result;
}

function notifyOtherTabs() {
  try {
    localStorage.setItem(notificationSyncKey, JSON.stringify({
      userId: currentUserId(), change: window.crypto?.randomUUID?.() ?? Math.random(),
    }));
  } catch {
    // Polling also reconciles tabs when browser storage is unavailable.
  }
}

export const useNotificationStore = create<NotificationState>((set, get) => ({
  notifications: [],
  unreadCount: 0,
  page: 0,
  hasMore: false,

  hydrate: () => {
    if (syncing) return syncing;
    const refreshRequest = enqueue(async (isCurrent) => {
      const count = await notificationService.getUnreadNotificationCount(excludedNotificationTypes(currentUserId()));
      const pages = await Promise.all(Array.from({ length: get().page + 1 }, (_, page) =>
        notificationService.getNotifications(page, false, excludedNotificationTypes(currentUserId()))));
      if (!isCurrent()) return;
      listSignature = signatureOf(count);
      const lastPage = pages.findIndex(page => page.last);
      const page = lastPage === -1 ? pages.length - 1 : lastPage;
      const items = pages.slice(0, page + 1).flatMap(result => result.content);
      const previouslySeen = latestSeenId;
      if (previouslySeen !== undefined && items.some(item => !item.isRead && Number(item.id) > previouslySeen)) {
        playNotificationSound();
      }
      latestSeenId = Math.max(latestSeenId ?? 0, count.latestId ?? 0, ...pages[0].content.map(item => Number(item.id)));
      set({
        notifications: [...new Map(items.map(item => [item.id, item])).values()],
        unreadCount: count.unreadCount,
        page,
        hasMore: !pages[page].last,
      });
    });
    syncing = refreshRequest.finally(() => {
      if (syncing === pending) syncing = undefined;
    });
    const pending = syncing;
    return pending;
  },

  syncUnreadCount: (fresh = false) => {
    const revision = sessionRevision;
    const inFlight = syncing ?? polling;
    if (inFlight) {
      if (!fresh) return inFlight;
      return inFlight.catch(() => {}).then(() => {
        if (revision === sessionRevision) return get().syncUnreadCount(true);
      });
    }
    let changed = false;
    const check = enqueue(async (isCurrent) => {
      const summary = await notificationService.getUnreadNotificationCount(excludedNotificationTypes(currentUserId()));
      changed = isCurrent() && signatureOf(summary) !== listSignature;
    });
    const pending = check.then(async () => {
      if (changed && revision === sessionRevision) await get().hydrate();
    }).finally(() => {
      if (polling === pending) polling = undefined;
    });
    polling = pending;
    return pending;
  },

  loadMore: () => enqueue(async (isCurrent) => {
    if (!get().hasMore) return;
    const page = get().page + 1;
    const result = await notificationService.getNotifications(page, false, excludedNotificationTypes(currentUserId()));
    if (isCurrent()) {
      set(state => ({
        notifications: [...new Map([...state.notifications, ...result.content].map(item => [item.id, item])).values()],
        page, hasMore: !result.last,
      }));
    }
  }),

  clear: () => {
    sessionRevision++;
    syncing = undefined;
    polling = undefined;
    listSignature = undefined;
    latestSeenId = undefined;
    queue = Promise.resolve();
    set({ notifications: [], unreadCount: 0, page: 0, hasMore: false });
  },

  markRead: async (id) => {
    await enqueue(async (isCurrent) => {
      await notificationService.markNotificationAsRead(id);
      if (!isCurrent()) return;
      set(state => ({
        notifications: state.notifications.map(item => item.id === id ? { ...item, isRead: true } : item),
        unreadCount: Math.max(0, state.unreadCount - Number(state.notifications.some(item => item.id === id && !item.isRead))),
      }));
      notifyOtherTabs();
    });
    void get().hydrate().catch(() => {});
  },

  markAllRead: async () => {
    await enqueue(async (isCurrent) => {
      await notificationService.markAllNotificationsAsRead();
      if (!isCurrent()) return;
      set(state => ({
        notifications: state.notifications.map(item => ({ ...item, isRead: true })),
        unreadCount: 0,
      }));
      notifyOtherTabs();
    });
    void get().hydrate().catch(() => {});
  },

  deleteReadNotifications: async () => {
    await enqueue(async (isCurrent) => {
      await notificationService.deleteReadNotifications();
      if (!isCurrent()) return;
      set(state => ({
        notifications: state.notifications.filter(item => !item.isRead),
        page: 0,
        hasMore: false,
      }));
      notifyOtherTabs();
    });
    void get().hydrate().catch(() => {});
  },

  deleteNotification: async (id) => {
    await enqueue(async (isCurrent) => {
      await notificationService.deleteNotification(id);
      if (!isCurrent()) return;
      set(state => ({
        notifications: state.notifications.filter(item => item.id !== id),
        unreadCount: Math.max(0, state.unreadCount - Number(state.notifications.some(item => item.id === id && !item.isRead))),
      }));
      notifyOtherTabs();
    });
    void get().hydrate().catch(() => {});
  },
}));
