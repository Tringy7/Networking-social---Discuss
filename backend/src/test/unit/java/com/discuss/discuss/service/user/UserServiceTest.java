package com.discuss.discuss.service.user;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.auth.*;
import com.discuss.discuss.exception.user.*;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.auth.JwtService;
import com.discuss.discuss.service.user.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final UserService service = new UserService(repository, mock(JwtService.class), new UserSpecifications());
    private final User user = User.builder().id(1L).username("alice").status(UserStatus.ACTIVE).build();

    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }

    @Test
    void getCurrentUserResolvesActiveAuthenticatedAccount() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("alice", null, List.of()));
        when(repository.findByUsername("alice")).thenReturn(Optional.of(user));
        assertThat(service.getCurrentUser()).isSameAs(user);
    }

    @Test
    void getCurrentUserRejectsMissingAuthentication() {
        SecurityContextHolder.clearContext();
        assertThatExceptionOfType(AuthException.class).isThrownBy(service::getCurrentUser)
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.INVALID_CREDENTIALS);
        verifyNoInteractions(repository);
    }

    @Test
    void getByIdReturnsAccount() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        assertThat(service.getById(1L)).isSameAs(user);
    }

    @Test
    void getByUsernameRejectsMissingAccount() {
        assertThatExceptionOfType(UserException.class).isThrownBy(() -> service.getByUsername("missing"))
                .extracting(UserException::getError).isEqualTo(UserErrorCode.USER_NOT_FOUND);
    }

    @Test
    void getActiveByUsernameReturnsActiveAccount() {
        when(repository.findByUsername("alice")).thenReturn(Optional.of(user));
        assertThat(service.getActiveByUsername("alice")).isSameAs(user);
    }

    @Test
    void requireStatusRejectsAccountInDifferentState() {
        assertThatExceptionOfType(UserException.class).isThrownBy(() -> service.requireStatus(user, UserStatus.LOCKED))
                .extracting(UserException::getError).isEqualTo(UserErrorCode.INVALID_USER_STATUS);
    }

    @Test
    void updateStatusChangesAndPersistsAccount() {
        service.updateStatus(user, UserStatus.LOCKED);
        assertThat(user.getStatus()).isEqualTo(UserStatus.LOCKED);
        verify(repository).save(user);
    }

    @Test
    void countAllReturnsTotalAccountCount() {
        when(repository.count()).thenReturn(9L);
        assertThat(service.countAll()).isEqualTo(9L);
    }

    @Test
    void countByStatusReturnsFilteredAccountCount() {
        when(repository.countByStatus(UserStatus.ACTIVE)).thenReturn(7L);
        assertThat(service.countByStatus(UserStatus.ACTIVE)).isEqualTo(7L);
    }

    @Test
    void findForManagementReturnsRequestedPage() {
        var pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(List.of(user), pageable, 1);
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        assertThat(service.findForManagement(pageable, UserStatus.ACTIVE, UserRole.USER, "alice")).isSameAs(page);
    }
}
