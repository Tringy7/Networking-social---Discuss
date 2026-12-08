import { test, expect } from '@playwright/test';
import { login } from '../../support/pages/login';

test('creates a public community through the wizard and persists its owner', async ({ page }) => {
  await login(page, 'browser_alice');
  await page.goto('/communities/create');
  await expect(page.getByText('Đang tải danh mục…')).toHaveCount(0);
  await expect(page.getByRole('button', { name: 'Technology', exact: true })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Tiếp tục', exact: true })).toBeEnabled();
  await page.getByRole('button', { name: 'Tiếp tục', exact: true }).click();
  await page.getByRole('button', { name: /Công khai/ }).click();
  await page.getByRole('button', { name: 'Tiếp tục', exact: true }).click();
  const name = 'browser_' + Date.now().toString(36);
  await page.getByPlaceholder('lap_trinh_rust').fill(name);
  await page.getByPlaceholder('Cộng đồng này dành cho chủ đề gì?').fill('Browser workflow regression');
  const saved = page.waitForResponse(response => response.url().endsWith('/communities') && response.request().method() === 'POST');
  await page.getByRole('button', { name: 'Tạo cộng đồng', exact: true }).click();
  expect((await saved).status()).toBe(201);
  await expect(page.getByRole('heading', { name: 'Tạo cộng đồng thành công!' })).toBeVisible();
  await page.getByRole('button', { name: 'Vào cộng đồng' }).click();
  await expect(page).toHaveURL('/c/' + name);
  const persisted = await page.request.get('http://localhost:18080/communities/' + name);
  expect(persisted.status()).toBe(200);
  expect(await persisted.json()).toMatchObject({ name, currentUserRole: 'OWNER', owner: { username: 'browser_alice' } });
});
