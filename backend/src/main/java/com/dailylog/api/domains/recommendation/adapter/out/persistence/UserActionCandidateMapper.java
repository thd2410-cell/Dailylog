package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.UserActionCandidatePort;
import com.dailylog.api.domains.recommendation.domain.model.UserActionCandidate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface UserActionCandidateMapper extends UserActionCandidatePort {
    @Override
    Optional<UserActionCandidate> findByUserIdAndAxisAndNormalizedAction(@Param("userId") UUID userId,
                                                                         @Param("selectedAxis") String selectedAxis,
                                                                         @Param("normalizedAction") String normalizedAction);

    @Override
    List<UserActionCandidate> findByUserIdAndAxis(@Param("userId") UUID userId,
                                                  @Param("selectedAxis") String selectedAxis,
                                                  @Param("limit") int limit);

    @Override
    List<Integer> findTopPromotedActivityIdsByUserAndAxis(@Param("userId") UUID userId,
                                                          @Param("selectedAxis") String selectedAxis,
                                                          @Param("limit") int limit);

    @Override
    void save(UserActionCandidate candidate);

    @Override
    void update(UserActionCandidate candidate);
}
