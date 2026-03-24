package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InterestAxisMapping {
    private String codeId;
    private String targetAxis;
    private Double weight;
}
