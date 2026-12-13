import { expect, test } from 'vitest';
import { postPath, postSlug } from '../../../src/utils/postPath';
import { parseSearchQuery, formatSearchQuery } from '../../../src/utils/searchQuery';
import { assertImageRequestSize, imageRequestError, MAX_IMAGE_REQUEST_BYTES } from '../../../src/utils/imageUploadLimits';

test.each([
  ['  U/ alice ', { type: 'people', keyword: 'alice' }],
  ['c/ java ', { type: 'communities', keyword: 'java' }],
  [' hello ', { type: 'posts', keyword: 'hello' }],
  ['', { type: 'posts', keyword: '' }],
])('parses search scope from %s', (input, expected) => {
  expect(parseSearchQuery(input)).toEqual(expected);
  expect(parseSearchQuery(formatSearchQuery(expected.type as 'posts' | 'people' | 'communities', expected.keyword))).toEqual(expected);
});
test('creates canonical safe paths from Vietnamese titles and encoded identifiers', () => {
  expect(postSlug('Đây là bài viết!')).toBe('day_la_bai_viet');
  expect(postSlug('💬 !!!')).toBe('bai_viet');
  expect(postSlug('a'.repeat(101))).toHaveLength(100);
  expect(postPath({ id: '1/2', communityName: 'a b', title: 'Đây!' })).toBe('/c/a%20b/comments/1%2F2/day/');
});
test('includes multipart overhead and metadata in the request size boundary', () => {
  const overhead = new Blob(['{}']).size + 64 * 1024 + 1024 + new Blob(['a']).size;
  const atLimit = [{ name: 'a', size: MAX_IMAGE_REQUEST_BYTES - overhead }];
  expect(imageRequestError(atLimit)).toBeUndefined();
  expect(() => assertImageRequestSize(atLimit, {})).not.toThrow();
  const tooLarge = [{ ...atLimit[0], size: atLimit[0].size + 1 }];
  expect(imageRequestError(tooLarge)).toContain('55 MB');
  expect(() => assertImageRequestSize(tooLarge, {})).toThrow();
});
