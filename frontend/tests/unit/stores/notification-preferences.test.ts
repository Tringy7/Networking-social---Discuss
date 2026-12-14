import { beforeEach, expect, test, vi } from 'vitest';
import { excludedNotificationTypes, useNotificationPreferences } from '../../../src/store/useNotificationPreferences';

beforeEach(() => {
  localStorage.clear();
  useNotificationPreferences.setState({ accounts: {} });
});
test('defaults to enabled and isolates preferences between accounts', () => {
  expect(excludedNotificationTypes(undefined)).toEqual([]);
  useNotificationPreferences.getState().setEnabled('alice', 'comments', false);
  expect(excludedNotificationTypes('alice')).toEqual(['POST_COMMENTED', 'COMMENT_REPLIED']);
  expect(excludedNotificationTypes('bob')).toEqual([]);
  expect(JSON.parse(localStorage.getItem('discuss:notification-groups')!)).toEqual({ alice: { comments: false } });
  useNotificationPreferences.getState().setEnabled('alice', 'comments', true);
  expect(excludedNotificationTypes('alice')).toEqual([]);
});
test('retains the current tab preference if storage cannot be written', () => {
  vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => { throw new Error('quota'); });
  useNotificationPreferences.getState().setEnabled('alice', 'community', false);
  expect(excludedNotificationTypes('alice')).toContain('COMMUNITY_LOCKED');
});
