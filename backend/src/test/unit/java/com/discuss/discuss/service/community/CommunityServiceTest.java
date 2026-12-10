package com.discuss.discuss.service.community;

import com.discuss.discuss.dto.community.*;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.mapper.community.*;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.service.community.*;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunityServiceTest {
    private final CommunityRepository repository = mock(CommunityRepository.class);
    private final CommunitySupport support = mock(CommunitySupport.class);
    private final CommunityInfoService info = mock(CommunityInfoService.class);
    private final CommunityMemberService members = mock(CommunityMemberService.class);
    private final UserService users = mock(UserService.class);
    private final CommunityAuthorizationService authorization = mock(CommunityAuthorizationService.class);
    private final CommunityMapper mapper = mock(CommunityMapper.class);
    private final CommunityMemberMapper memberMapper = mock(CommunityMemberMapper.class);
    private final NotificationEvents events = mock(NotificationEvents.class);
    private final CommunityService service = new CommunityService(repository, support, info, members, users,
            authorization, mapper, new PageMapper(), new CommunitySpecifications(), memberMapper, events);
    private final User owner = User.builder().id(1L).build();
    private final Community community = Community.builder().id(3L).name("java").owner(owner)
            .visibility(CommunityVisibility.PUBLIC).status(CommunityStatus.ACTIVE).build();
    private final PageRequest pageable = PageRequest.of(0, 10);

    @Test
    void createCommunityNormalizesNameDefaultsToPublicAndCreatesOwnerMembership() {
        var request = CreateCommunityRequestDTO.builder().name(" JAVA ").categoryId(5L).build();
        when(users.getCurrentUser()).thenReturn(owner);
        when(support.normalize(" JAVA ")).thenReturn("java");
        when(repository.saveAndFlush(any())).thenReturn(community);
        var details = new CommunityInfo();
        when(info.createCommunityInfo(community, request)).thenReturn(details);
        var result = new CommunityDetailResponseDTO();
        when(mapper.toDetail(community, details, 1L)).thenReturn(result);
        assertThat(service.createCommunity(request)).isSameAs(result);
        verify(repository).saveAndFlush(argThat(c -> c.getOwner() == owner && c.getName().equals("java")
                && c.getVisibility() == CommunityVisibility.PUBLIC && c.getStatus() == CommunityStatus.ACTIVE));
        verify(members).addOwner(community, owner);
    }

    @Test
    void createCommunityRejectsTakenNameBeforeSaving() {
        when(users.getCurrentUser()).thenReturn(owner);
        when(support.normalize("java")).thenReturn("java");
        when(support.checkExistsCommunityByName("java")).thenReturn(true);
        assertError(() -> service.createCommunity(CreateCommunityRequestDTO.builder().name("java").build()),
                CommunityErrorCode.COMMUNITY_NAME_TAKEN);
        verifyNoInteractions(repository, info, members);
    }

    @Test
    void createCommunityTranslatesDatabaseUniquenessConflict() {
        when(users.getCurrentUser()).thenReturn(owner);
        when(support.normalize("java")).thenReturn("java");
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));
        assertError(() -> service.createCommunity(CreateCommunityRequestDTO.builder().name("java").build()),
                CommunityErrorCode.COMMUNITY_NAME_TAKEN);
        verifyNoInteractions(info, members);
    }

    @Test
    void updateCommunityRequiresOwnerAndReturnsUpdatedInformation() {
        when(users.getCurrentUser()).thenReturn(owner);
        when(support.getActiveCommunityForMembership("java")).thenReturn(community);
        var request = new UpdateCommunityRequestDTO();
        var details = new CommunityInfo();
        when(info.updateInfo(community, request)).thenReturn(details);
        when(members.countActiveMembers(community)).thenReturn(4L);
        var response = new CommunityDetailResponseDTO();
        when(mapper.toDetail(community, details, 4L)).thenReturn(response);
        assertThat(service.updateCommunity("java", request)).isSameAs(response);
        verify(authorization).requireOwner(community, owner);
    }

    @Test
    void updateCommunityDoesNotWriteWhenOwnerPermissionIsDenied() {
        when(users.getCurrentUser()).thenReturn(owner);
        when(support.getActiveCommunityForMembership("java")).thenReturn(community);
        doThrow(new CommunityException(CommunityErrorCode.OWNER_REQUIRED)).when(authorization).requireOwner(community, owner);
        assertError(() -> service.updateCommunity("java", new UpdateCommunityRequestDTO()), CommunityErrorCode.OWNER_REQUIRED);
        verifyNoInteractions(info);
    }

    @Test
    void getCommunityMembersRequiresMembershipForPrivateCommunity() {
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(support.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        when(users.getCurrentUserOrNull()).thenReturn(owner);
        when(members.getCommunityMembers(community, CommunityRole.MODERATOR, pageable)).thenReturn(Page.empty(pageable));
        assertThat(service.getCommunityMembers(pageable, "java", CommunityRole.MODERATOR).getContent()).isEmpty();
        verify(authorization).requireMembership(community, owner);
    }

    @Test
    void getCommunityDetailShowsCurrentRoleAndPendingPrivateRequest() {
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(support.getCommunityByName("java")).thenReturn(community);
        when(users.getCurrentUserOrNull()).thenReturn(owner);
        when(mapper.toDetail(community, null, 0L)).thenReturn(new CommunityDetailResponseDTO());
        when(members.hasPendingJoinRequest(community, owner)).thenReturn(true);
        var result = service.getCommunityDetail("java");
        assertThat(result.getCurrentUserRole()).isNull();
        assertThat(result.isJoinRequestPending()).isTrue();
    }

    @Test
    void getCommunityDetailConcealsLockedPrivateCommunityFromNonOwner() {
        community.setVisibility(CommunityVisibility.PRIVATE);
        community.setStatus(CommunityStatus.BANED);
        when(support.getCommunityByName("java")).thenReturn(community);
        when(users.getCurrentUser()).thenReturn(User.builder().id(9L).build());
        assertError(() -> service.getCommunityDetail("java"), CommunityErrorCode.COMMUNITY_NOT_FOUND);
        verifyNoInteractions(mapper);
    }

    @Test
    void getAllCommunitiesReturnsActiveCommunityPreviews() {
        when(repository.findAllByStatus(CommunityStatus.ACTIVE, pageable)).thenReturn(new PageImpl<>(List.of(community)));
        var preview = new CommunityPreviewResponseDTO();
        when(mapper.toPreview(community, null, 0L)).thenReturn(preview);
        assertThat(service.getAllCommunities(pageable).getContent()).containsExactly(preview);
    }

    @Test
    void getCommunitiesByCategorySlugPreservesCategoryAndActiveFilter() {
        when(repository.findAllByInfo_Category_SlugAndStatus("tech", CommunityStatus.ACTIVE, pageable)).thenReturn(Page.empty(pageable));
        assertThat(service.getCommunitiesByCategorySlug("tech", pageable).getContent()).isEmpty();
        verify(repository).findAllByInfo_Category_SlugAndStatus("tech", CommunityStatus.ACTIVE, pageable);
    }

    @Test
    void getAllCommunitiesOfOwnerUsesCurrentAccount() {
        when(users.getCurrentUser()).thenReturn(owner);
        when(repository.findByOwner(owner, pageable)).thenReturn(Page.empty(pageable));
        assertThat(service.getAllCommunitiesOfOwner(pageable).getContent()).isEmpty();
        verify(repository).findByOwner(owner, pageable);
    }

    @Test
    void getAllCommunitiesOfJoinIncludesMembershipRoleInPreview() {
        var member = CommunityMember.builder().community(community).role(CommunityRole.MODERATOR).build();
        when(members.getJoinedCommunities(pageable)).thenReturn(new PageImpl<>(List.of(member)));
        var preview = new CommunityPreviewResponseDTO();
        when(mapper.toPreview(community, null, 0L)).thenReturn(preview);
        assertThat(service.getAllCommunitiesOfJoin(pageable).getContent()).singleElement()
                .satisfies(p -> assertThat(p.getCurrentUserRole()).isEqualTo(CommunityRole.MODERATOR));
    }

    @Test
    void getAllCommunitiesWithSpecPreservesPaginationAndMapsResults() {
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty(pageable));
        assertThat(service.getAllCommunitiesWithSpec(null, pageable).getSize()).isEqualTo(10);
    }

    @Test
    void getCommunitiesSupportsManagementStatusAndVisibilityFilters() {
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty(pageable));
        assertThat(service.getCommunities(pageable, CommunityStatus.BANED, CommunityVisibility.PRIVATE).getContent()).isEmpty();
    }

    @Test
    void searchCommunitiesReturnsMappedPageForManagementQuery() {
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty(pageable));
        assertThat(service.searchCommunities(pageable, "java", null, null).getContent()).isEmpty();
    }

    @Test
    void getCommunityDetailByIdSupportsInternalLookup() {
        when(support.getCommunityById(3L)).thenReturn(community);
        var response = new CommunityDetailResponseDTO();
        when(mapper.toDetail(community, null, 0L)).thenReturn(response);
        assertThat(service.getCommunityDetailById(3L)).isSameAs(response);
    }

    @Test
    void updateStatusLocksCommunityAndNotifiesOwnerWhenBanned() {
        when(repository.findByIdForUpdate(3L)).thenReturn(Optional.of(community));
        when(users.getCurrentUser()).thenReturn(User.builder().id(9L).build());
        assertThat(service.updateStatus(3L, CommunityStatus.BANED)).isTrue();
        assertThat(community.getStatus()).isEqualTo(CommunityStatus.BANED);
        verify(events).enqueueCommunityLockedNotification(9L, 3L, 1L);
    }

    @Test
    void updateStatusIsIdempotentWithoutDuplicateNotification() {
        when(repository.findByIdForUpdate(3L)).thenReturn(Optional.of(community));
        assertThat(service.updateStatus(3L, CommunityStatus.ACTIVE)).isFalse();
        verifyNoInteractions(events, users);
    }

    @Test
    void updateStatusRejectsNullBeforeAccessingRepository() {
        assertError(() -> service.updateStatus(3L, null), CommunityErrorCode.INVALID_STATUS);
        verifyNoInteractions(repository);
    }

    @Test
    void countAllReturnsTotalCommunityCount() {
        when(repository.count()).thenReturn(12L);
        assertThat(service.countAll()).isEqualTo(12L);
    }

    @Test
    void countByStatusReturnsFilteredCount() {
        when(repository.countByStatus(CommunityStatus.ACTIVE)).thenReturn(7L);
        assertThat(service.countByStatus(CommunityStatus.ACTIVE)).isEqualTo(7L);
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, CommunityErrorCode error) {
        assertThatExceptionOfType(CommunityException.class).isThrownBy(action)
                .extracting(CommunityException::getError).isEqualTo(error);
    }
}
