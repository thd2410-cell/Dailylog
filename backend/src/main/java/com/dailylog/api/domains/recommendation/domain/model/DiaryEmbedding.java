package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class DiaryEmbedding {
    private Integer diaryId;
    private UUID userId;
    private String embeddingLiteral;
    private String modelVersion;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
