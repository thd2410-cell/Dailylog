package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.BanditStat;

import java.util.List;
import java.util.Optional;

public interface BanditStatPort {
    List<BanditStat> findBySelectedAxis(String selectedAxis);
    Optional<BanditStat> findBySelectedAxisAndActivityId(String selectedAxis, Integer activityId);
    void save(BanditStat stat);
    void update(BanditStat stat);
}
