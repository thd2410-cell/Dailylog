package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;

import java.util.List;
import java.util.Optional;

public interface ActivityCatalogPort {
    List<ActivityCatalog> findByTargetAxis(String targetAxis);
    Optional<ActivityCatalog> findById(Integer activityId);
    Optional<ActivityCatalog> findByTargetAxisAndTitle(String targetAxis, String title);
    void save(ActivityCatalog activityCatalog);
}
