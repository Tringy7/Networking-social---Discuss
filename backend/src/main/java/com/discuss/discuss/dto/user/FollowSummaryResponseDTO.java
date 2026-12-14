package com.discuss.discuss.dto.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowSummaryResponseDTO {

    private boolean following;
    private long followersCount;
    private long followingCount;
}
