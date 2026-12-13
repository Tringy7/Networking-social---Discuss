import { Bell, ClipboardList, HardDrive, MessageSquare, MessagesSquare, Settings, Tag } from 'lucide-react';

export const adminModules = [
  { path: 'comments', group: 'data', label: 'Bình luận', icon: MessageSquare, columns: ['Nội dung', 'Tác giả', 'Bài viết', 'Trạng thái'] },
  { path: 'tags', group: 'data', label: 'Thẻ chủ đề', icon: Tag, columns: ['Tên thẻ', 'Slug', 'Số bài viết'] },
  { path: 'media', group: 'data', label: 'Tệp đính kèm', icon: HardDrive, columns: ['Tên tệp', 'Loại', 'Dung lượng', 'Người tải lên'] },
  { path: 'chat', group: 'operations', label: 'Tin nhắn', icon: MessagesSquare, columns: ['Cuộc hội thoại', 'Số thành viên', 'Hoạt động gần nhất'] },
  { path: 'activity', group: 'operations', label: 'Nhật ký quản trị', icon: ClipboardList, columns: ['Quản trị viên', 'Hành động', 'Đối tượng', 'Thời điểm'] },
  { path: 'notifications', group: 'settings', label: 'Thông báo', icon: Bell, columns: ['Tiêu đề', 'Đối tượng nhận', 'Trạng thái', 'Ngày gửi'] },
  { path: 'settings', group: 'settings', label: 'Cấu hình hệ thống', icon: Settings, columns: ['Thiết lập', 'Giá trị', 'Cập nhật lần cuối'] },
].map(module => ({ ...module, to: '/admin/' + module.path }));
