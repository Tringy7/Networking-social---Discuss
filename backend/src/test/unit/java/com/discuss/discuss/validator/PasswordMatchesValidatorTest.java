package com.discuss.discuss.validator;

import com.discuss.discuss.dto.auth.RegisterRequestDTO;
import com.discuss.discuss.utils.annotation.auth.PasswordMatchesValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordMatchesValidatorTest {
    final PasswordMatchesValidator validator = new PasswordMatchesValidator();
    @ParameterizedTest @CsvSource({"same,same", ",same", "same,"})
    void shouldAcceptMatchingPasswordsOrDeferMissingFieldsToRequiredValidation(String password, String confirmation) {
        var dto = new RegisterRequestDTO();
        dto.setPassword(password);
        dto.setConfirmPassword(confirmation);
        assertThat(validator.isValid(dto, null)).isTrue();
    }
    @Test void shouldAttachMismatchToConfirmationField() {
        var context = mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
        when(context.getDefaultConstraintMessageTemplate()).thenReturn("password mismatch");
        var dto = new RegisterRequestDTO();
        dto.setPassword("correct-password");
        dto.setConfirmPassword("different-password");
        assertThat(validator.isValid(dto, context)).isFalse();
        verify(context).disableDefaultConstraintViolation();
        verify(context.buildConstraintViolationWithTemplate("password mismatch")).addPropertyNode("confirmPassword");
    }
}
