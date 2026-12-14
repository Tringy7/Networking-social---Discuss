import React, { useEffect, useState } from 'react';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import { chatService } from '../../services/chatService';
import type { PrivacySettings } from '../../types';
import Button from '../../components/ui/Button';
import { Lock, Check, RotateCcw } from 'lucide-react';

const DEFAULT_VISIBILITY: PrivacySettings = {
  showDateOfBirth: true,
  showLocation: true,
  showBio: true,
  showEmail: false,
  showGender: true,
  showWebsite: true,
  showOccupation: true,
  showInterests: true,
  showCommunities: true,
};

const PROFILE_VISIBILITY_OPTIONS: { key: keyof PrivacySettings; label: string; description: string }[] = [
  { key: 'showBio', label: 'Tiểu sử', description: 'Đoạn giới thiệu dưới tên hồ sơ.' },
  { key: 'showEmail', label: 'Email tài khoản', description: 'Email có thể được dùng để liên hệ; mặc định luôn ẩn.' },
  { key: 'showDateOfBirth', label: 'Ngày sinh', description: 'Ngày sinh đầy đủ trên trang cá nhân.' },
  { key: 'showGender', label: 'Giới tính', description: 'Thông tin giới tính trong phần giới thiệu.' },
  { key: 'showLocation', label: 'Địa điểm', description: 'Thành phố hoặc tỉnh thành bạn đã thêm.' },
  { key: 'showWebsite', label: 'Website cá nhân', description: 'Liên kết website hoặc trang cá nhân.' },
  { key: 'showOccupation', label: 'Nghề nghiệp / chuyên môn', description: 'Công việc hoặc lĩnh vực chuyên môn.' },
  { key: 'showInterests', label: 'Sở thích và chủ đề quan tâm', description: 'Các chủ đề bạn muốn mọi người biết.' },
  { key: 'showCommunities', label: 'Cộng đồng đã tham gia', description: 'Danh sách cộng đồng công khai bạn đang tham gia.' },
];

