import { create } from 'zustand';
import type { NotificationType } from '../types';

export type NotificationGroup = 'community' | 'chat' | 'comments' | 'posts' | 'system';
type Preferences = Partial<Record<NotificationGroup, boolean>>;
type AccountPreferences = Record<string, Preferences>;
const storageKey = 'discuss:notification-groups';
const groups: Partial<Record<NotificationGroup, NotificationType[]>> = {
  community: ['COMMUNITY_JOIN_CONFIRMED', 'COMMUNITY_MEMBER_JOINED', 'COMMUNITY_JOIN_REQUEST_SENT',
    'COMMUNITY_JOIN_REQUEST_RECEIVED', 'COMMUNITY_JOIN_APPROVED', 'COMMUNITY_JOIN_REJECTED', 'COMMUNITY_LOCKED', 'COMMUNITY_UNLOCKED'],
  comments: ['POST_COMMENTED', 'COMMENT_REPLIED'],
  posts: ['COMMUNITY_POST_CREATED'],
  system: ['REPORT_SUBMITTED', 'REPORT_REVIEWED', 'REPORT_WARNING'],
};

function readPreferences(): AccountPreferences {
  try { return JSON.parse(localStorage.getItem(storageKey) ?? '{}') ?? {}; }
  catch { return {}; }
}

export const useNotificationPreferences = create<{
  accounts: AccountPreferences;
  setEnabled: (id: string, group: NotificationGroup, enabled: boolean) => void;
}>(set => ({
  accounts: readPreferences(),
  setEnabled: (id, group, enabled) => set(state => {
    const accounts = { ...state.accounts, [id]: { ...state.accounts[id], [group]: enabled } };
    try { localStorage.setItem(storageKey, JSON.stringify(accounts)); } catch { /* Keep the current tab preference. */ }
    return { accounts };
  }),
}));

export function excludedNotificationTypes(id: string | undefined): NotificationType[] {
  const preferences = id ? useNotificationPreferences.getState().accounts[id] : undefined;
  return (Object.keys(groups) as NotificationGroup[]).flatMap(group =>
    preferences?.[group] === false ? groups[group] ?? [] : []);
}
