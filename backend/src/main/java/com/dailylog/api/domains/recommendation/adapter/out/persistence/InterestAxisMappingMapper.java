package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.InterestAxisMappingPort;
import com.dailylog.api.domains.recommendation.domain.model.InterestAxisMapping;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InterestAxisMappingMapper extends InterestAxisMappingPort {
    @Override
    List<InterestAxisMapping> findByCodeIds(List<String> codeIds);
}
