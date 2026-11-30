import { beforeAll, afterAll, afterEach, beforeEach, expect, test } from 'vitest';
import { http, HttpResponse } from 'msw';
import { setupServer } from 'msw/node';
import { useReportStore } from '../../../src/store/useReportStore';

const server = setupServer();
beforeAll(() => server.listen({ onUnhandledRequest: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());
beforeEach(() => useReportStore.setState({ reports: [] }));
const request = { targetType: 'POST' as const, targetId: 7, reason: 'SPAM' };

test('maps the saved report response and publishes it to the store', async () => {
  server.use(http.post('http://localhost:8080/reports', async ({ request: incoming }) => {
    expect(await incoming.json()).toEqual(request);
    return HttpResponse.json({ id: 23, targetType: 'POST', targetId: 7,
      communityName: 'testing', reporterUsername: 'alice', reason: 'SPAM', description: null,
      status: 'PENDING', resolutionNote: null, createdAt: '2026-11-30T00:00:00' });
  }));
  await useReportStore.getState().addReport(request);
  expect(useReportStore.getState().reports).toEqual([expect.objectContaining({
    id: '23', contentId: '7', contentType: 'POST', status: 'PENDING', description: undefined,
  })]);
});

test('retains the previous state when the server rejects a duplicate report', async () => {
  server.use(http.post('http://localhost:8080/reports', () =>
    HttpResponse.json({ code: 'DUPLICATE_REPORT', message: 'Already reported' }, { status: 409 })));
  await expect(useReportStore.getState().addReport(request)).rejects.toMatchObject({ status: 409 });
  expect(useReportStore.getState().reports).toEqual([]);
});
