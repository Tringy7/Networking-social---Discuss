package com.discuss.discuss.service.audit;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.AdminActivityLogRepository;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActivityLogServiceTest {
    private final AdminActivityLogRepository repository = mock(AdminActivityLogRepository.class);
    private final UserService users = mock(UserService.class);
    private final ActivityLogService service = new ActivityLogService(repository, users, new PageMapper());
    private final User actor = User.builder().id(1L).username("admin").build();

    @Test
    void recordCapturesCurrentActorActionTargetAndNote() {
        when(users.getCurrentUser()).thenReturn(actor);
        service.record("LOCK_USER", "USER", 3L, "Reason");
        verify(repository).save(argThat(log -> log.getActorUserId().equals(1L) && log.getActorUsername().equals("admin")
                && log.getAction().equals("LOCK_USER") && log.getTargetType().equals("USER")
                && log.getTargetId().equals(3L) && log.getNote().equals("Reason")));
    }

    @ParameterizedTest
    @EnumSource(value = ReportStatus.class, names = {"RESOLVED", "REJECTED"})
    void recordCommunityReportDecisionUsesStaffActorAndDecisionSpecificAction(ReportStatus status) {
        service.recordCommunityReportDecision(actor, ReportTargetType.POST, 3L, status, "Decision");
        String expected = status == ReportStatus.RESOLVED ? "COMMUNITY_RESOLVE_REPORT" : "COMMUNITY_REJECT_REPORT";
        verify(repository).save(argThat(log -> log.getActorUserId().equals(1L) && log.getAction().equals(expected)
                && log.getTargetType().equals("POST_REPORT") && log.getTargetId().equals(3L)));
        verifyNoInteractions(users);
    }

    @Test
    void listMapsStoredAuditDetailsAndPagination() {
        var page = PageRequest.of(0, 10);
        var log = AdminActivityLog.builder().id(5L).actorUserId(1L).actorUsername("admin")
                .action("LOCK_USER").targetType("USER").targetId(3L).note("Reason").build();
        when(repository.findAll(any(Specification.class), eq(page))).thenReturn(new PageImpl<>(List.of(log), page, 1));
        assertThat(service.listActivityLogs(1L, "LOCK_USER", "USER", page).getContent()).singleElement().satisfies(dto -> {
            assertThat(dto.actorUsername()).isEqualTo("admin");
            assertThat(dto.targetId()).isEqualTo(3L);
            assertThat(dto.note()).isEqualTo("Reason");
        });
    }
}
