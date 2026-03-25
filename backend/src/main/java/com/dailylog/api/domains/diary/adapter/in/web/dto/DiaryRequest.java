package com.dailylog.api.domains.diary.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class DiaryRequest {

    @Getter @Setter
    public static class Update {
        private String title;
        private String body;
        private List<String> tags;
        private List<String> highlights;
        private List<String> challenges;
        private List<PhotoOrder> photos;
    }

    @Getter @Setter
    public static class PhotoOrder {
        private Integer photoId;
        private Integer displayOrder;
        private Integer positionX;
        private Integer positionY;
    }
}
