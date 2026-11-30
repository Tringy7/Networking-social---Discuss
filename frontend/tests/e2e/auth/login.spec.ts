import { test, expect } from '@playwright/test';

test('logs in with a real account and restores its session after reload', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Tên đăng nhập', { exact: true }).fill('browser_alice');
  await page.getByLabel('Mật khẩu', { exact: true }).fill('Browser-test-123');
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  await expect(page).toHaveURL('/');
  const cookies = await page.context().cookies('http://localhost:18080');
  expect(cookies.find(cookie => cookie.name === 'access_token')?.httpOnly).toBe(true);
  await page.reload();
  await page.goto('/settings/privacy');
  await expect(page).toHaveURL('/settings/privacy');
  await expect(page.getByRole('main')).toBeVisible();
});

test('keeps an invalid login on the form without issuing a session', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Tên đăng nhập', { exact: true }).fill('browser_alice');
  await page.getByLabel('Mật khẩu', { exact: true }).fill('incorrect-password');
  const response = page.waitForResponse(response => response.url().endsWith('/auth/login'));
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await response).status()).toBe(401);
  await expect(page).toHaveURL('/login');
  expect((await page.context().cookies()).some(cookie => cookie.name === 'access_token')).toBe(false);
});
