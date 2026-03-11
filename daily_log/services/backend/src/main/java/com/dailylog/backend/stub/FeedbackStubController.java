package com.dailylog.backend.stub;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feedback")
public class FeedbackStubController {

    private final InMemoryStubStore store;

    public FeedbackStubController(InMemoryStubStore store) {
        this.store = store;
    }

    @GetMapping("/today")
    public ResponseEntity<?> today(@RequestHeader(value = "x-user-id", required = false) String userIdHeader) {
        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
        }
        return ResponseEntity.ok(Map.of("feedback", store.latestFeedback(userId)));
    }

    @PostMapping("/rate")
    public ResponseEntity<?> rate(
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader,
        @RequestBody RateRequest body
    ) {
        if (body == null || body.feedbackId() == null || body.feedbackId().isBlank() || body.rating() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "feedbackId와 rating이 필요합니다."));
        }

        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
        }

        InMemoryStubStore.FeedbackItem feedback = store.rateFeedback(body.feedbackId(), userId, body.rating());
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "피드백을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("message", "피드백 평점 저장 완료", "feedback", feedback));
    }

    @PostMapping("/complete")
    public ResponseEntity<?> complete(
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader,
        @RequestBody CompleteRequest body
    ) {
        if (body == null || body.feedbackId() == null || body.feedbackId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "feedbackId가 필요합니다."));
        }

        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
        }

        InMemoryStubStore.FeedbackItem feedback = store.completeFeedback(body.feedbackId(), userId);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "피드백을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("message", "피드백 완료 처리", "feedback", feedback));
    }

    public record RateRequest(String feedbackId, Integer rating) {
    }

    public record CompleteRequest(String feedbackId) {
    }
}
