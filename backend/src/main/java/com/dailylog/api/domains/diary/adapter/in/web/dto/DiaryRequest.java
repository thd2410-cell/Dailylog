package com.dailylog.api.domains.diary.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

public class DiaryRequest {

    @Getter @Setter
    public static class Update {
        private String title;
        private String body;
        private List<String> tags;
        private List<String> highlights;
        private List<String> challenges;
    }

    @Getter @Setter
    public static class CreateTodo {
        private String content;
        private LocalDate dueDate;
    }

    @Getter @Setter
    public static class UpdateTodo {
        private String content;
        private LocalDate dueDate;
    }
}
