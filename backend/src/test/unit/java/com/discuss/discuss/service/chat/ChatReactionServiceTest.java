package com.discuss.discuss.service.chat;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.exception.chat.*;
import com.discuss.discuss.repository.chat.MessageReactionRepository;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatReactionServiceTest {
    private final UserService users = mock(UserService.class);
    private final MessageReactionRepository reactions = mock(MessageReactionRepository.class);
    private final ChatAccess access = mock(ChatAccess.class);
    private final ChatChangePublisher changes = mock(ChatChangePublisher.class);
    private final ChatMessageStore store = mock(ChatMessageStore.class);
    private final ChatReactionService service = new ChatReactionService(users, reactions, access, changes, store);
    private final ChatRequest request = new ChatRequest();

    @BeforeEach
    void context() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        request.setSenderId(1L);
        request.setRecipientId(2L);
        when(access.lockConversationForMember(3L, 1L)).thenReturn(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"LIKE", "LOVE", "LAUGH", "WOW", "SAD", "CELEBRATE"})
    void updateMessageReactionStoresSupportedReactionForCurrentUser(String code) {
        service.updateMessageReaction(3L, 4L, code);
        verify(reactions).save(argThat(r -> r.getMessageId().equals(4L) && r.getUserId().equals(1L) && r.getEmoji().equals(code)));
        verify(store).requireVisibleMessage(3L, 4L, 1L);
        verify(changes).publishConversationChange(request);
    }

    @Test
    void updateMessageReactionRejectsUnsupportedCodeWithoutSaving() {
        assertThatExceptionOfType(ChatException.class).isThrownBy(() -> service.updateMessageReaction(3L, 4L, "UNKNOWN"))
                .extracting(ChatException::getError).isEqualTo(ChatErrorCode.UNSUPPORTED_REACTION);
        verify(reactions, never()).save(any());
        verifyNoInteractions(changes);
    }

    @Test
    void updateMessageReactionNullDeletesOnlyTheActorsReaction() {
        var own = new MessageReaction();
        own.setUserId(1L);
        var peer = new MessageReaction();
        peer.setUserId(2L);
        when(reactions.findByMessageIdInOrderById(List.of(4L))).thenReturn(List.of(own, peer));
        service.updateMessageReaction(3L, 4L, null);
        verify(reactions).delete(own);
        verify(reactions, never()).delete(peer);
    }
}
