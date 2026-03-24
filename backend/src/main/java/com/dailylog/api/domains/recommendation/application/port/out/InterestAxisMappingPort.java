package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.InterestAxisMapping;

import java.util.List;

public interface InterestAxisMappingPort {
    List<InterestAxisMapping> findByCodeIds(List<String> codeIds);
}
