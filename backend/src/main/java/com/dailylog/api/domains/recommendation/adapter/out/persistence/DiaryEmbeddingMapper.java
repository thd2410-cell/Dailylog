package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.DiaryEmbeddingPort;
import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
import com.dailylog.api.domains.recommendation.domain.model.SimilarDiaryMatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface DiaryEmbeddingMapper extends DiaryEmbeddingPort {
    @Override
    void save(DiaryEmbedding diaryEmbedding);

    @Override
    Optional<DiaryEmbedding> findByDiaryId(@Param("diaryId") Integer diaryId);

    @Override
    List<SimilarDiaryMatch> findSimilarByUserId(@Param("userId") UUID userId,
                                                 @Param("diaryId") Integer diaryId,
                                                 @Param("embeddingLiteral") String embeddingLiteral,
                                                 @Param("limit") int limit);
}
