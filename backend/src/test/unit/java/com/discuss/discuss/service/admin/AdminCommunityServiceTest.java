package com.discuss.discuss.service.admin;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.community.CommunityDetailResponseDTO;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.service.admin.AdminCommunityService;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.service.community.CommunityService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminCommunityServiceTest {
    private final CommunityService communities = mock(CommunityService.class);
    private final ActivityLogService audit = mock(ActivityLogService.class);
    private final AdminCommunityService service = new AdminCommunityService(communities, audit);
    private final PageRequest pageable = PageRequest.of(0, 10);

    @Test
    void getCommunitiesPreservesManagementFilters() {
        var response = new PageResponseDTO<CommunityDetailResponseDTO>();
        when(communities.getCommunities(pageable, CommunityStatus.BANED, CommunityVisibility.PRIVATE)).thenReturn(response);
        assertThat(service.getCommunities(pageable, CommunityStatus.BANED, CommunityVisibility.PRIVATE)).isSameAs(response);
    }

    @Test
    void searchCommunitiesPassesSearchAndFiltersToManagementQuery() {
        var response = new PageResponseDTO<CommunityDetailResponseDTO>();
        when(communities.searchCommunities(pageable, "java", null, null)).thenReturn(response);
        assertThat(service.searchCommunities(pageable, "java", null, null)).isSameAs(response);
    }

    @Test
    void getCommunityDetailUsesInternalLookupForInactiveCommunities() {
        var response = new CommunityDetailResponseDTO();
        when(communities.getCommunityDetailById(3L)).thenReturn(response);
        assertThat(service.getCommunityDetail(3L)).isSameAs(response);
    }

    @Test
    void lockCommunityAuditsSuccessfulStatusChange() {
        when(communities.updateStatus(3L, CommunityStatus.BANED)).thenReturn(true);
        service.lockCommunity(3L);
        verify(audit).record("LOCK_COMMUNITY", "COMMUNITY", 3L, null);
    }

    @Test
    void lockCommunityDoesNotDuplicateAuditWhenAlreadyLocked() {
        service.lockCommunity(3L);
        verify(communities).updateStatus(3L, CommunityStatus.BANED);
        verifyNoInteractions(audit);
    }

    @Test
    void unlockCommunityAuditsSuccessfulStatusChange() {
        when(communities.updateStatus(3L, CommunityStatus.ACTIVE)).thenReturn(true);
        service.unlockCommunity(3L);
        verify(audit).record("UNLOCK_COMMUNITY", "COMMUNITY", 3L, null);
    }

    @Test
    void unlockCommunityDoesNotDuplicateAuditWhenAlreadyActive() {
        service.unlockCommunity(3L);
        verifyNoInteractions(audit);
    }
}
