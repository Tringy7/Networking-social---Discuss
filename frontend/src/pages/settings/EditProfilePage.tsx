import React, { useEffect, useRef, useState } from 'react';
import { useAuthStore } from '../../store/useAuthStore';
import { useToastStore } from '../../store/useToastStore';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import Avatar from '../../components/ui/Avatar';
import EntityBanner from '../../components/ui/EntityBanner';
import ImageCropEditor from '../../components/profile/ImageCropEditor';
import { Camera, Check } from 'lucide-react';

type CropKind = 'avatar' | 'banner';

export const EditProfilePage: React.FC = () => {
  const { user, updateProfile, uploadAvatar, uploadBanner } = useAuthStore();
  const { addToast } = useToastStore();
  const initializedForUserId = useRef<string | null>(null);

  const [displayName, setDisplayName] = useState(user?.displayName || '');
  const [bio, setBio] = useState(user?.bio || '');
  const [location, setLocation] = useState(user?.location || '');
  const [website, setWebsite] = useState(user?.website || '');
  const [occupation, setOccupation] = useState(user?.occupation || '');
  const [interests, setInterests] = useState(user?.interests || '');
  const [dateOfBirth, setDateOfBirth] = useState(user?.dateOfBirth || '');
  const [gender, setGender] = useState(user?.gender || '');
  const [avatarUrl, setAvatarUrl] = useState(user?.avatarUrl || '');
  const [bannerUrl, setBannerUrl] = useState(user?.bannerUrl || '');
  const [isLoading, setIsLoading] = useState(false);
  const [cropKind, setCropKind] = useState<CropKind | null>(null);

  useEffect(() => {
    if (!user) {
      initializedForUserId.current = null;
      setDisplayName('');
      setBio('');
      setLocation('');
      setWebsite('');
      setOccupation('');
      setInterests('');
      setDateOfBirth('');
      setGender('');
      setAvatarUrl('');
      setBannerUrl('');
      return;
    }
    if (initializedForUserId.current === user.id) return;
    initializedForUserId.current = user.id;
    setDisplayName(user?.displayName || '');
    setBio(user?.bio || '');
    setLocation(user?.location || '');
    setWebsite(user?.website || '');
    setOccupation(user?.occupation || '');
    setInterests(user?.interests || '');
    setDateOfBirth(user?.dateOfBirth || '');
    setGender(user?.gender || '');
    setAvatarUrl(user?.avatarUrl || '');
    setBannerUrl(user?.bannerUrl || '');
  }, [user]);

  const handleAvatarChange = () => {
    setCropKind('avatar');
  };

  const handleBannerChange = () => {
    setCropKind('banner');
  };

  const closeCropEditor = () => {
    setCropKind(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isLoading) return;
    setIsLoading(true);
    try {
      await updateProfile({
        displayName: displayName.trim(),
        bio: bio.trim(),
        location: location.trim(),
        website: website.trim(),
        occupation: occupation.trim(),
        interests: interests.trim(),
        dateOfBirth,
        gender: gender || undefined,
      });
      addToast('Cập nhật hồ sơ cá nhân thành công!', 'success');
    } catch (error: unknown) {
      addToast(error instanceof Error ? error.message : 'Không thể cập nhật hồ sơ cá nhân.', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6 text-left">
      <div className="space-y-1">
        <h2 className="text-lg font-semibold text-[var(--text-primary)]">Chỉnh sửa hồ sơ cá nhân</h2>
        <p className="text-sm text-[var(--text-secondary)]">Thêm thông tin để mọi người hiểu hơn về bạn. Bạn có thể chọn từng mục được hiển thị trong phần Quyền riêng tư.</p>
      </div>

      {/* Media previews */}
      <div className="space-y-3">
        <label className="text-sm font-semibold text-[var(--text-secondary)] block">Ảnh bìa & Ảnh đại diện</label>
        
        <EntityBanner src={bannerUrl} alt="Ảnh bìa xem trước" variant="user" className="entity-banner--preview">
          <button
            type="button"
            onClick={handleBannerChange}
            disabled={isLoading}
            aria-label="Chọn ảnh bìa mới"
            className="profile-cover-button group focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)] disabled:cursor-wait"
          >
            <span className="profile-cover-feedback" aria-hidden="true" />
            <span className="entity-cover-edit-label"><Camera className="h-4 w-4" />{bannerUrl ? 'Thay ảnh bìa' : 'Thêm ảnh bìa'}</span>
          </button>
        </EntityBanner>

        {/* Click the avatar itself to choose a replacement. */}
        <div className="flex items-center gap-4 -mt-10 sm:-mt-12 pl-4 relative z-10">
          <button
            type="button"
            onClick={handleAvatarChange}
            disabled={isLoading}
            aria-label="Chọn ảnh đại diện mới"
            className="group relative cursor-pointer rounded-full disabled:cursor-wait"
          >
            <Avatar src={avatarUrl} alt={displayName} size="xl" className="border-4 border-[var(--bg-surface)]" />
            <span className="absolute inset-1 flex items-center justify-center rounded-full bg-black/0 text-white transition-colors group-hover:bg-black/45 group-focus-visible:bg-black/45">
              <Camera className="h-6 w-6 opacity-0 transition-opacity group-hover:opacity-100 group-focus-visible:opacity-100" />
            </span>
          </button>
        </div>
        <p className="text-xs leading-relaxed text-[var(--text-muted)]">Ảnh ngang 4:1. Giữ nội dung chính ở giữa để hiển thị tốt trên điện thoại.</p>
      </div>

      {/* Form fields */}
      <div className="space-y-4">
        <Input
          label="Tên hiển thị (Display Name)"
          value={displayName}
          onChange={(e) => setDisplayName(e.target.value)}
          placeholder="Ví dụ: Nguyễn Văn A"
          maxLength={50}
          required
        />

        {/* Bio with counter */}
        <div className="space-y-1.5">
          <div className="flex items-center justify-between">
            <label className="text-sm font-semibold text-[var(--text-secondary)]">Tiểu sử</label>
            <span className="text-xs text-[var(--text-muted)]">{bio.length}/500</span>
          </div>
          <textarea
            rows={3}
            maxLength={500}
            value={bio}
            onChange={(e) => setBio(e.target.value)}
            placeholder="Giới thiệu bản thân, chuyên môn và sở thích của bạn..."
            className="w-full rounded-xl border border-[var(--border-color)] bg-[var(--bg-main)] p-3 text-sm text-[var(--text-primary)] placeholder-[var(--text-muted)] outline-none transition-colors focus:border-[var(--color-orange)] focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)]"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <Input
            label="Địa điểm / Tỉnh thành"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
            maxLength={100}
            placeholder="TP. Hồ Chí Minh, Việt Nam"
          />

          <Input
            label="Ngày sinh"
            type="date"
            value={dateOfBirth}
            onChange={(e) => setDateOfBirth(e.target.value)}
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <Input
            label="Website / liên kết cá nhân"
            type="url"
            value={website}
            onChange={(e) => setWebsite(e.target.value)}
            maxLength={255}
            placeholder="https://example.com"
          />
          <Input
            label="Nghề nghiệp / chuyên môn"
            value={occupation}
            onChange={(e) => setOccupation(e.target.value)}
            maxLength={100}
            placeholder="Ví dụ: Lập trình viên Frontend"
          />
        </div>

        <div className="space-y-1.5">
          <label htmlFor="profile-interests" className="text-sm font-semibold text-[var(--text-secondary)]">Sở thích và chủ đề quan tâm</label>
          <textarea
            id="profile-interests"
            rows={2}
            maxLength={300}
            value={interests}
            onChange={(e) => setInterests(e.target.value)}
            placeholder="Ví dụ: Java, thiết kế sản phẩm, đọc sách"
            className="w-full rounded-xl border border-[var(--border-color)] bg-[var(--bg-main)] p-3 text-sm text-[var(--text-primary)] placeholder-[var(--text-muted)] outline-none transition-colors focus:border-[var(--color-orange)] focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)]"
          />
          <p className="text-xs text-[var(--text-muted)]">Ngăn cách các chủ đề bằng dấu phẩy.</p>
        </div>

        <div className="rounded-xl border border-[var(--border-color)] bg-[var(--bg-main)] p-3">
          <p className="text-sm font-semibold text-[var(--text-secondary)]">Email tài khoản</p>
          <p className="mt-1 break-all text-sm text-[var(--text-primary)]">{user?.email || 'Chưa có email'}</p>
          <p className="mt-1 text-xs text-[var(--text-muted)]">Email chỉ hiển thị công khai khi bạn bật quyền trong Cài đặt → Quyền riêng tư.</p>
        </div>

        <div className="space-y-1.5">
          <label htmlFor="profile-gender" className="text-sm font-semibold text-[var(--text-secondary)]">Giới tính</label>
          <select
            id="profile-gender"
            value={gender}
            onChange={(e) => setGender(e.target.value)}
            className="profile-gender-select w-full rounded-xl border border-[var(--border-color)] bg-[var(--bg-main)] p-2.5 text-sm text-[var(--text-primary)] outline-none transition-colors focus:border-[var(--color-orange-ink)] focus-visible:ring-2 focus-visible:ring-[var(--focus-ring)] cursor-pointer"
          >
            {(!user?.gender || gender === '') && <option value="">Chưa chọn</option>}
            <option value="Nam">Nam</option>
            <option value="Nữ">Nữ</option>
            <option value="Khác">Khác</option>
            <option value="Không muốn tiết lộ">Không muốn tiết lộ</option>
          </select>
        </div>
      </div>

      {/* Submit / Cancel Buttons */}
      <div className="flex flex-wrap items-center justify-end gap-3 pt-4">
        <Button
          type="button"
          variant="ghost"
          size="md"
          disabled={isLoading}
          onClick={() => {
            setDisplayName(user?.displayName || '');
            setBio(user?.bio || '');
            setLocation(user?.location || '');
            setWebsite(user?.website || '');
            setOccupation(user?.occupation || '');
            setInterests(user?.interests || '');
            setDateOfBirth(user?.dateOfBirth || '');
            setGender(user?.gender || '');
            addToast('Đã khôi phục các giá trị ban đầu', 'info');
          }}
        >
          Hủy bỏ
        </Button>
        <Button
          type="submit"
          variant="primary"
          size="md"
          isLoading={isLoading}
          leftIcon={<Check className="w-4 h-4" />}
        >
          Lưu thay đổi
        </Button>
      </div>
      <ImageCropEditor
        kind={cropKind || 'avatar'}
        isOpen={Boolean(cropKind)}
        isSaving={isLoading}
        onClose={closeCropEditor}
        onSave={async (file) => {
          if (!cropKind) return;
          setIsLoading(true);
          try {
            if (cropKind === 'avatar') {
              await uploadAvatar(file);
              setAvatarUrl(useAuthStore.getState().user?.avatarUrl || '');
            } else {
              await uploadBanner(file);
              setBannerUrl(useAuthStore.getState().user?.bannerUrl || '');
            }
            addToast(`Đã cập nhật ${cropKind === 'avatar' ? 'ảnh đại diện' : 'ảnh bìa'}.`, 'success');
          } catch (error: unknown) {
            addToast(error instanceof Error ? error.message : 'Không thể cập nhật ảnh.', 'error');
            throw error;
          } finally {
            setIsLoading(false);
          }
        }}
      />
    </form>
  );
};

export default EditProfilePage;
