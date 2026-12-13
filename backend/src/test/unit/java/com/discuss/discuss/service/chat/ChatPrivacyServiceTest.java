package com.discuss.discuss.service.chat;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.exception.chat.*;
import com.discuss.discuss.repository.UserPrivacySettingsRepository;
import com.discuss.discuss.repository.chat.*;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatPrivacyServiceTest {
    private final ConversationRepository conversations = mock(ConversationRepository.class);
    private final UserBlockRepository blocks = mock(UserBlockRepository.class);
    private final UserService users = mock(UserService.class);
    private final UserPrivacySettingsRepository privacy = mock(UserPrivacySettingsRepository.class);
    private final ChatAccess access = mock(ChatAccess.class);
    private final ChatChangePublisher changes = mock(ChatChangePublisher.class);
    private final ChatPrivacyService service = new ChatPrivacyService(conversations, blocks, users, privacy, access, changes);
    private final User user = User.builder().id(1L).build();

    @Test
    void allowsNewConversationsDefaultsToTrueWithoutSettings() {
        when(users.getCurrentUser()).thenReturn(user);
        assertThat(service.allowsNewConversations()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void allowsNewConversationsReturnsExplicitPreference(boolean allowed) {
        when(privacy.findByUser(user)).thenReturn(Optional.of(UserPrivacySettings.builder().allowChatRequests(allowed).build()));
        assertThat(service.allowsNewConversations(user)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void updateIncomingChatPreferenceCreatesCurrentUsersSettings(boolean allowed) {
        when(users.getCurrentUser()).thenReturn(user);
        service.updateIncomingChatPreference(allowed);
        verify(access).lockActiveUser(1L);
        verify(privacy).save(argThat(p -> p.getUser() == user && p.getAllowChatRequests() == allowed));
    }

    @Test
    void setUserBlockedCreatesBlockForCurrentUserAndPeer() {
        pairContext();
        service.setUserBlocked("bob", true);
        verify(blocks).save(argThat(b -> b.getBlockerId().equals(1L) && b.getBlockedId().equals(2L)));
    }

    @Test
    void setUserBlockedDoesNotDuplicateExistingBlock() {
        pairContext();
        when(blocks.findByBlockerIdAndBlockedId(1L, 2L)).thenReturn(Optional.of(new UserBlock()));
        service.setUserBlocked("bob", true);
        verify(blocks, never()).save(any());
    }

    @Test
    void setUserBlockedFalseDeletesOnlyCurrentUsersBlock() {
        pairContext();
        var block = new UserBlock();
        when(blocks.findByBlockerIdAndBlockedId(1L, 2L)).thenReturn(Optional.of(block));
        service.setUserBlocked("bob", false);
        verify(blocks).delete(block);
    }

    @Test
    void setUserBlockedRejectsSelfWithoutDatabaseMutation() {
        when(users.getCurrentUser()).thenReturn(user);
        when(users.getByUsername("alice")).thenReturn(user);
        assertThatExceptionOfType(ChatException.class).isThrownBy(() -> service.setUserBlocked("alice", true))
                .extracting(ChatException::getError).isEqualTo(ChatErrorCode.CANNOT_BLOCK_SELF);
        verifyNoInteractions(blocks, conversations, access, changes);
    }

    private void pairContext() {
        when(users.getCurrentUser()).thenReturn(user);
        when(users.getByUsername("bob")).thenReturn(User.builder().id(2L).build());
    }
}
