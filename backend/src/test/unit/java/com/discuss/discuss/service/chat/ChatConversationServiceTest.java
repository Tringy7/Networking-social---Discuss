package com.discuss.discuss.service.chat;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.mapper.chat.ChatMapper;
import com.discuss.discuss.repository.chat.*;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatConversationServiceTest {
    private final ChatMessageStore store = mock(ChatMessageStore.class);
    private final ConversationMemberRepository members = mock(ConversationMemberRepository.class);
    private final MessageRepository messages = mock(MessageRepository.class);
    private final UserBlockRepository blocks = mock(UserBlockRepository.class);
    private final UserService users = mock(UserService.class);
    private final ChatUpdates updates = mock(ChatUpdates.class);
    private final ChatAccess access = mock(ChatAccess.class);
    private final ChatChangePublisher changes = mock(ChatChangePublisher.class);
    private final MinioService minio = mock(MinioService.class);
    private final ChatConversationService service = new ChatConversationService(store, Mappers.getMapper(ChatMapper.class),
            members, messages, blocks, users, updates, access, changes, minio);
    private final ConversationMember membership = new ConversationMember();
    private final ChatRequest request = new ChatRequest();

    private void context() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        membership.setUserId(1L);
        membership.setConversationId(3L);
        request.setSenderId(1L);
        request.setRecipientId(2L);
        request.setConversationId(3L);
        when(access.lockConversationForMember(3L, 1L)).thenReturn(request);
        when(access.requireConversationMember(3L, 1L)).thenReturn(membership);
    }

    private void responseContext() {
        when(users.getById(2L)).thenReturn(User.builder().id(2L).username("bob").build());
        when(access.requirePeerMembership(request, 1L)).thenReturn(new ConversationMember());
    }

    @Test
    void markConversationAsReadAdvancesReadCursorAndPublishesReceipt() {
        context();
        membership.setReadThrough(5L);
        service.markConversationAsRead(3L, 8L);
        assertThat(membership.getReadThrough()).isEqualTo(8L);
        verify(store).findMessage(3L, 8L);
        verify(changes).read(request);
    }

    @Test
    void markConversationAsReadDoesNotMoveCursorBackwardsOrPublishDuplicateReceipt() {
        context();
        membership.setReadThrough(8L);
        service.markConversationAsRead(3L, 5L);
        assertThat(membership.getReadThrough()).isEqualTo(8L);
        verifyNoInteractions(changes);
    }

    @Test
    void updateConversationPreferencesUpdatesOnlyProvidedFieldsForCurrentMember() {
        context();
        responseContext();
        membership.setHidden(true);
        var result = service.updateConversationPreferences(3L, true, null, true);
        assertThat(membership.isPinned()).isTrue();
        assertThat(membership.isHidden()).isTrue();
        assertThat(membership.isMuted()).isTrue();
        assertThat(result.isPinned()).isTrue();
        verify(changes).publishConversationChange(1L, 3L);
    }

    @Test
    void getConversationChecksMembershipAndReturnsPeerInformation() {
        context();
        responseContext();
        when(access.requireChatRequest(3L)).thenReturn(request);
        var result = service.getConversation(3L);
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getPeer()).isEqualTo("bob");
        assertThat(result.isIncoming()).isFalse();
    }

    @Test
    void listConversationsReturnsOnlyCurrentUsersMemberships() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(members.findByUserId(1L)).thenReturn(List.of());
        assertThat(service.listConversations()).isEmpty();
        verifyNoInteractions(messages, blocks);
    }

    @Test
    void buildConversationResponseHidesRecalledPreviewText() {
        membership.setUserId(1L);
        membership.setConversationId(3L);
        request.setSenderId(1L);
        request.setRecipientId(2L);
        responseContext();
        var message = new Message();
        message.setSenderId(2L);
        message.setBody("Sensitive text");
        message.setRecalledAt(java.time.Instant.now());
        when(messages.findVisibleForPreview(eq(3L), eq(1L), any())).thenReturn(List.of(message));
        var result = service.buildConversationResponse(membership, request);
        assertThat(result.getPreview().recalled()).isTrue();
        assertThat(result.getPreview().text()).isNull();
    }
}
