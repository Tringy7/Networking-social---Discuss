package com.discuss.discuss.service.user;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.user.*;
import com.discuss.discuss.service.media.MinioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserSearchServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final MinioService minio = mock(MinioService.class);
    private final UserSearchService service = new UserSearchService(users, new UserSpecifications(), minio);
    private final PageRequest pageable = PageRequest.of(0, 10);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void searchReturnsEmptyWithoutDatabaseLookupForBlankQuery(String query) {
        assertThat(service.searchUsers(query, pageable)).isEmpty();
        verifyNoInteractions(users, minio);
    }

    @Test
    void searchUsesUsernameWhenProfileIsMissing() {
        var user = User.builder().id(1L).username("alice").build();
        when(users.findAll(any(Specification.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(user)));
        assertThat(service.searchUsers(" alice ", pageable).getContent()).singleElement().satisfies(dto -> {
            assertThat(dto.username()).isEqualTo("alice");
            assertThat(dto.displayName()).isEqualTo("alice");
            assertThat(dto.avatarUrl()).isNull();
        });
    }

    @Test
    void searchReturnsProfileDisplayNameBioAndPublicAvatar() {
        var user = User.builder().id(1L).username("alice").profile(UserProfile.builder()
                .displayName("Alice Nguyen").bio("Hello").avatar("users/a.webp").build()).build();
        when(users.findAll(any(Specification.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(user)));
        when(minio.buildFileUrl("users/a.webp")).thenReturn("https://media.example.test/a.webp");
        assertThat(service.searchUsers("alice", pageable).getContent()).singleElement().satisfies(dto -> {
            assertThat(dto.displayName()).isEqualTo("Alice Nguyen");
            assertThat(dto.bio()).isEqualTo("Hello");
            assertThat(dto.avatarUrl()).isEqualTo("https://media.example.test/a.webp");
        });
    }
}
