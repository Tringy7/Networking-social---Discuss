import { describe, expect, it } from 'vitest';
import { getPasswordStrength } from '../../src/pages/auth/RegisterPage';

describe('getPasswordStrength', () => {
  it('evaluates empty, weak, fair, good, and strong passwords', () => {
    expect(getPasswordStrength('')).toEqual({ score: 0, label: '', tone: 'weak' });
    expect(getPasswordStrength('abc')).toEqual({ score: 1, label: 'Yếu', tone: 'weak' });
    expect(getPasswordStrength('abcdefgh1')).toEqual({ score: 2, label: 'Trung bình', tone: 'fair' });
    expect(getPasswordStrength('Abcdefgh1')).toEqual({ score: 3, label: 'Khá', tone: 'good' });
    expect(getPasswordStrength('Abcdefgh1@')).toEqual({ score: 4, label: 'Mạnh', tone: 'strong' });
  });
});
