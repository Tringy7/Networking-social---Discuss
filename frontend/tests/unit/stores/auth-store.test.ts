import { beforeEach, describe, expect, it, vi } from 'vitest';

const services = vi.hoisted(() => ({
  login: vi.fn(), loginSocial: vi.fn(), getMe: vi.fn(), register: vi.fn(),
  verifyEmail: vi.fn(), logout: vi.fn(), updateProfile: vi.fn(), updatePrivacy: vi.fn(),
}));

vi.mock('../../../src/services', () => ({
  authService: {
    login: services.login, loginSocial: services.loginSocial, register: services.register,
    verifyEmail: services.verifyEmail, logout: services.logout,
  },
  userService: {
    getMe: services.getMe, updateProfile: services.updateProfile, updatePrivacy: services.updatePrivacy,
  },
}));

import { ApiError } from '../../../src/services/apiClient';
import { useAuthStore } from '../../../src/store/useAuthStore';

const response = (overrides: Record<string, unknown> = {}) => ({
  id: 7, username: 'alice', email: 'alice@example.test', role: 'USER', status: 'ACTIVE',
  createdAt: '2026-01-01T00:00:00Z', profile: { displayName: 'Alice', gender: 'FEMALE' },
  privacySettings: { showLocation: true, showDateOfBirth: false },
  reputation: { score: 12 },
  ...overrides,
});

describe('useAuthStore session and registration state', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    useAuthStore.getState().clearSession();
    useAuthStore.setState({
      registrationDraft: { username: '', displayName: '', email: '', password: '', confirmPassword: '', agreeTerms: false },
      authStatus: 'INITIALIZING',
    });
  });

  it('merges registration drafts and clears them after use', () => {
    useAuthStore.getState().updateRegistrationDraft({ username: ' alice ', email: 'a@example.test' });
    useAuthStore.getState().updateRegistrationDraft({ agreeTerms: true });
    expect(useAuthStore.getState().registrationDraft).toMatchObject({ username: ' alice ', email: 'a@example.test', agreeTerms: true });

    useAuthStore.getState().clearRegistrationDraft();
    expect(useAuthStore.getState().registrationDraft).toEqual({
      username: '', displayName: '', email: '', password: '', confirmPassword: '', agreeTerms: false,
    });
  });

  it('skips profile requests when there is no persisted login session', async () => {
    await useAuthStore.getState().retrySessionInitialization();
    expect(services.getMe).not.toHaveBeenCalled();
    expect(useAuthStore.getState()).toMatchObject({ user: null, activeRole: 'GUEST', isAuthenticated: false, authStatus: 'UNAUTHENTICATED' });
  });

  it('restores a persisted session and maps API profile fields', async () => {
    localStorage.setItem('discuss_auth_session', 'true');
    services.getMe.mockResolvedValue(response());

    await useAuthStore.getState().retrySessionInitialization();

    expect(useAuthStore.getState()).toMatchObject({
      user: { id: '7', username: 'alice', displayName: 'Alice', gender: 'Nữ', karma: 12, privacy: { showLocation: true } },
      activeRole: 'USER', isAuthenticated: true, authStatus: 'AUTHENTICATED',
    });
  });

  it('clears an expired session but preserves retryability after a temporary error', async () => {
    localStorage.setItem('discuss_auth_session', 'true');
    services.getMe.mockRejectedValueOnce(new ApiError('UNAUTHORIZED', 401, 'expired'));
    await useAuthStore.getState().retrySessionInitialization();
    expect(useAuthStore.getState()).toMatchObject({ user: null, authStatus: 'UNAUTHENTICATED', isAuthenticated: false });

    localStorage.setItem('discuss_auth_session', 'true');
    services.getMe.mockRejectedValueOnce(new Error('network unavailable'));
    await useAuthStore.getState().retrySessionInitialization();
    expect(useAuthStore.getState().authStatus).toBe('ERROR');

    services.getMe.mockResolvedValueOnce(response());
    await useAuthStore.getState().retrySessionInitialization();
    expect(useAuthStore.getState().authStatus).toBe('AUTHENTICATED');
  });

  it('completes login by fetching the profile and leaves failed login state visible', async () => {
    services.login.mockResolvedValue(undefined);
    services.getMe.mockResolvedValueOnce(response());
    await useAuthStore.getState().login('alice', 'password');
    expect(services.login).toHaveBeenCalledWith('alice', 'password');
    expect(useAuthStore.getState()).toMatchObject({ isAuthenticated: true, authStatus: 'AUTHENTICATED', user: { id: '7' } });

    services.login.mockResolvedValue(undefined);
    services.getMe.mockRejectedValueOnce(new Error('profile service unavailable'));
    await expect(useAuthStore.getState().login('alice', 'password')).rejects.toThrow('profile service unavailable');
    expect(useAuthStore.getState().authStatus).toBe('ERROR');
  });
});
