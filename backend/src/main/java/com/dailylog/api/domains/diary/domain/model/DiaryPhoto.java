package com.dailylog.api.domains.diary.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class DiaryPhoto {
    private Integer photoId;
    private Integer diaryId;
    private String imageUrl;
    private Integer displayOrder;
    private OffsetDateTime uploadedAt;
    private Integer positionX;
    private Integer positionY;
    private Integer width;
    private Integer height;
    private Long fileSize;
}
