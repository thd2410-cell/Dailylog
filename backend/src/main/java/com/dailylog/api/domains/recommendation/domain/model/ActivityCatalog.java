package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityCatalog {
    private Integer activityId;
    private String targetAxis;
    private String title;
    private String description;
}
