package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.ActivityExpansionCandidate;

import java.util.List;
import java.util.Optional;

public interface ActivityExpansionCandidatePort {
    Optional<ActivityExpansionCandidate> findByAxisAndNormalizedAction(String selectedAxis, String normalizedAction);
    List<ActivityExpansionCandidate> findByAxis(String selectedAxis);
    void save(ActivityExpansionCandidate candidate);
    void update(ActivityExpansionCandidate candidate);
}
