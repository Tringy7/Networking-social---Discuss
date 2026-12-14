import { create } from 'zustand';
import type { Post, PostInput, Comment } from '../types';
import { postService, commentService, type PostPage, type CommentMutationResponse } from '../services';
import type { PostRealtimeEvent } from '../utils/connectNotificationEvents';
import { useAuthStore } from './useAuthStore';

export interface CommunityFeedMeta {
  page: number;
  hasMore: boolean;
  tab: 'latest' | 'popular';
}

export interface UserFeedMeta {
  page: number;
  hasMore: boolean;
  total: number;
}

export interface SavedFeedMeta {
  query: string;
  page: number;
  hasMore: boolean;
}

interface PostState {
  posts: Post[];
  feedIds: string[];
  feedTab: string;
  feedHydratedTab: string | null;
  feedPage: number;
  feedDisplayCount: number;
  hasMore: boolean;
  loading: boolean;
  savedPosts: Post[];
  savedMeta: SavedFeedMeta | null;
  communityFeedMeta: Record<string, CommunityFeedMeta>;
  userFeedMeta: Record<string, UserFeedMeta>;
  comments: Record<string, Comment[]>;
  setFeedDisplayCount: (count: number | ((prev: number) => number)) => void;
  setCommunityFeedTab: (name: string, tab: 'latest' | 'popular') => void;
  hydrate: (tab?: string) => Promise<void>;
  loadMore: (force?: boolean, realtimeUntil?: number) => Promise<void>;
  loadCommunityPosts: (name: string, page?: number) => Promise<boolean>;
  loadUserPosts: (username: string, page?: number) => Promise<PostPage>;
  hydrateSaved: (page?: number, query?: string) => Promise<boolean>;
  loadPost: (id: string) => Promise<Post>;
  loadComments: (id: string) => Promise<void>;
  refreshCommentImages: (id: string) => Promise<void>;
  searchPosts: (query: string, page?: number) => Promise<PostPage>;
  vote: (id: string, type: 'UP' | 'DOWN' | null) => Promise<void>;
  toggleSave: (id: string) => Promise<void>;
  setPinned: (id: string, pinned: boolean) => Promise<void>;
  addPost: (input: PostInput) => Promise<Post>;
  editPost: (id: string, input: PostInput) => Promise<Post>;
  deletePost: (id: string) => Promise<void>;
  addComment: (id: string, content: string, parent?: string, files?: File[]) => Promise<string | undefined>;
  editComment: (postId: string, commentId: string, content: string, removeAttachmentIds?: string[]) => Promise<void>;
  deleteComment: (postId: string, commentId: string) => Promise<void>;
  voteComment: (postId: string, commentId: string, type: 'UP' | 'DOWN' | null) => Promise<void>;
  applyRealtimeEvent: (event: PostRealtimeEvent) => void;
  editingPost?: Post;
  openEditModal: (post: Post) => void;
  closeEditModal: () => void;
  reset: () => void;
}
const merge = (existing: Post[], incoming: Post[]) =>
  [...existing.filter((post) => !incoming.some((item) => item.id === post.id)), ...incoming];

const commentTree = (rows: CommentMutationResponse[]): Comment[] => {
  const nodes = new Map(rows.map(row => [String(row.id), {
    id: String(row.id), postId: String(row.postId), content: row.content, status: row.status,
    parentCommentId: row.parentId == null ? null : String(row.parentId),
    author: { ...row.author, id: String(row.authorId ?? row.author.id),
      displayName: row.author.displayName || row.author.username, avatarUrl: row.author.avatarUrl || '' },
    createdAt: row.createdAt, voteScore: row.voteScore ?? 0, userVote: row.userVote ?? null, replies: [],
    attachments: (row.attachments || []).map(file => ({ ...file, id: String(file.id) })),
  } as Comment]));
  const roots: Comment[] = [];
  for (const node of nodes.values()) {
    const parent = node.parentCommentId && nodes.get(node.parentCommentId);
    if (parent) parent.replies!.push(node); else roots.push(node);
  }
  return roots;
};

