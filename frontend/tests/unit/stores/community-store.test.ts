import { beforeEach, describe, expect, it, vi } from 'vitest';
import type { Community } from '../../../src/types';

const service = vi.hoisted(() => ({
  list: vi.fn(), listByCategory: vi.fn(), search: vi.fn(), getByName: vi.fn(), mine: vi.fn(),
  members: vi.fn(), join: vi.fn(), withdrawJoinRequest: vi.fn(), leave: vi.fn(),
  uploadAvatar: vi.fn(), uploadBanner: vi.fn(), create: vi.fn(), update: vi.fn(),
  appointModerator: vi.fn(), removeModerator: vi.fn(), kickMember: vi.fn(), transferOwnership: vi.fn(),
}));

vi.mock('../../../src/services', () => ({
  communityService: service,
  authService: {}, userService: {},
}));

import { useCommunityStore } from '../../../src/store/useCommunityStore';

const community = (overrides: Partial<Community> = {}): Community => ({
  id: '1', name: 'java', displayName: 'Java', description: '', avatarUrl: '', bannerUrl: '',
  category: {} as never, visibility: 'PUBLIC', requiresJoinApproval: false, status: 'ACTIVE',
  memberCount: 5, currentUserRole: 'NONE', ownerId: '', ownerUsername: '', createdAt: '', rules: '',
  ...overrides,
});

describe('useCommunityStore', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    useCommunityStore.setState({ communities: [], myCommunities: [], members: {} });
  });

  it('keeps detail owner, rules, banner, and active membership when preview data omits them', async () => {
    useCommunityStore.setState({ communities: [community({
      currentUserRole: 'MODERATOR', ownerId: '9', ownerUsername: 'owner', bannerUrl: '/banner', rules: 'Be kind',
    })] });
    service.list.mockResolvedValue([community({ currentUserRole: 'NONE', bannerUrl: '', rules: '', ownerId: '', ownerUsername: '' })]);

    await useCommunityStore.getState().hydrate();

    expect(useCommunityStore.getState().communities[0]).toMatchObject({
      currentUserRole: 'MODERATOR', ownerId: '9', ownerUsername: 'owner', bannerUrl: '/banner', rules: 'Be kind',
    });
  });

  it('updates membership and member count differently for immediate joins and pending requests', async () => {
    useCommunityStore.setState({ communities: [community()] });
    service.join.mockResolvedValueOnce({ currentUserRole: 'MEMBER', joinRequestPending: false })
      .mockResolvedValueOnce({ currentUserRole: 'NONE', joinRequestPending: true });
    service.getByName.mockReturnValue(new Promise(() => {}));
    service.mine.mockReturnValue(new Promise(() => {}));

    expect(await useCommunityStore.getState().joinCommunity('java')).toBe(false);
    expect(useCommunityStore.getState().communities[0]).toMatchObject({ currentUserRole: 'MEMBER', memberCount: 6, joinRequestPending: false });

    useCommunityStore.setState({ communities: [community()] });
    expect(await useCommunityStore.getState().joinCommunity('java')).toBe(true);
    expect(useCommunityStore.getState().communities[0]).toMatchObject({ currentUserRole: 'NONE', memberCount: 5, joinRequestPending: true });
  });

  it('clears owner state and clamps member count when leaving', async () => {
    useCommunityStore.setState({
      communities: [community({ currentUserRole: 'MEMBER', ownerId: '9', ownerUsername: 'previous-owner', memberCount: 1 })],
      myCommunities: [community({ currentUserRole: 'MEMBER' })],
      members: { java: [{ id: '2', username: 'alice' } as never] },
    });
    service.leave.mockResolvedValue(undefined);
    service.getByName.mockReturnValue(new Promise(() => {}));
    service.mine.mockReturnValue(new Promise(() => {}));
    service.mine.mockResolvedValue([]);

    await useCommunityStore.getState().leaveCommunity('java');

    expect(useCommunityStore.getState().communities[0]).toMatchObject({ currentUserRole: 'NONE', ownerId: '', ownerUsername: '', memberCount: 0 });
    expect(useCommunityStore.getState().myCommunities).toEqual([]);
    expect(useCommunityStore.getState().members.java).toEqual([]);
  });

  it('ignores an explore response that began before a membership mutation', async () => {
    useCommunityStore.setState({ communities: [community()] });
    let finishExplore!: (value: Community[]) => void;
    service.list.mockReturnValue(new Promise(resolve => { finishExplore = resolve; }));
    service.join.mockResolvedValue({ currentUserRole: 'MEMBER', joinRequestPending: false });
    service.getByName.mockReturnValue(new Promise(() => {}));
    service.mine.mockReturnValue(new Promise(() => {}));

    const oldExplore = useCommunityStore.getState().hydrate();
    await useCommunityStore.getState().joinCommunity('java');
    finishExplore([community({ currentUserRole: 'NONE', memberCount: 5 })]);
    await oldExplore;

    expect(useCommunityStore.getState().communities[0]).toMatchObject({ currentUserRole: 'MEMBER', memberCount: 6 });
  });
});
