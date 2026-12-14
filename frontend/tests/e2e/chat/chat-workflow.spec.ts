import { test, expect } from '@playwright/test';
import { login } from '../../support/pages/login';

test('delivers a message between two independent browser accounts', async ({ browser }) => {
  const aliceContext = await browser.newContext();
  const bobContext = await browser.newContext();
  try {
    const alice = await aliceContext.newPage();
    const bob = await bobContext.newPage();
    await login(alice, 'browser_alice');
    await login(bob, 'browser_bob');
    await bob.goto('/messages');
    await alice.goto('/messages');
    await alice.getByRole('button', { name: 'Tin nhắn mới', exact: true }).click();
    await alice.getByLabel('Tên người nhận').fill('browser_bob');
    await alice.getByRole('button', { name: 'Tiếp tục', exact: true }).click();
    const message = 'Browser chat ' + Date.now();
    await alice.getByRole('textbox', { name: 'Nội dung tin nhắn', exact: true }).fill(message);
    await alice.getByRole('button', { name: 'Gửi', exact: true }).click();
    await expect(alice.getByText(message, { exact: true }).first()).toBeVisible();
    // A new conversation can arrive while the recipient is on the empty inbox.
    // Reload to verify the durable cross-account delivery through the inbox API.
    await bob.reload();
    const incomingConversation = bob.getByRole('button').filter({ hasText: message });
    await expect(incomingConversation).toBeVisible();
    await incomingConversation.click();
    await expect(bob.getByText(message, { exact: true }).first()).toBeVisible();
  } finally {
    await aliceContext.close();
    await bobContext.close();
  }
});
