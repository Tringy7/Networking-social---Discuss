import apiClient, { API_BASE_URL } from './apiClient';

export type RequestStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';
export interface ChatThread {
  id: number;
  peer: string;
  peerDisplayName?: string | null;
  peerAvatar?: string | null;
  status: RequestStatus;
  incoming: boolean;
  blocked: boolean;
  blockedByMe: boolean;
  online: boolean;
  unread: number;
  pinned: boolean;
  hidden: boolean;
  muted: boolean;
  peerReadThrough?: number;
  preview?: { mine: boolean; text: string | null; recalled: boolean; createdAt: string } | null;
}
export interface ChatEntry {
  id: number;
  mine: boolean;
  text: string | null;
  createdAt: string;
  replyToId: number | null;
  editedAt: string | null;
  recalled: boolean;
  read: boolean;
  attachments: { id: number; filename: string; contentType: string }[];
  reactions: { emoji: string; mine: boolean }[];
}

export const chatService = {
  subscribeToChatEvents: () => {
    const url = new URL(API_BASE_URL.replace(/\/$/, '') + '/chat/events', window.location.href);
    url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';
    return new WebSocket(url);
  },
  listConversations: () => apiClient.get<ChatThread[]>('/chat'),
  getConversation: (id: number) => apiClient.get<ChatThread>(`/chat/${id}`),
  getMessageHistory: (id: number, before?: number) => apiClient.get<ChatEntry[]>(`/chat/${id}/messages${before ? `?before=${before}` : ''}`),
  openConversationAndSendMessage: (username: string, text: string, clientId: number) =>
    apiClient.post<ChatThread>('/chat/requests', { username, text, clientId }),
  sendMessageWithAttachments: (id: number, text: string, clientId: number, files: File[], replyToId?: number) => {
    const body = new FormData();
    body.set('text', text);
    body.set('clientId', String(clientId));
    if (replyToId) body.set('replyToId', String(replyToId));
    files.forEach(file => body.append('files', file));
    return apiClient.post<ChatEntry>(`/chat/${id}/messages`, body);
  },
  getMessageAttachmentUrl: (id: number, messageId: number, attachmentId: number, download = false) =>
    `${API_BASE_URL.replace(/\/$/, '')}/chat/${id}/messages/${messageId}/attachments/${attachmentId}${download ? '?download=true' : ''}`,
  setMessageReaction: (id: number, messageId: number, code: string) =>
    apiClient.put<void>(`/chat/${id}/messages/${messageId}/reaction`, { emoji: code }),
  removeMessageReaction: (id: number, messageId: number) => apiClient.delete<void>(`/chat/${id}/messages/${messageId}/reaction`),
  editMessage: (id: number, messageId: number, text: string) =>
    apiClient.patch<void>(`/chat/${id}/messages/${messageId}`, { text }),
  hideMessageForCurrentUser: (id: number, messageId: number) => apiClient.delete<void>(`/chat/${id}/messages/${messageId}`),
  clearHistoryForCurrentUser: (id: number) => apiClient.delete<void>(`/chat/${id}/messages`),
  recallMessageForEveryone: (id: number, messageId: number) => apiClient.delete<void>(`/chat/${id}/messages/${messageId}/content`),
  markConversationAsRead: (id: number, through: number) => apiClient.put<void>(`/chat/${id}/read`, { through }),
  updateConversationPreferences: (id: number, patch: Partial<Pick<ChatThread, 'pinned' | 'hidden' | 'muted'>>) =>
    apiClient.patch<ChatThread>(`/chat/${id}/preferences`, patch),
  blockUserForChat: (username: string) => apiClient.put<void>(`/chat/blocks/${encodeURIComponent(username)}`),
  unblockUserForChat: (username: string) => apiClient.delete<void>(`/chat/blocks/${encodeURIComponent(username)}`),
  getChatPrivacySettings: () => apiClient.get<{ allowRequests: boolean }>('/chat/privacy'),
  updateChatPrivacySettings: (allowRequests: boolean) => apiClient.put<void>('/chat/privacy', { allowRequests }),
};
