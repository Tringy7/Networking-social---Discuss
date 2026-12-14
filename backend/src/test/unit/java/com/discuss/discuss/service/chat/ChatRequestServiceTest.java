package com.discuss.discuss.service.chat;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.exception.chat.*;
import com.discuss.discuss.repository.chat.*;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatRequestServiceTest {
    private final ConversationRepository conversations = mock(ConversationRepository.class);
    private final ConversationMemberRepository members = mock(ConversationMemberRepository.class);
    private final ChatRequestRepository requests = mock(ChatRequestRepository.class);
    private final ChatMessageService messages = mock(ChatMessageService.class);
    private final UserService users = mock(UserService.class);
    private final ChatRateLimit limits = mock(ChatRateLimit.class);
    private final ChatAccess access = mock(ChatAccess.class);
    private final ChatChangePublisher changes = mock(ChatChangePublisher.class);
    private final ChatConversationService threads = mock(ChatConversationService.class);
    private final ChatMessageStore store = mock(ChatMessageStore.class);
    private final ChatPrivacyService privacy = mock(ChatPrivacyService.class);
    private final ChatRequestService service = new ChatRequestService(conversations, members, requests, messages,
            users, limits, access, changes, threads, store, privacy);

    @Test
    void openConversationAndSendMessageRejectsSelfMessaging() {
        var user = User.builder().id(1L).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(users.getActiveByUsername("alice")).thenReturn(user);
        assertThatExceptionOfType(ChatException.class)
                .isThrownBy(() -> service.openConversationAndSendMessage("alice", "Hello", 7L))
                .extracting(ChatException::getError).isEqualTo(ChatErrorCode.CANNOT_MESSAGE_SELF);
        verifyNoInteractions(conversations, messages, store);
    }

    @Test
    void openConversationAndSendMessageReusesExistingDirectConversation() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(users.getActiveByUsername("bob")).thenReturn(User.builder().id(2L).build());
        var conversation = new Conversation();
        conversation.setId(3L);
        when(conversations.findByDirectKey("1:2")).thenReturn(Optional.of(conversation));
        service.openConversationAndSendMessage("bob", "Hello", 7L);
        verify(messages).sendMessage(3L, "Hello", 7L, null, java.util.List.of());
        verify(conversations, never()).save(any());
        verifyNoInteractions(limits, privacy);
    }

    @Test
    void openConversationAndSendMessageHonorsPeerPrivacyBeforeCreatingConversation() {
        var peer = User.builder().id(2L).build();
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(users.getActiveByUsername("bob")).thenReturn(peer);
        assertThatExceptionOfType(ChatException.class)
                .isThrownBy(() -> service.openConversationAndSendMessage("bob", "Hello", 7L))
                .extracting(ChatException::getError).isEqualTo(ChatErrorCode.MESSAGING_UNAVAILABLE);
        verify(conversations, never()).save(any());
        verifyNoInteractions(members, requests, store, changes);
    }

    @Test
    void openConversationAndSendMessageCreatesAcceptedConversationWithBothParticipants() {
        var peer = User.builder().id(2L).build();
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(users.getActiveByUsername("bob")).thenReturn(peer);
        when(privacy.allowsNewConversations(peer)).thenReturn(true);
        when(conversations.save(any())).thenAnswer(c -> { Conversation v=c.getArgument(0); v.setId(3L); return v; });
        when(members.save(any())).thenAnswer(c -> c.getArgument(0));
        service.openConversationAndSendMessage("bob", "Hello", 7L);
        verify(members).save(argThat(m -> m.getUserId().equals(1L) && m.getConversationId().equals(3L)));
        verify(members).save(argThat(m -> m.getUserId().equals(2L) && m.getConversationId().equals(3L)));
        verify(requests).save(argThat(r -> r.getStatus() == ChatRequest.Status.ACCEPTED));
        verify(store).saveMessage(3L, 1L, "Hello", 7L);
        verify(changes).messageSent(any(ChatRequest.class));
    }

    @Test
    void decidePendingChatRequestLetsRecipientAcceptAndPublishesChange() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(2L).build());
        var request = new ChatRequest();
        request.setSenderId(1L);
        request.setRecipientId(2L);
        request.setStatus(ChatRequest.Status.PENDING);
        when(access.lockConversationParticipants(3L)).thenReturn(request);
        service.decidePendingChatRequest(3L, ChatRequest.Status.ACCEPTED);
        assertThat(request.getStatus()).isEqualTo(ChatRequest.Status.ACCEPTED);
        verify(changes).publishConversationChange(request);
    }
}