export const PrivacySettingsPage: React.FC = () => {
  const { user, updatePrivacy } = useAuthStore();
  const { addToast } = useToastStore();
  const [visibility, setVisibility] = useState<PrivacySettings>(user?.privacy ?? DEFAULT_VISIBILITY);
  const [isLoading, setIsLoading] = useState(false);
  const [chatPrivacy, setChatPrivacy] = useState<boolean>();
  const [savingChatPrivacy, setSavingChatPrivacy] = useState(false);

  useEffect(() => {
    let active = true;
    if (user?.id) chatService.getChatPrivacySettings().then(result => {
      if (active) setChatPrivacy(result.allowRequests);
    }).catch(() => { if (active) addToast('Không thể tải cài đặt nhắn tin.', 'error'); });
    return () => { active = false; };
  }, [user?.id, addToast]);

  useEffect(() => {
    if (user) setVisibility({ ...DEFAULT_VISIBILITY, ...user.privacy });
  }, [user?.id, user?.privacy]);

  async function toggleChatPrivacy() {
    if (chatPrivacy === undefined || savingChatPrivacy) return;
    setSavingChatPrivacy(true);
    try {
      await chatService.updateChatPrivacySettings(!chatPrivacy);
      setChatPrivacy(!chatPrivacy);
    } catch {
      addToast('Không thể cập nhật cài đặt nhắn tin.', 'error');
    } finally {
      setSavingChatPrivacy(false);
    }
  }

  const savedVisibility = user?.privacy;
  const hasChanges = Boolean(user) && PROFILE_VISIBILITY_OPTIONS.some(({ key }) => savedVisibility?.[key] !== visibility[key]);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isLoading || !hasChanges) return;
    setIsLoading(true);
    try {
      const changes = Object.fromEntries(PROFILE_VISIBILITY_OPTIONS
        .filter(({ key }) => savedVisibility?.[key] !== visibility[key])
        .map(({ key }) => [key, visibility[key]])) as Partial<PrivacySettings>;
      await updatePrivacy(changes);
      addToast('Cài đặt quyền riêng tư đã được lưu thành công!', 'success');
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Không thể lưu cài đặt quyền riêng tư.', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <form onSubmit={handleSave} className="space-y-6 text-left">
      <div className="space-y-1">
        <h2 className="text-lg font-semibold text-[var(--text-primary)] flex items-center gap-2">
          <Lock className="w-5 h-5 text-[var(--color-orange-ink)]" />
          <span>Quyền riêng tư & Bảo mật</span>
        </h2>
        <p className="text-sm text-[var(--text-secondary)]">
          Chọn thông tin nào được hiển thị trên hồ sơ công khai. Email được ẩn cho đến khi bạn chủ động bật.
        </p>
      </div>

      <section className="setting-group space-y-4 rounded-xl border border-[var(--border-color)] p-4" aria-labelledby="profile-visibility-heading">
        <div className="space-y-1">
          <h3 id="profile-visibility-heading" className="font-semibold text-[var(--text-primary)]">Thông tin hồ sơ</h3>
          <p className="text-xs text-[var(--text-secondary)]">Các thay đổi chỉ áp dụng cho người xem hồ sơ của bạn.</p>
        </div>
        <div className="divide-y divide-[var(--border-color)]">
          {PROFILE_VISIBILITY_OPTIONS.map(({ key, label, description }) => (
            <div key={key} className="flex items-center justify-between gap-4 py-3 first:pt-0 last:pb-0">
              <span className="space-y-0.5">
                <span id={`${key}-label`} className="block text-sm font-semibold text-[var(--text-primary)]">Hiển thị {label.toLocaleLowerCase('vi-VN')}</span>
                <span id={`${key}-description`} className="block text-xs text-[var(--text-secondary)]">{description}</span>
              </span>
              <button type="button" role="switch" aria-checked={visibility[key]}
                aria-labelledby={`${key}-label`} aria-describedby={`${key}-description`}
                disabled={isLoading} onClick={() => setVisibility(current => ({ ...current, [key]: !current[key] }))}
                className={`flex h-6 w-12 shrink-0 items-center rounded-full p-1 transition-colors disabled:cursor-wait disabled:opacity-50 ${
                  visibility[key] ? 'bg-[var(--color-orange)]' : 'bg-[var(--bg-elevated)]'
                }`}>
                <span aria-hidden="true" className={`size-4 rounded-full bg-white transition-transform ${visibility[key] ? 'translate-x-6' : ''}`} />
              </button>
            </div>
          ))}
        </div>
      </section>

      <section className="setting-group flex items-center justify-between gap-4 rounded-xl border border-[var(--border-color)] p-4">
        <span className="space-y-0.5">
          <span id="chat-privacy-label" className="block text-sm font-semibold text-[var(--text-primary)]">Cho phép người khác bắt đầu trò chuyện</span>
          <span id="chat-privacy-description" className="block text-xs text-[var(--text-secondary)]">Cho phép người chưa trò chuyện với bạn gửi lời nhắn đầu tiên.</span>
        </span>
        <button type="button" role="switch" aria-checked={chatPrivacy ?? false}
          aria-labelledby="chat-privacy-label" aria-describedby="chat-privacy-description"
          disabled={chatPrivacy === undefined || savingChatPrivacy} aria-busy={savingChatPrivacy}
          onClick={() => void toggleChatPrivacy()}
          className={`flex h-6 w-12 shrink-0 items-center rounded-full p-1 transition-colors disabled:opacity-50 ${
            chatPrivacy ? 'bg-[var(--color-orange)]' : 'bg-[var(--bg-elevated)]'
          }`}>
          <span aria-hidden="true" className={`size-4 rounded-full bg-white transition-transform ${chatPrivacy ? 'translate-x-6' : ''}`} />
        </button>
      </section>

      <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
        <button type="button" onClick={() => setVisibility(DEFAULT_VISIBILITY)} disabled={isLoading}
          className="flex items-center gap-1.5 text-xs text-[var(--text-muted)] transition-colors hover:text-[var(--text-primary)] disabled:opacity-50">
          <RotateCcw className="w-3.5 h-3.5" />
          <span>Khôi phục mặc định</span>
        </button>
        <Button type="submit" variant="primary" size="md" disabled={!hasChanges} isLoading={isLoading} leftIcon={<Check className="w-4 h-4" />}>
          Lưu cài đặt quyền riêng tư
        </Button>
      </div>
    </form>
  );
};

export default PrivacySettingsPage;
