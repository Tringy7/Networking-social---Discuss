import assert from 'node:assert/strict';
import { test, vi, afterEach } from 'vitest';
afterEach(() => { vi.restoreAllMocks(); modules?.setApiSessionAuthenticated(false); });
import * as modules from '../../support/api-services.entry';

function mockRequests(context, response) {
  const calls = [];
  vi.spyOn(globalThis, 'fetch').mockImplementation( async (url, options) => {
    calls.push({ path: new URL(url).pathname, ...options });
    return response ? response(calls.at(-1), calls.length) : Response.json({});
  });
  return calls;
}

test('updates only the selected profile privacy settings', async (context) => {
  const calls = mockRequests(context);

  await modules.userService.updatePrivacy({ showLocation: false });

  assert.equal(calls[0].path, '/users/me/settings/privacy');
  assert.equal(calls[0].method, 'PATCH');
  assert.equal(calls[0].credentials, 'include');
  assert.deepEqual(JSON.parse(calls[0].body), { showLocation: false });
});

test('encodes community names and sends the join approval decision', async (context) => {
  const calls = mockRequests(context, () => Response.json({ joinRequestPending: true }, { status: 202 }));

  const pending = await modules.communityService.join('java & web');
  assert.equal(pending.joinRequestPending, true);
  await modules.communityService.reviewJoinRequest('java & web', 17, false);

  assert.equal(calls[0].path, '/communities/java%20%26%20web/members');
  assert.equal(calls[0].method, 'POST');
  assert.equal(calls[1].path, '/communities/java%20%26%20web/join-requests/17');
  assert.equal(calls[1].method, 'PATCH');
  assert.deepEqual(JSON.parse(calls[1].body), { approved: false });
});

test('pins, unpins and removes the vote on a post using the appropriate methods', async (context) => {
  const calls = mockRequests(context);

  await modules.postService.setPinned('8', true);
  await modules.postService.setPinned('8', false);
  await modules.postService.vote('8', null);

  assert.deepEqual(calls.map(({ method, path }) => [method, path]), [
    ['PUT', '/posts/8/pin'],
    ['DELETE', '/posts/8/pin'],
    ['DELETE', '/posts/8/vote'],
  ]);
});

test('sends comment metadata and images as multipart without forcing a content type', async (context) => {
  const calls = mockRequests(context);
  const file = new File(['fixture'], 'image.png', { type: 'image/png' });

  await modules.commentService.create('4', 'My reply', '2', [file]);

  assert.equal(calls[0].path, '/comments');
  assert.ok(calls[0].body instanceof FormData);
  assert.equal(calls[0].headers, undefined);
  assert.equal(calls[0].body.get('files').name, 'image.png');
  assert.deepEqual(JSON.parse(await calls[0].body.get('comment').text()), {
    postId: '4', parentId: '2', content: 'My reply',
  });
});

test('rejects invalid report target IDs before sending a request', async (context) => {
  const calls = mockRequests(context);

  await assert.rejects(modules.reportService.create({ targetType: 'POST', targetId: -1, reason: 'SPAM' }),
    /Nội dung báo cáo không hợp lệ/);
  assert.equal(calls.length, 0);
});

test('sends notification actions and accepts responses with no body', async (context) => {
  const calls = mockRequests(context, () => new Response(null, { status: 204 }));

  await modules.notificationService.markNotificationAsRead('11');
  await modules.notificationService.markAllNotificationsAsRead();
  await modules.notificationService.deleteReadNotifications();

  assert.deepEqual(calls.map(({ method, path }) => [method, path]), [
    ['PUT', '/notifications/11/read'],
    ['PUT', '/notifications/read-all'],
    ['DELETE', '/notifications/read'],
  ]);
});

test('uses the admin lock endpoint and surfaces a forbidden result', async (context) => {
  const calls = mockRequests(context, () => Response.json({ message: 'Forbidden' }, { status: 403 }));

  await assert.rejects(modules.adminService.lockUser(15), { name: 'ApiError', status: 403 });
  assert.equal(calls[0].path, '/admin/users/15/lock');
  assert.equal(calls[0].method, 'PATCH');
});

test('refreshes an expired session and retries the original request', async (context) => {
  const calls = mockRequests(context, (_request, callNumber) => callNumber === 1
    ? Response.json({ code: 'ACCESS_TOKEN_EXPIRED' }, { status: 401 })
    : Response.json({ unreadCount: 3 }));
  modules.setApiSessionAuthenticated(true);
  

  assert.deepEqual(await modules.notificationService.getUnreadNotificationCount(), { unreadCount: 3 });
  assert.deepEqual(calls.map(({ method, path }) => [method, path]), [
    ['GET', '/notifications/unread-count'],
    ['POST', '/auth/refresh'],
    ['GET', '/notifications/unread-count'],
  ]);
});

