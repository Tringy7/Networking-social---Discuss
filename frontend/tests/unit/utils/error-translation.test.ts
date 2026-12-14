import { describe, expect, it } from 'vitest';
import {
  translateApiErrorMessage,
  translateApiFieldErrors,
  translateValidationMessage,
} from '../../../src/utils/errorTranslation.js';

describe('translateValidationMessage', () => {
  it.each([
    ['must not be blank', 'Không được để trống.'],
    ['username must be at least 3 characters', 'Tên đăng nhập phải có ít nhất 3 ký tự.'],
    ['Password must be at most 72 characters', 'Mật khẩu chỉ được dài tối đa 72 ký tự.'],
    ['must be between 2 and 8', 'Độ dài phải từ 2 đến 8 ký tự.'],
    ['request validation failed', 'Một số thông tin chưa hợp lệ. Vui lòng kiểm tra lại.'],
  ])('translates %s', (message, expected) => {
    expect(translateValidationMessage(message)).toBe(expected);
  });

  it('preserves Vietnamese, trims whitespace, and safely handles non-string values and control characters', () => {
    expect(translateValidationMessage('  Vui lòng thử lại  ')).toBe('Vui lòng thử lại');
    expect(translateValidationMessage(null)).toBeNull();
    expect(translateValidationMessage('bad\u0000message')).toBe('Thông tin chưa hợp lệ. Vui lòng kiểm tra lại.');
  });
});

describe('translateApiFieldErrors', () => {
  it('translates string messages while preserving non-string values and invalid containers', () => {
    const errors = { username: 'must not be blank', count: 4 };
    expect(translateApiFieldErrors(errors)).toEqual({ username: 'Không được để trống.', count: 4 });
    expect(translateApiFieldErrors(null)).toBeNull();
    expect(translateApiFieldErrors(['must not be blank'])).toEqual(['must not be blank']);
  });
});

describe('translateApiErrorMessage', () => {
  it('prefers known error codes, then localized messages, fallback, and HTTP status', () => {
    expect(translateApiErrorMessage('raw', 'ACCOUNT_LOCKED', 500, 'fallback')).toContain('khóa');
    expect(translateApiErrorMessage('raw', 'INVALID_CREDENTIALS', 500)).toBe('Tài khoản hoặc mật khẩu không đúng.');
    expect(translateApiErrorMessage('unmapped English error', null, 404, 'fallback')).toBe('fallback');
    expect(translateApiErrorMessage('', null, 404)).toBe('Không tìm thấy nội dung yêu cầu.');
    expect(translateApiErrorMessage('', null, 999)).toBe('Đã xảy ra lỗi. Vui lòng thử lại.');
    expect(translateApiErrorMessage('Lỗi do người dùng', null, 500)).toBe('Lỗi do người dùng');
  });
});
