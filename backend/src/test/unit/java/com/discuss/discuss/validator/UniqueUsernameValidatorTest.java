package com.discuss.discuss.validator;

import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.utils.annotation.auth.UniqueUsernameValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UniqueUsernameValidatorTest {
    final UserRepository users = mock(UserRepository.class);
    final UniqueUsernameValidator validator = new UniqueUsernameValidator(users);
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" ", "\t"})
    void shouldDelegateMissingValueValidationWithoutQueryingDatabase(String value) {
        assertThat(validator.isValid(value, null)).isTrue();
        verifyNoInteractions(users);
    }
    @Test void shouldRejectActiveUsernameAfterTrimming() {
        when(users.existsByUsernameAndStatus("alice", UserStatus.ACTIVE)).thenReturn(true);
        assertThat(validator.isValid(" alice ", null)).isFalse();
        verify(users).existsByUsernameAndStatus("alice", UserStatus.ACTIVE);
    }
    @Test void shouldAllowUsernameWithoutAnActiveAccount() {
        when(users.existsByUsernameAndStatus("alice", UserStatus.ACTIVE)).thenReturn(false);
        assertThat(validator.isValid("alice", null)).isTrue();
    }
}
