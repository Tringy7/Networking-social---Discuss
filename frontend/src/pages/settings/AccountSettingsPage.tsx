import React, { useCallback, useState } from 'react';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import LoginSessions from '../../components/settings/LoginSessions';
import ChangePasswordDialog from '../../components/auth/ChangePasswordDialog';
import Button from '../../components/ui/Button';
import GoogleSignInButton from '../../components/auth/GoogleSignInButton';
import { authService } from '../../services';
import { KeyRound, LogOut, CheckCircle2, Link2, X, Unlink } from 'lucide-react';

export const AccountSettingsPage: React.FC = () => {
  const { user, logout } = useAuthStore();
  const { addToast } = useToastStore();

  const [isPasswordModalOpen, setIsPasswordModalOpen] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);
  const [isLinkingGoogle, setIsLinkingGoogle] = useState(false);
  const [showGoogleLink, setShowGoogleLink] = useState(false);
  const handleGoogleLink = useCallback(async (credential: string) => {
    setIsLinkingGoogle(true);
    try {
      const result = await authService.linkGoogle(credential);
      if (user) useAuthStore.setState({ user: { ...user, googleEmail: result.data?.googleEmail } });
      setShowGoogleLink(false);
      addToast('Đã liên kết tài khoản Google.', 'success');
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Không thể liên kết tài khoản Google.', 'error');
    } finally {
      setIsLinkingGoogle(false);
    }
  }, [addToast, user]);

  const handleUnlinkGoogle = async () => {
    if (!window.confirm('Gỡ liên kết Google khỏi tài khoản DISCUSS này?')) return;
    setIsLinkingGoogle(true);
    try {
      await authService.unlinkGoogle();
      if (user) useAuthStore.setState({ user: { ...user, googleEmail: null } });
      addToast('Đã gỡ liên kết Google.', 'success');
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Không thể gỡ liên kết Google.', 'error');
    } finally {
      setIsLinkingGoogle(false);
    }
  };
  const handleLogout = async () => {
    setIsLoggingOut(true);
    try {
      await logout();
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Đăng xuất thất bại.', 'error');
    } finally {
      setIsLoggingOut(false);
    }
  };

  return (
    <div className="space-y-6 text-left">
      <div className="space-y-1">
        <h2 className="text-lg font-semibold text-[var(--text-primary)] flex items-center gap-2">
          <KeyRound className="w-5 h-5 text-[var(--color-orange-ink)]" />
          <span>Tài khoản & Đăng nhập</span>
        </h2>
        <p className="text-sm text-[var(--text-secondary)]">
          Quản lý thông tin đăng nhập, bảo mật mật khẩu và các phiên truy cập của bạn.
        </p>
      </div>

      {/* Account credentials */}
      <div className="space-y-4">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="setting-group space-y-1">
            <span className="text-xs text-[var(--text-muted)] font-semibold">Tên đăng nhập</span>
            <div className="text-sm font-semibold text-[var(--text-primary)]">@{user?.username}</div>
            <p className="text-xs text-[var(--text-muted)]">Tên định danh cố định trong hệ thống.</p>
          </div>

          <div className="setting-group space-y-1">
            <span className="text-xs text-[var(--text-muted)] font-semibold">Email liên kết</span>
            <div className="text-sm font-semibold text-[var(--text-primary)]">{user?.email}</div>
            <p className="text-xs text-[var(--color-success)] flex items-center gap-1 font-medium">
              <CheckCircle2 className="w-3 h-3" /> Đã xác thực
            </p>
          </div>
        </div>

        {/* Change password button */}
        <div className="setting-group flex items-center justify-between gap-4">
          <div>
            <h4 className="text-xs sm:text-sm font-semibold text-[var(--text-primary)]">Mật khẩu tài khoản</h4>
            <p className="text-xs text-[var(--text-secondary)]">{user?.provider === 'GOOGLE' ? 'Tài khoản này đăng nhập bằng Google.' : 'Đổi mật khẩu bằng mã xác nhận gửi qua email.'}</p>
          </div>
          {user?.provider === 'LOCAL' && (
            <Button variant="secondary" size="sm" onClick={() => setIsPasswordModalOpen(true)}>
              Đổi mật khẩu
            </Button>
          )}
        </div>

        {/* Linked providers */}
        <div className="setting-group space-y-3">
          <h4 className="text-xs sm:text-sm font-semibold text-[var(--text-primary)]">Nhà cung cấp đăng nhập liên kết</h4>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <svg className="w-5 h-5" viewBox="0 0 24 24">
                <path
                  fill="#EA4335"
                  d="M12 5c1.6 0 3 .6 4.1 1.6l3.1-3.1C17.3 1.7 14.8 1 12 1 7.5 1 3.7 3.6 1.9 7.3l3.7 2.9C6.5 7.4 9 5 12 5z"
                />
                <path
                  fill="#4285F4"
                  d="M23.5 12.3c0-.8-.1-1.6-.2-2.3H12v4.5h6.5c-.3 1.5-1.1 2.8-2.4 3.7l3.7 2.9c2.2-2 3.7-5 3.7-8.8z"
                />
                <path
                  fill="#FBBC05"
                  d="M5.6 14.8c-.2-.7-.4-1.5-.4-2.3 0-.8.1-1.6.4-2.3L1.9 7.3C.7 9.7 0 12.3 0 15s.7 5.3 1.9 7.7l3.7-2.9z"
                />
                <path
                  fill="#34A853"
                  d="M12 23c3.2 0 6-1.1 8-3l-3.7-2.9c-1.1.7-2.5 1.2-4.3 1.2-3 0-5.5-2-6.4-4.8L1.9 16.4C3.7 20.1 7.5 23 12 23z"
                />
              </svg>
              <div>
                <div className="text-xs font-semibold text-[var(--text-primary)]">Google Account</div>
                <div className="text-xs text-[var(--text-muted)]">{user?.googleEmail || (user?.provider === 'GOOGLE' ? user.email : 'Tài khoản Google')}</div>
              </div>
            </div>
            {user?.googleEmail || user?.provider === 'GOOGLE' ? (
              <div className="flex items-center gap-2">
                <span className="text-xs font-semibold text-[var(--color-success)] bg-[var(--color-success)]/15 px-2.5 py-1 rounded-full">
                  Đã liên kết
                </span>
                {user?.provider === 'LOCAL' && (
                  <Button
                    type="button"
                    variant="ghost"
                    size="sm"
                    isLoading={isLinkingGoogle}
                    onClick={handleUnlinkGoogle}
                    leftIcon={<Unlink className="w-4 h-4" />}
                  >
                    Gỡ liên kết
                  </Button>
                )}
              </div>
            ) : user?.provider === 'LOCAL' ? (
              <Button
                type="button"
                variant="secondary"
                size="sm"
                onClick={() => {
                  setShowGoogleLink((visible) => !visible);
                }}
                leftIcon={showGoogleLink ? <X className="w-4 h-4" /> : <Link2 className="w-4 h-4" />}
              >
                {showGoogleLink ? 'Hủy' : 'Liên kết'}
              </Button>
            ) : (
              <span className="text-xs text-[var(--text-muted)]">Chưa rõ</span>
            )}
          </div>
          {user?.provider === 'GOOGLE' && !user.googleEmail && (
            <p className="text-xs text-[var(--text-muted)]">Google là phương thức đăng nhập duy nhất của tài khoản này.</p>
          )}
          {showGoogleLink && !user?.googleEmail && user?.provider !== 'GOOGLE' && (
            <div className="pt-2 space-y-2">
              <p className="text-xs text-[var(--text-secondary)]">
                Chọn tài khoản Google cần liên kết; email đăng nhập DISCUSS hiện tại vẫn được giữ nguyên.
              </p>
              <GoogleSignInButton
                buttonText="continue_with"
                disabled={isLinkingGoogle}
                onCredential={handleGoogleLink}
              />
            </div>
          )}
        </div>

        <LoginSessions />
      </div>

      {/* Logout button */}
      <div className="pt-4">
        <Button
          variant="danger"
          size="md"
          onClick={handleLogout}
          isLoading={isLoggingOut}
          leftIcon={<LogOut className="w-4 h-4" />}
        >
          Đăng xuất khỏi thiết bị này
        </Button>
      </div>

      {isPasswordModalOpen && (
        <ChangePasswordDialog email={user?.email} onClose={() => setIsPasswordModalOpen(false)} />
      )}
    </div>
  );
};

export default AccountSettingsPage;
