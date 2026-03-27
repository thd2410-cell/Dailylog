package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.ActivityExpansionCandidate;

import java.util.Optional;

public interface ActivityExpansionCandidatePort {
    Optional<ActivityExpansionCandidate> findByAxisAndNormalizedAction(String selectedAxis, String normalizedAction);
    void save(ActivityExpansionCandidate candidate);
    void update(ActivityExpansionCandidate candidate);
}
