package com.dailylog.api.domains.diary.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diary {
    private Integer diaryId;
    private Integer sessionId;
    private UUID userId;
    private String title;
    private String body;
    private String tagsJson;        // JSONB
    private String highlightsJson;  // JSONB
    private String challengesJson;  // JSONB
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
