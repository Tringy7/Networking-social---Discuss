import type { Comment } from '../../types';

export const COMMENT_BATCH = 10;

function subMillisecondPart(timestamp: string): number {
  const fraction = timestamp.match(/T\d{2}:\d{2}:\d{2}\.(\d+)/)?.[1] ?? '';
  return Number(fraction.padEnd(9, '0').slice(3, 9));
}

export function compareComments(a: Comment, b: Comment): number {
  const dateOrder = (Date.parse(a.createdAt) || 0) - (Date.parse(b.createdAt) || 0);
  return dateOrder || subMillisecondPart(a.createdAt) - subMillisecondPart(b.createdAt)
    || a.id.localeCompare(b.id, 'en', { numeric: true });
}

export function visibleCommentTree(comments: Comment[]): Comment[] {
  return comments.flatMap(comment => {
    const replies = visibleCommentTree(comment.replies ?? []);
    return comment.status === 'VISIBLE' ? [{ ...comment, replies }] : replies;
  });
}

export function comparePriorityComments(a: Comment, b: Comment, authorId: string): number {
  const aIsAuthor = a.author.id === authorId ? 1 : 0;
  const bIsAuthor = b.author.id === authorId ? 1 : 0;
  if (aIsAuthor !== bIsAuthor) return bIsAuthor - aIsAuthor;
  const scoreDiff = (b.voteScore ?? 0) - (a.voteScore ?? 0);
  if (scoreDiff !== 0) return scoreDiff;
  return compareComments(b, a);
}

export function preferredComment(comments: Comment[], authorId: string): Comment | undefined {
  const roots = comments
    .filter(comment => comment.parentCommentId === null && comment.status === 'VISIBLE')
    .sort((a, b) => comparePriorityComments(a, b, authorId));
  return roots[0];
}

export function commentPath(comments: Comment[], id: string): string[] {
  for (const comment of comments) {
    if (comment.id === id) return [id];
    const path = commentPath(comment.replies ?? [], id);
    if (path.length) return [comment.id, ...path];
  }
  return [];
}

export function commentBatch(comments: Comment[], limit: number, included?: string): Comment[] {
  const extraIndex = included ? comments.findIndex(comment => comment.id === included) : -1;
  return extraIndex >= limit ? [...comments.slice(0, limit), comments[extraIndex]] : comments.slice(0, limit);
}
