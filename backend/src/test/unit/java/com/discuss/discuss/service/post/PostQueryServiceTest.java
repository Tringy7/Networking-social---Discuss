package com.discuss.discuss.service.post;

import com.discuss.discuss.dto.post.PostResponseDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.PostRepository;
import com.discuss.discuss.service.post.*;
import com.discuss.discuss.service.community.*;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostQueryServiceTest {
    private final PostRepository repository = mock(PostRepository.class);
    private final UserService users = mock(UserService.class);
    private final CommunitySupport communities = mock(CommunitySupport.class);
    private final CommunityAuthorizationService authorization = mock(CommunityAuthorizationService.class);
    private final PostSupport support = mock(PostSupport.class);
    private final PostSpecifications specifications = mock(PostSpecifications.class);
    private final PostQueryService service = new PostQueryService(repository, users, communities,
            authorization, support, new PageMapper(), specifications);
    private final User user = User.builder().id(1L).build();
    private final Post post = Post.builder().id(3L).build();
    private final Specification<Post> filter = (r, q, cb) -> cb.conjunction();

    @Test
    void listBuildsFeedForCurrentViewerAndMapsResponses() {
        when(users.getCurrentUserOrNull()).thenReturn(user);
        when(specifications.buildFeedSpecification(user, null, null, "latest", "java")).thenReturn(filter);
        when(repository.findAll(eq(filter), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(post)));
        var response = mock(PostResponseDTO.class);
        when(support.toResponse(post, user)).thenReturn(response);
        assertThat(service.listPosts(null, null, "latest", 0, 10, "java").getContent()).containsExactly(response);
    }

    @Test
    void listRejectsPrivateCommunityFeedWithoutMembershipBeforeQueryingPosts() {
        when(users.getCurrentUserOrNull()).thenReturn(user);
        var community = Community.builder().visibility(CommunityVisibility.PRIVATE).build();
        when(communities.getCommunityByNameAndStatusActive("private")).thenReturn(community);
        doThrow(new CommunityException(CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED))
                .when(authorization).requireMembership(community, user);
        assertThatExceptionOfType(CommunityException.class)
                .isThrownBy(() -> service.listPosts("private", null, "latest", 0, 10, null));
        verifyNoInteractions(repository, specifications);
    }

    @Test
    void listSavedScopesSpecificationToCurrentAccountAndSearch() {
        when(users.getCurrentUser()).thenReturn(user);
        when(specifications.buildSavedSpecification(user, "title")).thenReturn(filter);
        when(repository.findAll(eq(filter), any(Pageable.class))).thenReturn(Page.empty());
        assertThat(service.listSaved(0, 10, "title").getContent()).isEmpty();
        verify(specifications).buildSavedSpecification(user, "title");
    }

    @Test
    void listTrashReturnsRestoreEligibilityAndStableDeletionOrder() {
        when(users.getCurrentUser()).thenReturn(user);
        when(specifications.buildTrashSpecification(user)).thenReturn(filter);
        var page = PageRequest.of(0, 10, Sort.by("deletedAt").descending().and(Sort.by("id").descending()));
        when(repository.findAll(filter, page)).thenReturn(new PageImpl<>(List.of(post)));
        when(support.canRestore(post, user)).thenReturn(true);
        assertThat(service.listTrash(0, 10).getContent()).singleElement()
                .satisfies(dto -> assertThat(dto.canRestore()).isTrue());
    }

    @Test
    void getPostChecksReadPermissionBeforeReturningResponse() {
        when(users.getCurrentUserOrNull()).thenReturn(user);
        when(support.findPublished(3L)).thenReturn(post);
        var response = mock(PostResponseDTO.class);
        when(support.toResponse(post, user)).thenReturn(response);
        assertThat(service.getPost(3L)).isSameAs(response);
        verify(support).requireRead(post, user);
    }

    @Test
    void listForAdminUsesNormalizedCommunityAndManagementFilters() {
        var page = PageRequest.of(0, 10);
        when(users.getCurrentUser()).thenReturn(user);
        when(communities.normalize(" JAVA ")).thenReturn("java");
        when(specifications.buildManagementSpecification(PostStatus.DELETED, "java", "title")).thenReturn(filter);
        when(repository.findAll(filter, page)).thenReturn(Page.empty(page));
        assertThat(service.listForAdmin(page, PostStatus.DELETED, " JAVA ", "title").getContent()).isEmpty();
        verify(specifications).buildManagementSpecification(PostStatus.DELETED, "java", "title");
    }

    @Test
    void getForAdminReturnsPostWithoutPublishedOnlyRestriction() {
        when(repository.findById(3L)).thenReturn(Optional.of(post));
        when(users.getCurrentUser()).thenReturn(user);
        var response = mock(PostResponseDTO.class);
        when(support.toResponse(post, user)).thenReturn(response);
        assertThat(service.getForAdmin(3L)).isSameAs(response);
    }

    @Test
    void countAllReturnsTotalPostCount() {
        when(repository.count()).thenReturn(15L);
        assertThat(service.countAll()).isEqualTo(15L);
    }
}