const flattenComments = (comments: Comment[]): Comment[] => comments.flatMap(comment => [comment, ...flattenComments(comment.replies || [])]);
const upsertComment = (comments: Comment[], response: CommentMutationResponse, preserveUserVote = false): Comment[] => {
  const flat = flattenComments(comments);
  const existingTarget = flat.find(comment => comment.id === String(response.id));
  const nodes = new Map<string, Comment>(flat.map(comment => [comment.id, { ...comment, replies: [] as Comment[] }]));
  const next = commentTree([response])[0];
  if (preserveUserVote && existingTarget) {
    next.userVote = existingTarget.userVote;
  }
  nodes.set(next.id, next);
  const roots: Comment[] = [];
  for (const node of nodes.values()) {
    const parent = node.parentCommentId && nodes.get(node.parentCommentId);
    if (parent) parent.replies!.push(node); else roots.push(node);
  }
  return roots;
};
const updateCommentVoteScore = (comments: Comment[], id: string, voteScore: number): Comment[] => comments.map(comment => ({
  ...comment,
  ...(comment.id === id ? { voteScore } : {}),
  replies: updateCommentVoteScore(comment.replies || [], id, voteScore),
}));
const mergeRealtimePost = (existing: Post, incoming: Post): Post => ({
  ...incoming,
  userVote: existing.userVote,
  isSaved: existing.isSaved,
  savedAt: existing.savedAt,
});
const markCommentDeleted = (comments: Comment[], id: string): Comment[] => comments
  .filter(comment => comment.id !== id)
  .map(comment => ({
    ...comment,
    replies: markCommentDeleted(comment.replies || [], id),
  }));
const countVisibleSubtree = (comment?: Comment): number => comment
  ? (comment.status === 'VISIBLE' ? 1 : 0) + (comment.replies || []).reduce((sum, reply) => sum + countVisibleSubtree(reply), 0)
  : 0;
const adjustCommentCount = (posts: Post[], id: string, delta: number) => posts.map(post => post.id === id
  ? { ...post, commentCount: Math.max(0, post.commentCount + delta) } : post);
const commentVersions = new Map<string, number>();
const imageRefreshes = new Map<string, Promise<void>>();
const bumpComments = (id: string) => commentVersions.set(id, (commentVersions.get(id) || 0) + 1);

