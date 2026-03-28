package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.ActivityExpansionCandidatePort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityExpansionCandidate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ActivityExpansionCandidateMapper extends ActivityExpansionCandidatePort {
    @Override
    Optional<ActivityExpansionCandidate> findByAxisAndNormalizedAction(@Param("selectedAxis") String selectedAxis,
                                                                       @Param("normalizedAction") String normalizedAction);

    @Override
    List<ActivityExpansionCandidate> findByAxis(@Param("selectedAxis") String selectedAxis);

    @Override
    void save(ActivityExpansionCandidate candidate);

    @Override
    void update(ActivityExpansionCandidate candidate);
}
