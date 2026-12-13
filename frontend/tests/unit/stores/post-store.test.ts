import { beforeEach, describe, expect, it, vi } from 'vitest';
import type { Post } from '../../../src/types';

const services = vi.hoisted(() => ({
  list: vi.fn(), listCommunity: vi.fn(), listUser: vi.fn(), getById: vi.fn(), create: vi.fn(),
  update: vi.fn(), delete: vi.fn(), saved: vi.fn(), search: vi.fn(), vote: vi.fn(), save: vi.fn(),
  setPinned: vi.fn(), commentList: vi.fn(), commentCreate: vi.fn(), commentUpdate: vi.fn(),
  commentDelete: vi.fn(), commentVote: vi.fn(),
}));

vi.mock('../../../src/services', () => ({
  postService: {
    list: services.list, listCommunity: services.listCommunity, listUser: services.listUser,
    getById: services.getById, create: services.create, update: services.update, delete: services.delete,
    saved: services.saved, search: services.search, vote: services.vote, save: services.save,
    setPinned: services.setPinned,
  },
  commentService: {
    list: services.commentList, create: services.commentCreate, update: services.commentUpdate,
    delete: services.commentDelete, vote: services.commentVote,
  },
  authService: {},
  userService: {},
}));

import { usePostStore } from '../../../src/store/usePostStore';
import { useAuthStore } from '../../../src/store/useAuthStore';

const post = (id: string, overrides: Partial<Post> = {}): Post => ({
  id, communityName: 'web', communityDisplayName: 'Web', communityAvatar: '',
  author: { id: 'u1', username: 'alice', displayName: 'Alice', avatarUrl: '' },
  title: `Post ${id}`, content: 'body', voteScore: 0, commentCount: 0,
  isSaved: false, pinned: false, createdAt: '2026-01-01T00:00:00Z',
  ...overrides,
});

const page = (content: Post[], pageNumber = 0, last = false, personalizedFeedState?: object) => ({
  content, page: pageNumber, size: 10, totalElements: content.length, totalPages: last ? 1 : 2,
  first: pageNumber === 0, last, empty: content.length === 0, personalizedFeedState,
});

