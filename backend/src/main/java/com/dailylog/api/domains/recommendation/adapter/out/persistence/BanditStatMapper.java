package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.BanditStatPort;
import com.dailylog.api.domains.recommendation.domain.model.BanditStat;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface BanditStatMapper extends BanditStatPort {
    @Override
    List<BanditStat> findBySelectedAxis(String selectedAxis);

    @Override
    Optional<BanditStat> findBySelectedAxisAndActivityId(String selectedAxis, Integer activityId);

    @Override
    void save(BanditStat stat);

    @Override
    void update(BanditStat stat);
}
