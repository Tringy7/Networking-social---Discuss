package com.discuss.discuss.service.admin;

import com.discuss.discuss.dto.admin.ReputationThresholdsDTO;
import com.discuss.discuss.entity.ReputationSettings;
import com.discuss.discuss.repository.ReputationSettingsRepository;
import com.discuss.discuss.service.admin.AdminReputationService;
import com.discuss.discuss.service.audit.ActivityLogService;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminReputationServiceTest {
    @Test
    void updateThresholdsPersistsRanksAndRecordsAudit() {
        var settings = mock(ReputationSettingsRepository.class);
        var audit = mock(ActivityLogService.class);
        var thresholds = new ReputationThresholdsDTO(10, 50, 100);
        var service = new AdminReputationService(settings, audit);
        assertThat(service.updateThresholds(thresholds)).isSameAs(thresholds);
        verify(settings).save(argThat(s -> s.getContributorThreshold() == 10L
                && s.getTrustedThreshold() == 50L && s.getHighlyTrustedThreshold() == 100L));
        verify(audit).record(eq("UPDATE_REPUTATION_THRESHOLDS"), eq("REPUTATION_SETTINGS"),
                eq(ReputationSettings.SYSTEM_ID), contains("100"));
    }
}
