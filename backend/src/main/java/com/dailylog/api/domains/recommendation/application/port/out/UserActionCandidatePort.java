package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.UserActionCandidate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserActionCandidatePort {
    Optional<UserActionCandidate> findByUserIdAndAxisAndNormalizedAction(UUID userId, String selectedAxis, String normalizedAction);
    List<UserActionCandidate> findByUserIdAndAxis(UUID userId, String selectedAxis, int limit);
    List<Integer> findTopPromotedActivityIdsByUserAndAxis(UUID userId, String selectedAxis, int limit);
    void save(UserActionCandidate candidate);
    void update(UserActionCandidate candidate);
}
