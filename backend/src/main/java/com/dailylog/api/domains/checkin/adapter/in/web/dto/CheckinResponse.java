package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CheckinResponse {

    @Getter
    @Builder
    @Schema(description = "체크인 시작 또는 재개 응답")
    public static class Start {
        @Schema(description = "체크인 세션 ID", example = "7d37af6b-6c77-49d1-8eeb-7e60bc03d406")
        private UUID sessionId;

        @Schema(description = "이미 생성된 일기 ID", example = "42", nullable = true)
        private String entryId;

        @Schema(description = "세션 기준 날짜", example = "2026-03-20")
        private LocalDate sessionDate;

        @Schema(description = "세션 상태", example = "active")
        private String status;

        @Schema(description = "현재까지 응답한 턴 수", example = "3")
        private int turnCount;

        @Schema(description = "최대 턴 수", example = "7")
        private int turnLimit;
    }

    @Getter
    @Builder
    @Schema(description = "다음 질문 응답")
    public static class NextQuestion {
        @Schema(description = "응답 타입", example = "text")
        private String type;

        @Schema(description = "현재 질문이 채우는 슬롯", example = "emotion")
        private String slot;

        @Schema(description = "사용자에게 보여줄 질문 문구")
        private String question;

        @Schema(description = "입력 타입", example = "choice+scale", nullable = true)
        private String inputType;

        @Schema(description = "선택형 질문일 때의 선택지 목록", nullable = true)
        private List<String> choices;

        @Schema(description = "추가 입력 정보", nullable = true)
        private Map<String, Integer> scale;

        @Schema(description = "질문 종료 또는 분기 이유", nullable = true)
        private String reason;

        @Schema(description = "질문 생성 모델 버전", nullable = true)
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "응답 제출 응답")
    public static class Answer {
        private boolean ok;
        private int turnCount;
        private String status;
        private int filledCount;
        private String nextSlot;
        private Map<String, String> slotStatus;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 응답")
    public static class Finish {
        @Schema(description = "생성된 일기 ID", example = "42")
        private String entryId;

        private DiaryData diary;
        private RecommendationData recommendation;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 시 반환되는 일기 요약 데이터")
    public static class DiaryData {
        @Schema(description = "일기 제목")
        private String title;

        @Schema(description = "일기 본문")
        private String content;

        @Schema(description = "일기 태그 목록")
        private List<String> tags;

        @Schema(description = "파생 감정 벡터")
        private Map<String, Double> moodVector;

        @Schema(description = "대표 감정", example = "happiness")
        private String dominantEmotion;

        @Schema(description = "Ekman 감정 점수")
        private Map<String, Double> ekmanEmotions;

        @Schema(description = "웰니스 점수")
        private Map<String, Double> wellnessMetrics;

        @Schema(description = "내일 행동 제안 및 추출된 일정 정보")
        private Map<String, Object> tomorrowAction;

        @Schema(description = "오늘의 하이라이트")
        private List<String> highlights;

        @Schema(description = "오늘의 챌린지")
        private List<String> challenges;

        @Schema(description = "AI 모델 버전", example = "diary-v2")
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 시 반환되는 추천 요약 데이터")
    public static class RecommendationData {
        private Integer recId;
        private Integer activityId;
        private String title;
        private String description;
        private String selectedAxis;
        private String reasonText;
    }

    @Getter
    @Builder
    @Schema(description = "어제 추출 일정 조회 응답")
    public static class YesterdayTodos {
        private String date;
        private List<TodoSummary> todos;
        private Map<String, Object> tomorrowAction;
        private boolean alreadyRated;
    }

    @Getter
    @Builder
    @Schema(description = "추출 일정 요약")
    public static class TodoSummary {
        private Integer todoId;
        private String content;
        private String dueDate;
    }
}
