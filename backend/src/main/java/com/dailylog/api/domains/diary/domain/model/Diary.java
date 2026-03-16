package com.dailylog.api.domains.diary.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Diary {
    private Long diaryId;
    private UUID sessionId;
    private UUID userId;
    private String title;
    private String body;
    private List<String> tags;
    private List<String> highlights;
    private List<String> challenges;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
