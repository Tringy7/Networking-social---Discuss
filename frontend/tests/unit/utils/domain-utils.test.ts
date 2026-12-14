import { describe, expect, it, vi } from 'vitest';
import { getApiFieldErrors } from '../../../src/utils/apiFieldErrors';
import { communityCategoryPresentation } from '../../../src/utils/communityCategoryPresentation';
import { canEditCommunityMedia, isCommunityOwner } from '../../../src/utils/communityMedia';
import { formatDate, formatNumber, formatTimeAgo, truncateText } from '../../../src/utils/formatters.js';

describe('API field errors', () => {
  it('translates only string-valued field errors and rejects malformed containers', () => {
    expect(getApiFieldErrors({ errors: { username: 'must not be blank', count: 3, email: null } }))
      .toEqual({ username: 'Không được để trống.' });
    expect(getApiFieldErrors(null)).toEqual({});
    expect(getApiFieldErrors({ errors: ['invalid'] })).toEqual({});
    expect(getApiFieldErrors({ message: 'invalid' })).toEqual({});
  });
});

describe('community owner and media permissions', () => {
  const user = { id: '12', username: 'alice' } as never;

  it('requires an authenticated user and supports username, numeric ID, and role ownership', () => {
    expect(isCommunityOwner({ ownerUsername: 'alice' } as never, user, true)).toBe(true);
    expect(isCommunityOwner({ ownerUsername: 'bob', ownerId: 12 } as never, user, true)).toBe(false);
    expect(isCommunityOwner({ ownerId: 12 } as never, user, true)).toBe(true);
    expect(isCommunityOwner({ currentUserRole: 'OWNER' } as never, user, true)).toBe(true);
    expect(isCommunityOwner({ ownerUsername: 'alice' } as never, user, false)).toBe(false);
    expect(isCommunityOwner({ ownerUsername: 'alice' } as never, null, true)).toBe(false);
  });

  it('allows moderators to edit media but denies non-members and signed-out visitors', () => {
    expect(canEditCommunityMedia({ currentUserRole: 'MODERATOR' } as never, user, true)).toBe(true);
    expect(canEditCommunityMedia({ currentUserRole: 'MEMBER' } as never, user, true)).toBe(false);
    expect(canEditCommunityMedia({ currentUserRole: 'OWNER' } as never, user, false)).toBe(false);
  });
});

describe('community category presentation', () => {
  it.each([
    ['  CÔNG NGHỆ ', 'teal'],
    ['Lập trình web', 'blue'],
    ['Sức khỏe', 'green'],
    ['Sưu tầm', 'pink'],
  ])('matches localized category %s', (name, tone) => {
    expect(communityCategoryPresentation(name).tone).toBe(tone);
  });

  it('uses the fallback for absent and unknown names', () => {
    expect(communityCategoryPresentation(undefined).tone).toBe('teal');
    expect(communityCategoryPresentation('unknown topic').tone).toBe('teal');
  });
});

describe('display formatters', () => {
  it('formats numbers, dates, relative times, and truncated text at boundaries', () => {
    vi.setSystemTime(new Date('2026-12-12T00:00:00Z'));
    expect(formatNumber(null)).toBe('0');
    expect(formatNumber(999)).toBe('999');
    expect(formatNumber(1500)).toBe('1.5k');
    expect(formatNumber(2_000_000)).toBe('2M');
    expect(formatTimeAgo('2026-12-11T00:00:00Z')).toBe('1 ngày trước');
    expect(formatTimeAgo('2026-12-12T00:00:00Z')).toBe('vừa xong');
    expect(formatTimeAgo('')).toBe('');
    expect(formatDate('')).toBe('');
    expect(formatDate('2026-01-03T00:00:00Z')).toMatch(/03/);
    expect(truncateText('  short  ', 20)).toBe('  short  ');
    expect(truncateText('a long title', 4)).toBe('a lo...');
    vi.useRealTimers();
  });
});