describe('usePostStore feed and post actions', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    usePostStore.getState().reset();
    useAuthStore.getState().clearSession();
  });

  it('hydrates the selected feed and retains its pagination state', async () => {
    const first = post('1');
    const state = { since: 10, until: 20, joinedOffset: 0, outsideOffset: 0, joinedDone: false, outsideDone: false };
    services.list.mockResolvedValue(page([first], 0, false, state));

    await usePostStore.getState().hydrate('for-you');

    expect(services.list).toHaveBeenCalledWith('for-you', 0, expect.any(Number), undefined);
    expect(usePostStore.getState()).toMatchObject({ posts: [first], feedIds: ['1'], feedPage: 0, hasMore: true, loading: false });

    const second = post('2');
    services.list.mockResolvedValue(page([second], 1, true, { ...state, joinedDone: true }));
    await usePostStore.getState().loadMore();

    expect(services.list).toHaveBeenLastCalledWith('for-you', 1, expect.any(Number), state);
    expect(usePostStore.getState()).toMatchObject({ posts: [first, second], feedIds: ['1', '2'], feedPage: 1, hasMore: false });
  });

  it('ignores an older feed response after a newer hydration starts', async () => {
    let resolveOld!: (value: ReturnType<typeof page>) => void;
    const oldPage = new Promise<ReturnType<typeof page>>(resolve => { resolveOld = resolve; });
    services.list.mockReturnValueOnce(oldPage).mockResolvedValueOnce(page([post('new')], 0, true));

    const oldRequest = usePostStore.getState().hydrate('for-you');
    const newRequest = usePostStore.getState().hydrate('popular');
    await newRequest;
    resolveOld(page([post('old')], 0, true));
    await oldRequest;

    expect(usePostStore.getState().posts.map(item => item.id)).toEqual(['new']);
    expect(usePostStore.getState().feedTab).toBe('popular');
  });

  it('deduplicates save requests and moves saved posts between lists', async () => {
    const original = post('1');
    const saved = post('1', { isSaved: true });
    usePostStore.setState({ posts: [original] });
    let finish!: (value: Post) => void;
    services.save.mockReturnValue(new Promise<Post>(resolve => { finish = resolve; }));

    const first = usePostStore.getState().toggleSave('1');
    await usePostStore.getState().toggleSave('1');
    expect(services.save).toHaveBeenCalledTimes(1);
    expect(services.save).toHaveBeenCalledWith('1', true);
    finish(saved);
    await first;
    expect(usePostStore.getState().posts[0].isSaved).toBe(true);
    expect(usePostStore.getState().savedPosts).toEqual([saved]);

    services.save.mockResolvedValue(post('1', { isSaved: false }));
    await usePostStore.getState().toggleSave('1');
    expect(usePostStore.getState().savedPosts).toEqual([]);
  });

  it('does not mutate posts when delete finishes after the store has been reset', async () => {
    usePostStore.setState({ posts: [post('1')], feedIds: ['1'] });
    let finish!: () => void;
    services.delete.mockReturnValue(new Promise<void>(resolve => { finish = resolve; }));

    const deletion = usePostStore.getState().deletePost('1');
    usePostStore.getState().reset();
    finish();
    await deletion;

    expect(usePostStore.getState().posts).toEqual([]);
    expect(usePostStore.getState().feedIds).toEqual([]);
  });

  it('blocks comment creation for a signed-out visitor', async () => {
    await expect(usePostStore.getState().addComment('1', 'hello')).rejects.toThrow('Vui lòng đăng nhập.');
    expect(services.commentCreate).not.toHaveBeenCalled();
  });

  it('preserves hydrated feed and entity pagination metadata until reset', async () => {
    services.list.mockResolvedValueOnce(page([post('1')], 0, false));
    services.listCommunity.mockResolvedValueOnce(page([post('c1', { communityName: 'java' })], 2, true));
    services.listUser.mockResolvedValueOnce(page([post('u1', { author: { id: 'u2', username: 'bob', displayName: 'Bob', avatarUrl: '' } })], 1, false));
    services.saved.mockResolvedValueOnce(page([post('s1', { isSaved: true })], 1, false));

    await usePostStore.getState().hydrate('latest');
    usePostStore.getState().setFeedDisplayCount(20);
    await usePostStore.getState().loadCommunityPosts('java', 2);
    usePostStore.getState().setCommunityFeedTab('java', 'popular');
    await usePostStore.getState().loadUserPosts('bob', 1);
    await usePostStore.getState().hydrateSaved(1, 'spring');

    expect(usePostStore.getState()).toMatchObject({
      feedHydratedTab: 'latest',
      feedDisplayCount: 20,
      communityFeedMeta: { java: { page: 2, hasMore: false, tab: 'popular' } },
      userFeedMeta: { bob: { page: 1, hasMore: true, total: 1 } },
      savedMeta: { query: 'spring', page: 1, hasMore: true },
    });

    usePostStore.getState().reset();
    expect(usePostStore.getState()).toMatchObject({
      feedHydratedTab: null,
      feedDisplayCount: 10,
      communityFeedMeta: {},
      userFeedMeta: {},
      savedMeta: null,
    });
  });

  it('merges realtime post and comment events while preserving current user vote and saved state', () => {
    const existing = post('1', { voteScore: 2, userVote: 'UP', isSaved: true, commentCount: 0 });
    usePostStore.setState({ posts: [existing], savedPosts: [existing], comments: { '1': [] } });

    usePostStore.getState().applyRealtimeEvent({
      type: 'post.voted',
      postId: '1',
      voteScore: 9,
    });
    expect(usePostStore.getState().posts[0]).toMatchObject({ voteScore: 9, userVote: 'UP', isSaved: true });

    usePostStore.getState().applyRealtimeEvent({
      type: 'comment.created',
      postId: '1',
      commentCount: 1,
      comment: {
        id: 10,
        postId: 1,
        authorId: 2,
        parentId: null,
        content: 'Bình luận realtime',
        status: 'VISIBLE',
        createdAt: '2026-01-01T00:01:00Z',
        author: { id: 2, username: 'bob', displayName: 'Bob', avatarUrl: '' },
        attachments: [],
        voteScore: 0,
        userVote: null,
      },
    });
    expect(usePostStore.getState().posts[0].commentCount).toBe(1);
    expect(usePostStore.getState().comments['1']).toHaveLength(1);
    expect(usePostStore.getState().comments['1'][0].content).toBe('Bình luận realtime');

    usePostStore.getState().applyRealtimeEvent({
      type: 'comment.voted',
      postId: '1',
      commentId: '10',
      voteScore: 4,
    });
    expect(usePostStore.getState().comments['1'][0].voteScore).toBe(4);
  });
});
