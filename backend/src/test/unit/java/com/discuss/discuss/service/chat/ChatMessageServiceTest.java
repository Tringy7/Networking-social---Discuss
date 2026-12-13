package com.discuss.discuss.service.chat;

import com.discuss.discuss.dto.chat.ChatMessageResponseDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.exception.chat.*;
import com.discuss.discuss.mapper.chat.ChatMapper;
import com.discuss.discuss.repository.chat.*;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatMessageServiceTest {
    private final ChatMapper mapper = mock(ChatMapper.class);
    private final MessageRepository messages = mock(MessageRepository.class);
    private final UserService users = mock(UserService.class);
    private final ChatRateLimit limits = mock(ChatRateLimit.class);
    private final MessageAttachmentRepository attachments = mock(MessageAttachmentRepository.class);
    private final MessageReactionRepository reactions = mock(MessageReactionRepository.class);
    private final ChatAccess access = mock(ChatAccess.class);
    private final ChatAttachmentService storage = mock(ChatAttachmentService.class);
    private final ChatChangePublisher changes = mock(ChatChangePublisher.class);
    private final ChatMessageStore store = mock(ChatMessageStore.class);
    private final ChatMessageService service = new ChatMessageService(mapper, messages, users, limits,
            attachments, reactions, access, storage, changes, store);
    private final ChatRequest request = new ChatRequest();
    private final Message message = new Message();

    private void context() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        request.setConversationId(3L);
        request.setSenderId(1L);
        request.setRecipientId(2L);
        when(access.lockConversationForMember(3L, 1L)).thenReturn(request);
        message.setId(4L);
        message.setConversationId(3L);
        message.setSenderId(1L);
        message.setBody("Original");
    }

    @Test
    void sendMessagePersistsNewMessageAndPublishesChange() {
        context();
        when(store.saveMessage(3L, 1L, "Hello", 7L)).thenReturn(message);
        var response = new ChatMessageResponseDTO();
        when(mapper.toMessage(message, 1L, 0L, List.of(), List.of())).thenReturn(response);
        assertThat(service.sendMessage(3L, "Hello", 7L, null, List.of())).isSameAs(response);
        verify(access).requirePairNotBlocked(1L, 2L);
        verify(limits).acquire(1L, "messages", 60);
        verify(changes).messageSent(request);
    }

    @Test
    void sendMessageReusesClientIdWithoutInsertingOrPublishingAgain() {
        context();
        when(messages.findByConversationIdAndSenderIdAndClientId(3L, 1L, "7")).thenReturn(Optional.of(message));
        when(access.requirePeerMembership(request, 1L)).thenReturn(new ConversationMember());
        when(attachments.findByMessageIdInOrderById(List.of(4L))).thenReturn(List.of());
        when(reactions.findByMessageIdInOrderById(List.of(4L))).thenReturn(List.of());
        var response = new ChatMessageResponseDTO();
        when(mapper.toMessage(message, 1L, 0L, List.of(), List.of())).thenReturn(response);
        assertThat(service.sendMessage(3L, "Hello", 7L, null, List.of())).isSameAs(response);
        verifyNoInteractions(store, storage, limits, changes);
    }

    @Test
    void sendMessageRejectsEmptyTextWithoutFiles() {
        context();
        assertError(() -> service.sendMessage(3L, " ", 7L, null, List.of()), ChatErrorCode.EMPTY_MESSAGE);
        verifyNoInteractions(store, storage, changes);
    }

    @Test
    void sendMessageRejectsMoreThanFourAttachmentsBeforeStoring() {
        context();
        var file = new MockMultipartFile("files", new byte[]{1});
        assertError(() -> service.sendMessage(3L, "Hello", 7L, null, List.of(file, file, file, file, file)),
                ChatErrorCode.INVALID_ATTACHMENTS);
        verifyNoInteractions(store, storage, changes);
    }

    @Test
    void sendMessageRequiresReplyTargetToBeVisibleBeforeInserting() {
        context();
        doThrow(new ChatException(ChatErrorCode.MESSAGE_NOT_FOUND)).when(store).requireVisibleMessage(3L, 9L, 1L);
        assertError(() -> service.sendMessage(3L, "Reply", 7L, 9L, List.of()), ChatErrorCode.MESSAGE_NOT_FOUND);
        verify(store, never()).saveMessage(anyLong(), anyLong(), anyString(), anyLong());
        verifyNoInteractions(changes);
    }

    @Test
    void editMessageChangesOwnedVisibleTextAndPublishesEvent() {
        context();
        when(store.findMessage(3L, 4L)).thenReturn(message);
        when(access.requireChatRequest(3L)).thenReturn(request);
        service.editMessage(3L, 4L, " Updated ");
        assertThat(message.getBody()).isEqualTo("Updated");
        assertThat(message.getEditedAt()).isNotNull();
        verify(changes).publishConversationChange(request);
    }

    @Test
    void editMessageRejectsAnotherSendersMessage() {
        context();
        message.setSenderId(2L);
        when(store.findMessage(3L, 4L)).thenReturn(message);
        assertError(() -> service.editMessage(3L, 4L, "Updated"), ChatErrorCode.MESSAGE_OWNER_REQUIRED);
        assertThat(message.getBody()).isEqualTo("Original");
        verifyNoInteractions(changes);
    }

    @Test
    void editMessageRejectsRecalledMessage() {
        context();
        message.setRecalledAt(Instant.now());
        when(store.findMessage(3L, 4L)).thenReturn(message);
        assertError(() -> service.editMessage(3L, 4L, "Updated"), ChatErrorCode.MESSAGE_UNAVAILABLE);
        verifyNoInteractions(changes);
    }

    @Test
    void recallMessageRecordsRecallOnlyOnce() {
        context();
        when(store.findMessage(3L, 4L)).thenReturn(message);
        when(access.requireChatRequest(3L)).thenReturn(request);
        service.recallMessage(3L, 4L);
        var firstRecall = message.getRecalledAt();
        service.recallMessage(3L, 4L);
        assertThat(firstRecall).isNotNull();
        assertThat(message.getRecalledAt()).isEqualTo(firstRecall);
        verify(changes, times(1)).publishConversationChange(request);
    }

    @Test
    void hideMessageForCurrentUserIsIdempotentAndDoesNotHideForPeer() {
        context();
        when(store.findMessage(3L, 4L)).thenReturn(message);
        service.hideMessageForCurrentUser(3L, 4L);
        service.hideMessageForCurrentUser(3L, 4L);
        assertThat(message.getHiddenFor()).containsExactly(1L);
        verify(changes, times(1)).publishConversationChange(1L, 3L);
    }

    @Test
    void getMessageHistoryChecksMembershipAndAvoidsAttachmentQueriesForEmptyHistory() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(access.requireChatRequest(3L)).thenReturn(request);
        when(access.requirePeerMembership(request, 1L)).thenReturn(new ConversationMember());
        when(messages.findByConversationIdAndIdLessThanOrderByIdDesc(3L, 100L, PageRequest.of(0, 30))).thenReturn(List.of());
        assertThat(service.getMessageHistory(3L, 100L)).isEmpty();
        verify(access).requireConversationMember(3L, 1L);
        verifyNoInteractions(attachments, reactions, mapper);
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, ChatErrorCode error) {
        assertThatExceptionOfType(ChatException.class).isThrownBy(action)
                .extracting(ChatException::getError).isEqualTo(error);
    }
}