let feedRequest = 0;
let feedSeed = Date.now();
let feedState: PostPage['personalizedFeedState'];
let session = 0;
let savedRequest = 0;
const saving = new Set<string>();
export const usePostStore = create<PostState>((set, get) => ({
  posts: [], feedIds: [], feedTab: 'for-you', feedHydratedTab: null, feedPage: 0, feedDisplayCount: 10, hasMore: false, loading: false,
  savedPosts: [], savedMeta: null, communityFeedMeta: {}, userFeedMeta: {}, comments: {},
  reset: () => { session++; feedRequest++; savedRequest++; saving.clear(); commentVersions.clear(); imageRefreshes.clear(); set({ posts: [], feedIds: [], feedHydratedTab: null, feedPage: 0, feedDisplayCount: 10, savedPosts: [], savedMeta: null, communityFeedMeta: {}, userFeedMeta: {}, comments: {},
    hasMore: false, loading: false, editingPost: undefined }); },
  setFeedDisplayCount: (updater) => set((state) => ({
    feedDisplayCount: typeof updater === 'function' ? updater(state.feedDisplayCount) : updater,
  })),
  setCommunityFeedTab: (name, tab) => set((state) => {
    const existing = state.communityFeedMeta[name];
    if (!existing || existing.tab === tab) return state;
    return { communityFeedMeta: { ...state.communityFeedMeta, [name]: { ...existing, tab } } };
  }),
  hydrate: async (tab = 'for-you') => {
    const request = ++feedRequest;
    feedSeed = Date.now();
    feedState = undefined;
    set({ loading: true, feedTab: tab, feedHydratedTab: null, feedIds: [], feedDisplayCount: 10, hasMore: false });
    try {
      const page = await postService.list(tab, 0, feedSeed, feedState);
      if (request === feedRequest) set((state) => ({ posts: merge(state.posts, page.content), feedIds: page.content.map((post) => post.id),
        feedHydratedTab: tab, feedPage: 0, hasMore: !page.last }));
      if (request === feedRequest && tab === 'for-you') feedState = page.personalizedFeedState;
    } finally { if (request === feedRequest) set({ loading: false }); }
  },
  loadMore: async (force = false, realtimeUntil?: number) => {
    if (get().loading || (!force && !get().hasMore)) return;
    const request = feedRequest;
    const { feedTab } = get();
    set({ loading: true });
    try {
      for (let batch = 0; batch < 20; batch++) {
        if (request !== feedRequest) return;
        if (realtimeUntil != null && feedTab === 'for-you' && feedState?.joinedDone && feedState.outsideDone) {
          feedState = { ...feedState, until: Math.max(feedState.until, realtimeUntil) };
        }
        const page = await postService.list(feedTab, get().feedPage + 1, feedSeed, feedState);
        if (request !== feedRequest) return;
        set((state) => {
          const nextIds = [...new Set([...state.feedIds, ...page.content.map((post) => post.id)])];
          return {
            posts: merge(state.posts, page.content),
            feedIds: nextIds,
            feedPage: page.page,
            feedDisplayCount: Math.max(state.feedDisplayCount, Math.min(state.feedDisplayCount + 10, nextIds.length)),
            hasMore: !page.last,
          };
        });
        if (feedTab === 'for-you') feedState = page.personalizedFeedState;
        if (realtimeUntil == null || feedTab !== 'for-you' || !feedState || feedState.since >= realtimeUntil) break;
      }
    } finally { if (request === feedRequest) set({ loading: false }); }
  },
  loadCommunityPosts: async (name, number = 0) => {
    const generation = session;
    const page = await postService.listCommunity(name, number);
    if (generation === session) set((state) => ({
      posts: merge(number === 0 ? state.posts.filter((post) => post.communityName !== name) : state.posts, page.content),
      communityFeedMeta: {
        ...state.communityFeedMeta,
        [name]: {
          page: page.page ?? number,
          hasMore: !page.last,
          tab: state.communityFeedMeta[name]?.tab ?? 'latest',
        },
      },
    }));
    return !page.last;
  },
  loadUserPosts: async (username, number = 0) => {
    const generation = session;
    const page = await postService.listUser(username, number);
    if (generation === session) set((state) => ({
      posts: merge(number === 0 ? state.posts.filter((post) => post.author.username !== username) : state.posts, page.content),
      userFeedMeta: {
        ...state.userFeedMeta,
        [username]: {
          page: page.page ?? number,
          hasMore: !page.last,
          total: page.totalElements,
        },
      },
    }));
    return page;
  },
  loadPost: async (id) => {
    const generation = session;
    const post = await postService.getById(id);
    if (generation === session) set((state) => ({ posts: merge(state.posts, [post]) }));
    return post;
  },
  addPost: async (input) => {
    const generation = session;
    const post = await postService.create(input);
    if (generation === session) set((state) => {
      const nextUserMeta = { ...state.userFeedMeta };
      const authorMeta = nextUserMeta[post.author.username];
      if (authorMeta) {
        nextUserMeta[post.author.username] = { ...authorMeta, total: authorMeta.total + 1 };
      }
      return {
        posts: merge(state.posts, [post]),
        feedIds: [post.id, ...state.feedIds.filter((id) => id !== post.id)],
        feedDisplayCount: state.feedDisplayCount + (state.feedIds.includes(post.id) ? 0 : 1),
        userFeedMeta: nextUserMeta,
      };
    });
    return post;
  },
  editPost: async (id, input) => {
    const generation = session;
    const post = await postService.update(id, input);
    if (generation === session) set((state) => ({ posts: merge(state.posts, [post]), savedPosts: state.savedPosts.map((item) => item.id === id ? post : item) }));
    return post;
  },
  deletePost: async (id) => {
    const generation = session;
    await postService.delete(id);
    if (generation === session) set((state) => {
      const target = state.posts.find((post) => post.id === id);
      const nextUserMeta = { ...state.userFeedMeta };
      if (target && nextUserMeta[target.author.username]) {
        const authorMeta = nextUserMeta[target.author.username];
        nextUserMeta[target.author.username] = { ...authorMeta, total: Math.max(0, authorMeta.total - 1) };
      }
      return {
        posts: state.posts.filter((post) => post.id !== id),
        savedPosts: state.savedPosts.filter((post) => post.id !== id),
        feedIds: state.feedIds.filter((item) => item !== id),
        userFeedMeta: nextUserMeta,
      };
    });
  },
  hydrateSaved: async (number = 0, query = '') => {
    const generation = session;
    const request = ++savedRequest;
    const page = await postService.saved(number, query);
    if (generation === session && request === savedRequest) set((state) => ({
      savedPosts: number === 0 ? page.content : [...state.savedPosts, ...page.content.filter((post) => !state.savedPosts.some((item) => item.id === post.id))],
      savedMeta: { query, page: page.page ?? number, hasMore: !page.last },
      posts: merge(state.posts, page.content),
    }));
    return !page.last;
  },
  loadComments: async (id) => {
    const generation = session;
    bumpComments(id);
    const version = commentVersions.get(id);
    const rows = await commentService.list(id);
    if (generation === session && version === commentVersions.get(id)) {
      set(state => ({ comments: { ...state.comments, [id]: commentTree(rows) } }));
    }
  },
  refreshCommentImages: (id) => {
    const pending = imageRefreshes.get(id);
    if (pending) return pending;
    const task = get().loadComments(id).finally(() => {
      if (imageRefreshes.get(id) === task) imageRefreshes.delete(id);
    });
    imageRefreshes.set(id, task);
    return task;
  },
  searchPosts: async (query, number = 0) => {
    const generation = session;
    const page = await postService.search(query, number);
    if (generation === session) set(state => ({ posts: merge(state.posts, page.content) }));
    return page;
  },
  vote: async (id, type) => {
    const generation = session;
    const post = await postService.vote(id, type);
    if (generation === session) set((state) => ({
      posts: merge(state.posts, [post]),
      savedPosts: state.savedPosts.map((item) => item.id === id ? post : item),
    }));
  },
  setPinned: async (id, pinned) => {
    const generation = session;
    await postService.setPinned(id, pinned);
    if (generation !== session) return;

    const update = (post: Post) => post.id === id ? { ...post, pinned } : post;
    set(state => ({
      posts: state.posts.map(update),
      savedPosts: state.savedPosts.map(update),
    }));
  },
  toggleSave: async (id) => {
    if (saving.has(id)) return;
    const generation = session;
    const current = get().posts.find((post) => post.id === id) || get().savedPosts.find((post) => post.id === id);
    if (!current) throw new Error('Không tìm thấy bài viết.');
    saving.add(id);
    try {
      const post = await postService.save(id, !current.isSaved);
      if (generation === session) {
        savedRequest++;
        set((state) => ({ posts: merge(state.posts, [post]),
          savedPosts: post.isSaved ? [post, ...state.savedPosts.filter((item) => item.id !== id)] : state.savedPosts.filter((item) => item.id !== id) }));
      }
    } finally { if (generation === session) saving.delete(id); }
  },
  addComment: async (id, content, parent, files) => {
    const generation = session;
    if (!useAuthStore.getState().user) throw new Error('Vui lòng đăng nhập.');
    const response = await commentService.create(id, content, parent, files);
    if (generation !== session) return;
    bumpComments(id);
    set(state => ({ comments: { ...state.comments, [id]: upsertComment(state.comments[id] || [], response) },
      posts: adjustCommentCount(state.posts, id, 1), savedPosts: adjustCommentCount(state.savedPosts, id, 1) }));
    return String(response.id);
  },
  editComment: async (postId, commentId, content, removeAttachmentIds) => {
    const generation = session;
    const response = await commentService.update(commentId, content, removeAttachmentIds);
    if (generation !== session) return;
    bumpComments(postId);
    set(state => ({ comments: { ...state.comments, [postId]: upsertComment(state.comments[postId] || [], response) } }));
  },
  deleteComment: async (postId, commentId) => {
    const generation = session;
    await commentService.delete(commentId);
    if (generation !== session) return;
    bumpComments(postId);
    set(state => {
      const previous = flattenComments(state.comments[postId] || []).find(comment => comment.id === commentId);
      const delta = -countVisibleSubtree(previous);
      return { comments: { ...state.comments, [postId]: markCommentDeleted(state.comments[postId] || [], commentId) },
        posts: adjustCommentCount(state.posts, postId, delta), savedPosts: adjustCommentCount(state.savedPosts, postId, delta) };
    });
  },
  voteComment: async (postId, commentId, type) => {
    const generation = session;
    if (!useAuthStore.getState().user) throw new Error('Vui lòng đăng nhập.');
    const response = await commentService.vote(commentId, type);
    if (generation !== session) return;
    bumpComments(postId);
    set(state => ({ comments: { ...state.comments, [postId]: upsertComment(state.comments[postId] || [], response) } }));
  },
  applyRealtimeEvent: (event) => {
    const postId = String(event.postId);
    switch (event.type) {
      case 'post.voted':
        set(state => ({
          posts: state.posts.map(post => post.id === postId ? { ...post, voteScore: event.voteScore } : post),
          savedPosts: state.savedPosts.map(post => post.id === postId ? { ...post, voteScore: event.voteScore } : post),
        }));
        return;
      case 'post.pinned':
        set(state => ({
          posts: state.posts.map(post => post.id === postId ? { ...post, pinned: event.pinned } : post),
          savedPosts: state.savedPosts.map(post => post.id === postId ? { ...post, pinned: event.pinned } : post),
        }));
        return;
      case 'post.updated':
      case 'post.restored':
        set(state => {
          const existing = state.posts.find(post => post.id === postId);
          const merged = existing ? mergeRealtimePost(existing, event.post) : event.post;
          return {
            posts: existing
              ? state.posts.map(post => post.id === postId ? merged : post)
              : [...state.posts, merged],
            savedPosts: state.savedPosts.map(post => post.id === postId ? mergeRealtimePost(post, event.post) : post),
          };
        });
        return;
      case 'post.deleted':
        set(state => ({
          posts: state.posts.filter(post => post.id !== postId),
          savedPosts: state.savedPosts.filter(post => post.id !== postId),
          feedIds: state.feedIds.filter(id => id !== postId),
        }));
        return;
      case 'comment.created':
      case 'comment.updated':
        bumpComments(postId);
        set(state => {
          const hasLoadedComments = Object.prototype.hasOwnProperty.call(state.comments, postId);
          return {
            posts: state.posts.map(post => post.id === postId ? { ...post, commentCount: event.commentCount } : post),
            savedPosts: state.savedPosts.map(post => post.id === postId ? { ...post, commentCount: event.commentCount } : post),
            ...(hasLoadedComments
              ? {
                comments: {
                  ...state.comments,
                  [postId]: upsertComment(state.comments[postId] || [], event.comment, true),
                },
              }
              : {}),
          };
        });
        return;
      case 'comment.voted':
        set(state => {
          const current = state.comments[postId];
          if (!current) return state;
          return {
            comments: {
              ...state.comments,
              [postId]: updateCommentVoteScore(current, String(event.commentId), event.voteScore),
            },
          };
        });
        return;
      case 'comment.deleted':
        bumpComments(postId);
        set(state => {
          const current = state.comments[postId];
          return {
            posts: state.posts.map(post => post.id === postId ? { ...post, commentCount: event.commentCount } : post),
            savedPosts: state.savedPosts.map(post => post.id === postId ? { ...post, commentCount: event.commentCount } : post),
            ...(current
              ? {
                comments: {
                  ...state.comments,
                  [postId]: markCommentDeleted(current, String(event.commentId)),
                },
              }
              : {}),
          };
        });
    }
  },
  openEditModal: (post) => set({ editingPost: post }),
  closeEditModal: () => set({ editingPost: undefined }),
}));
