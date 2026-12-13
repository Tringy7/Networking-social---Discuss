import assert from 'node:assert/strict';
import { test } from 'vitest';
import { COMMENT_BATCH, commentBatch, commentPath, preferredComment, visibleCommentTree } from '../../../src/components/comment/commentThreads.ts';

function comment(id, author = 'reader', overrides = {}) {
  return {
    id: String(id), author: { id: author }, parentCommentId: null,
    createdAt: '2026-11-29T12:00:00', status: 'VISIBLE', replies: [], ...overrides,
  };
}

test('handles an empty post and a single root', () => {
  assert.equal(preferredComment([], 'author'), undefined);
  const only = comment(1);
  assert.equal(preferredComment([only], 'author'), only);
});

test('prioritizes the earliest visible author root even outside the first display batch', () => {
  const early = comment(19, 'author', { createdAt: '2026-11-29T11:00:00' });
  const sameTime = comment(8, 'author', { createdAt: early.createdAt });
  const roots = [
    ...Array.from({ length: COMMENT_BATCH }, (_, index) => comment(index + 22)),
    comment(21, 'author'), early, sameTime,
    comment(1, 'author', { createdAt: '2026-11-29T08:00:00', status: 'DELETED' }),
    comment(2, 'author', { createdAt: '2026-11-29T09:00:00', status: 'HIDDEN' }),
  ];
  assert.equal(preferredComment(roots, 'author').id, '8');
});

test('falls back to the earliest valid root and never treats an author reply as a root', () => {
  const child = comment(1, 'author', { parentCommentId: '9' });
  const roots = [comment(10), child, comment(9)];
  assert.equal(preferredComment(roots, 'author').id, '9');
  assert.equal(preferredComment([child], 'author'), undefined);
});

test('filters hidden nodes and preserves visible descendants and deep-link ancestry', () => {
  const leaf = comment(5, 'author', { parentCommentId: '4' });
  const middle = comment(4, 'reader', { parentCommentId: '3', replies: [leaf] });
  const hidden = comment(3, 'reader', { status: 'HIDDEN', parentCommentId: '2', replies: [middle] });
  const root = comment(2, 'reader', { replies: [hidden] });
  const visible = visibleCommentTree([root]);
  assert.deepEqual(commentPath(visible, '5'), ['2', '4', '5']);
  assert.deepEqual(commentPath(visible, '3'), []);
  assert.equal(visible[0].replies[0].parentCommentId, '3');
});

test('displays bounded batches without duplicates and keeps a just-sent comment reachable', () => {
  const comments = Array.from({ length: 30 }, (_, index) => comment(index + 1));
  const batch = commentBatch(comments, COMMENT_BATCH, '25');
  assert.deepEqual(batch.map(value => value.id), ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '25']);
  assert.equal(commentBatch(comments, 20, '8').length, 20);
  assert.equal(commentBatch(comments, 30, '25').length, 30);
});
test('sorts database timestamps with sub-millisecond precision before considering IDs', () => {
  const later = comment(10, 'author', { createdAt: '2026-11-29T12:00:00.123456' });
  const earlier = comment(11, 'author', { createdAt: '2026-11-29T12:00:00.12345' });
  assert.equal(preferredComment([later, earlier], 'author'), earlier);
});
