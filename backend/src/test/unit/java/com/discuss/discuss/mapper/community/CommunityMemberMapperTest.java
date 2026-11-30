package com.discuss.discuss.mapper.community;

import com.discuss.discuss.entity.CommunityMember;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserProfile;
import com.discuss.discuss.enums.CommunityRole;
import com.discuss.discuss.mapper.community.CommunityMemberMapper;
import com.discuss.discuss.service.community.CommunityInfoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CommunityMemberMapperTest {
    private final CommunityInfoService info = mock(CommunityInfoService.class);
    private final CommunityMemberMapper mapper = new CommunityMemberMapper(info);
    private final User user = User.builder().id(1L).username("alice").build();
    private final CommunityMember member = CommunityMember.builder().user(user).role(CommunityRole.MODERATOR)
            .joinedAt(LocalDateTime.of(2026, 1, 2, 3, 4)).build();

    @Test
    void toMemberDTOPreservesIdentityAndUsesUsernameWithoutProfile() {
        var result = mapper.toMemberDTO(member);
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getDisplayName()).isEqualTo("alice");
        assertThat(result.getRole()).isEqualTo(CommunityRole.MODERATOR);
        assertThat(result.getJoinedAt()).isEqualTo(member.getJoinedAt());
        assertThat(result.getAvatarUrl()).isNull();
        verifyNoInteractions(info);
    }

    @Test
    void toMemberDTOUsesProfileDisplayNameAndPublicAvatarUrl() {
        user.setProfile(UserProfile.builder().displayName("Alice Nguyen").avatar("users/avatar.webp").build());
        when(info.buildImageUrl("users/avatar.webp")).thenReturn("https://media.example.test/users/avatar.webp");
        var result = mapper.toMemberDTO(member);
        assertThat(result.getDisplayName()).isEqualTo("Alice Nguyen");
        assertThat(result.getAvatarUrl()).isEqualTo("https://media.example.test/users/avatar.webp");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void toMemberDTOFallsBackToUsernameForBlankProfileName(String name) {
        user.setProfile(UserProfile.builder().displayName(name).build());
        assertThat(mapper.toMemberDTO(member).getDisplayName()).isEqualTo("alice");
    }
}
