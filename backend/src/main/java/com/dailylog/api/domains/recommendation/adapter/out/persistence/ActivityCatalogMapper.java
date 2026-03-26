package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ActivityCatalogMapper extends ActivityCatalogPort {
    @Override
    List<ActivityCatalog> findByTargetAxis(String targetAxis);

    @Override
    Optional<ActivityCatalog> findById(Integer activityId);

    @Override
    Optional<ActivityCatalog> findByTargetAxisAndTitle(String targetAxis, String title);

    @Override
    void save(ActivityCatalog activityCatalog);
}
