package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BanditStat {
    private Integer statId;
    private String selectedAxis;
    private Integer activityId;
    private Integer successCount;
    private Integer failureCount;
    private Double alpha;
    private Double beta;
    private LocalDateTime updatedAt;
}
