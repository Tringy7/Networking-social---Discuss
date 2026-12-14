import { beforeEach, describe, expect, it, vi } from 'vitest';
import type { NotificationItem } from '../../../src/types';

const services = vi.hoisted(() => ({
  getCount: vi.fn(), getPage: vi.fn(), markOne: vi.fn(), markAll: vi.fn(), deleteRead: vi.fn(),
}));
const sound = vi.hoisted(() => ({ play: vi.fn() }));

vi.mock('../../../src/services', () => ({
  notificationService: {
    getUnreadNotificationCount: services.getCount,
    getNotifications: services.getPage,
    markNotificationAsRead: services.markOne,
    markAllNotificationsAsRead: services.markAll,
    deleteReadNotifications: services.deleteRead,
  },
  authService: {}, userService: {}, postService: {}, commentService: {},
}));
vi.mock('../../../src/utils/notificationSound', () => ({ playNotificationSound: sound.play }));

import { useNotificationStore, notificationSyncKey } from '../../../src/store/useNotificationStore';
import { useAuthStore } from '../../../src/store/useAuthStore';
import { useNotificationPreferences } from '../../../src/store/useNotificationPreferences';

const item = (id: string, isRead = false): NotificationItem => ({
  id, type: 'POST_COMMENTED', actor: null, message: `item ${id}`, targetUrl: '/', isRead,
  createdAt: '2026-01-01T00:00:00Z',
});
const page = (content: NotificationItem[], pageNumber: number, last: boolean) => ({
  content, page: pageNumber, size: 20, totalElements: content.length, totalPages: last ? 1 : 2,
  first: pageNumber === 0, last, empty: !content.length,
});

describe('useNotificationStore', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    useNotificationStore.getState().clear();
    useNotificationPreferences.setState({ accounts: {} });
    useAuthStore.setState({ user: { id: 'user-1' } as never });
  });

  it('hydrates notification pages, filters excluded categories, and deduplicates IDs', async () => {
    useNotificationPreferences.getState().setEnabled('user-1', 'posts', false);
    services.getCount.mockResolvedValue({ unreadCount: 2, totalCount: 3, latestId: 3, lastReadAt: null });
    services.getPage.mockResolvedValueOnce(page([item('1'), item('2', true)], 0, false));

    await useNotificationStore.getState().hydrate();

    const excluded = services.getPage.mock.calls[0][2] as string[];
    expect(excluded).toContain('COMMUNITY_POST_CREATED');
    expect(useNotificationStore.getState()).toMatchObject({ notifications: [item('1'), item('2', true)], unreadCount: 2, page: 0, hasMore: true });

    services.getPage.mockResolvedValueOnce(page([item('2', true), item('3')], 1, true));
    await useNotificationStore.getState().loadMore();
    expect(useNotificationStore.getState().notifications.map(notification => notification.id)).toEqual(['1', '2', '3']);
    expect(useNotificationStore.getState()).toMatchObject({ page: 1, hasMore: false });
  });

  it('ignores an in-flight hydration after the session is cleared', async () => {
    let finish!: (value: ReturnType<typeof page>) => void;
    services.getCount.mockResolvedValue({ unreadCount: 9, totalCount: 9, latestId: 9, lastReadAt: null });
    services.getPage.mockReturnValue(new Promise(resolve => { finish = resolve; }));

    const pending = useNotificationStore.getState().hydrate();
    useNotificationStore.getState().clear();
    finish(page([item('9')], 0, true));
    await pending;

    expect(useNotificationStore.getState()).toMatchObject({ notifications: [], unreadCount: 0, page: 0 });
  });

  it('marks one notification read, adjusts unread count, and notifies other tabs', async () => {
    useNotificationStore.setState({ notifications: [item('1'), item('2', true)], unreadCount: 1 });
    services.markOne.mockResolvedValue(undefined);
    services.getCount.mockResolvedValue({ unreadCount: 0, totalCount: 2, latestId: 2, lastReadAt: null });
    services.getPage.mockResolvedValue(page([item('1', true), item('2', true)], 0, true));

    await useNotificationStore.getState().markRead('1');
    await vi.waitFor(() => expect(useNotificationStore.getState().notifications.every(notification => notification.isRead)).toBe(true));

    expect(useNotificationStore.getState().unreadCount).toBe(0);
    expect(localStorage.getItem(notificationSyncKey)).toContain('user-1');
  });

  it('marks all read and removes read entries through the service actions', async () => {
    useNotificationStore.setState({ notifications: [item('1'), item('2', true)], unreadCount: 1 });
    services.markAll.mockResolvedValue(undefined);
    services.deleteRead.mockResolvedValue(undefined);
    services.getCount.mockResolvedValue({ unreadCount: 0, totalCount: 1, latestId: 2, lastReadAt: null });
    services.getPage.mockResolvedValue(page([item('1', true)], 0, true));

    await useNotificationStore.getState().markAllRead();
    await vi.waitFor(() => expect(services.getCount).toHaveBeenCalled());
    expect(useNotificationStore.getState().unreadCount).toBe(0);
    await useNotificationStore.getState().deleteReadNotifications();
    await vi.waitFor(() => expect(services.deleteRead).toHaveBeenCalledTimes(1));
    expect(useNotificationStore.getState().notifications).toEqual([]);
  });
});
