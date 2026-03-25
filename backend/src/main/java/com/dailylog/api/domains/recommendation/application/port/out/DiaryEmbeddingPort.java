package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
import com.dailylog.api.domains.recommendation.domain.model.SimilarDiaryMatch;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiaryEmbeddingPort {
    void save(DiaryEmbedding diaryEmbedding);
    Optional<DiaryEmbedding> findByDiaryId(Integer diaryId);
    List<SimilarDiaryMatch> findSimilarByUserId(UUID userId, Integer diaryId, String embeddingLiteral, int limit);
}
