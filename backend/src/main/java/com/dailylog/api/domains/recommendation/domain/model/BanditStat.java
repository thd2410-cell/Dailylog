package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BanditStat {
    private Long statId;
    private String selectedAxis;
    private Long activityId;
    private Integer successCount;
    private Integer failureCount;
}
