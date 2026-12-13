import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import type { ReactNode } from 'react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

vi.mock('../../../src/components/ui/Modal', () => ({
  default: ({ children, title }: { children: ReactNode; title: string }) => (
    <div role="dialog" aria-label={title}>{children}</div>
  ),
}));

import {
  AdminAvatar,
  AdminConfirmDialog,
  AdminPagination,
  AdminSearchInput,
} from '../../../src/components/admin/AdminUI.jsx';
import { useToastStore } from '../../../src/store/useToastStore';

describe('admin shared interface components', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    useToastStore.setState({ toasts: [] });
  });

  it('debounces trimmed searches and syncs the input when an external filter changes', async () => {
    vi.useFakeTimers();
    const onChange = vi.fn();
    const view = render(<AdminSearchInput value="" onChange={onChange} />);
    const input = screen.getByRole('textbox');
    fireEvent.change(input, { target: { value: '  java  ' } });

    await act(async () => { await vi.advanceTimersByTimeAsync(349); });
    expect(onChange).not.toHaveBeenCalled();
    await act(async () => { await vi.advanceTimersByTimeAsync(1); });
    expect(onChange).toHaveBeenCalledWith('java');

    view.rerender(<AdminSearchInput value="rust" onChange={onChange} />);
    await act(async () => {});
    expect(input).toHaveValue('rust');
    view.unmount();
    vi.useRealTimers();
  });

  it('falls back to an initials avatar when the image fails', () => {
    const { container } = render(<AdminAvatar name="Alice" src="/broken.png" square />);
    fireEvent.error(container.querySelector('img')!);
    expect(screen.getByText('A')).toBeInTheDocument();
  });

  it('disables invalid pagination actions and forwards valid page changes', () => {
    const onChange = vi.fn();
    render(<AdminPagination
      result={{ content: [{ id: '1' }], page: 1, size: 10, totalElements: 25, totalPages: 3, first: false, last: false }}
      page={0} size={10} onChange={onChange}
    />);
    fireEvent.click(screen.getByRole('button', { name: 'Trang trước' }));
    fireEvent.click(screen.getByRole('button', { name: 'Trang sau' }));
    expect(onChange).toHaveBeenNthCalledWith(1, { page: '0' });
    expect(onChange).toHaveBeenNthCalledWith(2, { page: '2' });
  });

  it('shows failures without closing and reports successful confirmation through toast and callbacks', async () => {
    const onClose = vi.fn();
    const onSuccess = vi.fn();
    const execute = vi.fn().mockRejectedValueOnce(new Error('Không thể khóa tài khoản'))
      .mockResolvedValueOnce(undefined);
    const action = { title: 'Xác nhận', description: 'Mô tả', label: 'Thực hiện', success: 'Đã xong', execute };
    const view = render(<AdminConfirmDialog action={action} onClose={onClose} onSuccess={onSuccess} />);

    fireEvent.click(screen.getByRole('button', { name: 'Thực hiện' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Không thể khóa tài khoản');
    expect(onClose).not.toHaveBeenCalled();

    fireEvent.click(screen.getByRole('button', { name: 'Thực hiện' }));
    await waitFor(() => expect(onSuccess).toHaveBeenCalledTimes(1));
    expect(onClose).toHaveBeenCalledTimes(1);
    expect(useToastStore.getState().toasts).toEqual(expect.arrayContaining([
      expect.objectContaining({ message: 'Đã xong', type: 'success' }),
    ]));
    view.unmount();
  });
});