test('sends a chat reply and preserves the client id across multipart retries', async (context) => {
  const calls = mockRequests(context);
  const clientId = 1234567890123;
  const files = [new File(['test'], 'notes.txt')];
  await modules.chatService.sendMessageWithAttachments(7, '', clientId, files, 42);
  await modules.chatService.sendMessageWithAttachments(7, '', clientId, files, 42);

  assert.equal(calls.length, 2);
  for (const call of calls) {
    assert.equal(call.path, '/chat/7/messages');
    assert.ok(call.body instanceof FormData);
    assert.equal(call.headers, undefined);
    assert.equal(call.body.get('clientId'), String(clientId));
    assert.equal(call.body.get('replyToId'), '42');
    assert.equal(call.body.get('files').name, 'notes.txt');
  }
});

test('routes message reports without exposing chat history through the report endpoint', async (context) => {
  const calls = mockRequests(context);
  await modules.reportService.create({ targetType: 'MESSAGE', targetId: 17, reason: 'HARASSMENT' });
  assert.equal(calls[0].path, '/reports');
  assert.deepEqual(JSON.parse(calls[0].body), { targetType: 'MESSAGE', targetId: 17, reason: 'HARASSMENT' });
});

test('opens My Reports with the matching type and outcome for every reviewed report', async (context) => {
  const types = ['POST', 'COMMENT', 'COMMUNITY', 'MESSAGE'];
  mockRequests(context, () => Response.json({
    content: types.map((reportTargetType, id) => ({
      id, type: 'REPORT_REVIEWED', reportTargetType,
      reportStatus: id % 2 === 0 ? 'RESOLVED' : 'REJECTED',
      read: false,
    })),
    last: true,
  }));

  const result = await modules.notificationService.getNotifications();
  assert.deepEqual(result.content.map(item => item.targetUrl), [
    '/reports/mine?type=POST&status=RESOLVED',
    '/reports/mine?type=COMMENT&status=REJECTED',
    '/reports/mine?type=COMMUNITY&status=RESOLVED',
    '/reports/mine?type=MESSAGE&status=REJECTED',
  ]);
});

test('preserves comment list, reply, edit, delete and vote API requests', async (context) => {
  const calls = mockRequests(context, () => Response.json({ id: 7 }));
  await modules.commentService.list('3');
  await modules.commentService.create('3', 'Phản hồi', '7');
  await modules.commentService.update('7', 'Đã sửa');
  await modules.commentService.vote('7', 'UP');
  await modules.commentService.vote('7', null);
  await modules.commentService.delete('7');
  assert.deepEqual(calls.map(({ method, path }) => [method, path]), [
    ['GET', '/posts/3/comments'], ['POST', '/comments'], ['PATCH', '/comments/7'],
    ['PUT', '/comments/7/vote'], ['DELETE', '/comments/7/vote'], ['DELETE', '/comments/7'],
  ]);
  assert.deepEqual(JSON.parse(calls[1].body), { postId: '3', content: 'Phản hồi', parentId: '7' });
  assert.deepEqual(JSON.parse(calls[2].body), { content: 'Đã sửa' });
});

test('maps chat moderation, reactions, read state, privacy, and attachment URLs to their API routes', async (context) => {
  const calls = mockRequests(context);
  await modules.chatService.blockUserForChat('alice/one');
  await modules.chatService.unblockUserForChat('alice/one');
  await modules.chatService.setMessageReaction(4, 9, '💙');
  await modules.chatService.removeMessageReaction(4, 9);
  await modules.chatService.editMessage(4, 9, 'updated');
  await modules.chatService.hideMessageForCurrentUser(4, 9);
  await modules.chatService.recallMessageForEveryone(4, 9);
  await modules.chatService.markConversationAsRead(4, 9);
  await modules.chatService.updateConversationPreferences(4, { pinned: true, muted: true });
  await modules.chatService.getChatPrivacySettings();
  await modules.chatService.updateChatPrivacySettings(false);

  assert.deepEqual(calls.map(({ method, path }) => [method, path]), [
    ['PUT', '/chat/blocks/alice%2Fone'], ['DELETE', '/chat/blocks/alice%2Fone'],
    ['PUT', '/chat/4/messages/9/reaction'], ['DELETE', '/chat/4/messages/9/reaction'],
    ['PATCH', '/chat/4/messages/9'], ['DELETE', '/chat/4/messages/9'],
    ['DELETE', '/chat/4/messages/9/content'], ['PUT', '/chat/4/read'],
    ['PATCH', '/chat/4/preferences'], ['GET', '/chat/privacy'], ['PUT', '/chat/privacy'],
  ]);
  assert.deepEqual(JSON.parse(calls[2].body), { emoji: '💙' });
  assert.deepEqual(JSON.parse(calls[4].body), { text: 'updated' });
  assert.deepEqual(JSON.parse(calls[7].body), { through: 9 });
  assert.deepEqual(JSON.parse(calls[8].body), { pinned: true, muted: true });
  assert.deepEqual(JSON.parse(calls[10].body), { allowRequests: false });
  assert.equal(modules.chatService.getMessageAttachmentUrl(4, 9, 2), 'http://localhost:8080/chat/4/messages/9/attachments/2');
  assert.equal(modules.chatService.getMessageAttachmentUrl(4, 9, 2, true), 'http://localhost:8080/chat/4/messages/9/attachments/2?download=true');
});
