package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.RecommendationCandidateLinkPort;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationCandidateLink;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RecommendationCandidateLinkMapper extends RecommendationCandidateLinkPort {
    @Override
    void saveAll(List<RecommendationCandidateLink> links);

    @Override
    List<RecommendationCandidateLink> findByRecommendationId(Integer recommendationId);
}
