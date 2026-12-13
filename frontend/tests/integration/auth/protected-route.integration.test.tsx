import React from 'react';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';
import ProtectedRoute from '../../../src/components/common/StoreProtectedRoute';
import { useAuthStore } from '../../../src/store/useAuthStore';

function mount() {
  render(<MemoryRouter initialEntries={['/private']}><Routes>
    <Route element={<ProtectedRoute />}><Route path="/private" element={<p>Private content</p>} /></Route>
    <Route path="/login" element={<p>Login destination</p>} />
  </Routes></MemoryRouter>);
}
beforeEach(() => useAuthStore.setState({ isAuthenticated: false, authStatus: 'UNAUTHENTICATED' }));
test('redirects an anonymous user to login', () => {
  mount();
  expect(screen.getByText('Login destination')).toBeInTheDocument();
  expect(screen.queryByText('Private content')).not.toBeInTheDocument();
});
test('renders the protected page for an authenticated session', () => {
  useAuthStore.setState({ isAuthenticated: true, authStatus: 'AUTHENTICATED' });
  mount();
  expect(screen.getByText('Private content')).toBeInTheDocument();
});
test('waits during session restoration', () => {
  useAuthStore.setState({ authStatus: 'INITIALIZING' });
  mount();
  expect(screen.getByText(/Đang khôi phục/)).toBeInTheDocument();
  expect(screen.queryByText('Login destination')).not.toBeInTheDocument();
});
test('lets the user retry a failed session lookup', async () => {
  const retry = vi.fn().mockResolvedValue(undefined);
  useAuthStore.setState({ authStatus: 'ERROR', retrySessionInitialization: retry });
  mount();
  await userEvent.click(screen.getByRole('button', { name: 'Thử lại' }));
  expect(retry).toHaveBeenCalledOnce();
});
