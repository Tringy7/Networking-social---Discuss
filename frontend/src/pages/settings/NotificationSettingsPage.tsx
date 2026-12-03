import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BellRing, FileText, MessageCircle, MessagesSquare, Users } from 'lucide-react';
import CommunityNotificationToggle from '../../components/community/CommunityNotificationToggle';
import Button from '../../components/ui/Button';
import { communityService } from '../../services';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationPreferences, type NotificationGroup } from '../../store/useNotificationPreferences';
import { useNotificationStore } from '../../store/useNotificationStore';
import { useToastStore } from '../../store/useToastStore';
import type { Community } from '../../types';

const groups = [
  { id: 'community', icon: Users, label: 'Hoạt động cộng đồng', detail: 'Tham gia cộng đồng, yêu cầu thành viên và kết quả xét duyệt.' },
  { id: 'chat', icon: MessageCircle, label: 'Tin nhắn Chat', detail: 'Chỉ báo tin nhắn mới trên thanh điều hướng và cửa sổ chat.' },
  { id: 'comments', icon: MessagesSquare, label: 'Bình luận và phản hồi', detail: 'Bình luận trên bài của bạn và phản hồi cho bình luận của bạn.' },
  { id: 'posts', icon: FileText, label: 'Bài viết mới', detail: 'Bài mới trong các cộng đồng bạn đã bật thông báo.' },
  { id: 'system', icon: BellRing, label: 'Cập nhật hệ thống', detail: 'Trạng thái báo cáo và cảnh báo do hệ thống gửi.' },
] as const;

export default function NotificationSettingsPage() {
  const username = useAuthStore((state) => state.user?.username);
  const userId = useAuthStore(state => state.user?.id);
  const preferences = useNotificationPreferences(state => userId ? state.accounts[userId] : undefined);
  const setEnabled = useNotificationPreferences(state => state.setEnabled);
  const toast = useToastStore(state => state.addToast);
  const [showCommunities, setShowCommunities] = useState(false);
  const [communities, setCommunities] = useState<Community[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    if (!username || !showCommunities) return;
    let active = true;
    setLoading(true);
    setError('');
    communityService.mine()
      .then((items) => {
        if (active) setCommunities([...new Map(items.map((item) => [item.name, item])).values()]);
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Không thể tải cộng đồng của bạn.');
      })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [username, attempt, showCommunities]);

  function changeGroup(group: NotificationGroup, enabled: boolean) {
    if (!userId) return;
    setEnabled(userId, group, enabled);
    if (group === 'chat') return;
    const notifications = useNotificationStore.getState();
    notifications.clear();
    void notifications.hydrate().catch(() => toast('Không thể làm mới danh sách thông báo.', 'error'));
  }

  return (
    <section className="space-y-4 text-left">
      <header>
        <h2 className="text-lg font-semibold">Tùy chọn thông báo</h2>
        <p className="text-sm text-[var(--text-secondary)]">Chọn nhóm thông báo hiển thị trên trình duyệt này.</p>
      </header>
      <ul className="divide-y divide-[var(--border-color)] rounded-[var(--radius-card)] border border-[var(--border-color)]">
        {groups.map(({ id, icon: Icon, label, detail }) => {
          const enabled = preferences?.[id] !== false;
          return <li key={id} className="flex items-center gap-3 p-3 sm:px-4">
            <Icon size={18} className="shrink-0 text-[var(--social-accent-ink)]" aria-hidden="true" />
            <div className="min-w-0 flex-1"><h3 className="text-sm font-semibold">{label}</h3>
              <p className="text-xs text-[var(--text-secondary)]">{detail}</p></div>
            <button type="button" role="switch" aria-checked={enabled} aria-label={label}
              disabled={!userId} onClick={() => changeGroup(id, !enabled)}
              className={`inline-flex h-6 w-11 shrink-0 items-center rounded-full border border-[var(--border-color)] p-0.5 transition-colors ${enabled ? 'bg-[var(--social-accent)]' : 'bg-[var(--bg-elevated)]'}`}>
              <span className={`size-4 rounded-full transition-transform ${enabled ? 'translate-x-5 bg-white' : 'bg-[var(--text-muted)]'}`} />
            </button>
          </li>;
        })}
      </ul>
      <Button type="button" variant="secondary" size="sm" aria-expanded={showCommunities}
        onClick={() => setShowCommunities(open => !open)}>Cài đặt bài mới theo cộng đồng</Button>

      {showCommunities && (loading ? <p role="status" className="text-sm">Đang tải cộng đồng…</p> : error ? (
        <div className="space-y-2">
          <p role="alert" className="text-sm">{error}</p>
          <Button variant="secondary" size="sm" onClick={() => setAttempt((value) => value + 1)}>Thử lại</Button>
        </div>
      ) : communities.length === 0 ? (
        <p className="text-sm">Bạn chưa tham gia cộng đồng nào. <Link to="/explore" className="underline">Khám phá cộng đồng</Link></p>
      ) : (
        <ul className="space-y-2">
          {communities.map((community) => (
            <li key={community.name} className="setting-group flex flex-wrap items-center justify-between gap-3">
              <Link to={'/c/' + encodeURIComponent(community.name)} className="break-all text-sm font-semibold hover:underline">
                {community.displayName || 'c/' + community.name}
              </Link>
              <CommunityNotificationToggle name={community.name} />
            </li>
          ))}
        </ul>
      ))}
    </section>
  );
}
