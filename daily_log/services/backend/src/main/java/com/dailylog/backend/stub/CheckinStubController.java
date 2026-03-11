package com.dailylog.backend.stub;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/checkin/sessions")
public class CheckinStubController {

    private final InMemoryStubStore store;

    public CheckinStubController(InMemoryStubStore store) {
        this.store = store;
    }

    @PostMapping
    public ResponseEntity<?> createSession(@RequestHeader(value = "x-user-id", required = false) String userIdHeader) {
        String userId = resolveUserId(userIdHeader);
        InMemoryStubStore.Session session = store.createSession(userId);
        return ResponseEntity.ok(Map.of("session", sessionToMap(session)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSession(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = resolveUserId(userIdHeader);
        InMemoryStubStore.Session session = store.getSession(id, userId);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("session", sessionToMap(session)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelSession(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = resolveUserId(userIdHeader);
        InMemoryStubStore.Session session = store.cancelSession(id, userId);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("message", "세션 취소 완료", "sessionId", session.id()));
    }

    @GetMapping("/{id}/turns")
    public ResponseEntity<?> getTurns(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = resolveUserId(userIdHeader);
        InMemoryStubStore.Session session = store.getSession(id, userId);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(
            Map.of(
                "sessionId",
                session.id(),
                "status",
                session.status(),
                "turns",
                session.turns()
            )
        );
    }

    @PostMapping("/{id}/turns")
    public ResponseEntity<?> addTurn(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader,
        @RequestBody TurnRequest body
    ) {
        if (body == null || body.text() == null || body.text().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "답변 텍스트가 필요합니다."));
        }

        String userId = resolveUserId(userIdHeader);
        try {
            InMemoryStubStore.Session session = store.addTurn(id, userId, body.text());
            if (session == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
            }

            String latestQuestion = session.turns().get(session.turns().size() - 1).text();
            return ResponseEntity.ok(
                Map.of(
                    "sessionId",
                    session.id(),
                    "latestAssistantQuestion",
                    latestQuestion,
                    "turns",
                    session.turns()
                )
            );
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<?> history(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = resolveUserId(userIdHeader);
        InMemoryStubStore.Session target = store.getSession(id, userId);
        if (target == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(
            Map.of(
                "sessionId",
                target.id(),
                "recentSessions",
                store.recentSessions(userId, 5)
            )
        );
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<?> finish(
        @PathVariable String id,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = resolveUserId(userIdHeader);
        try {
            InMemoryStubStore.FinishResult result = store.finishSession(id, userId);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "세션을 찾을 수 없습니다."));
            }
            return ResponseEntity.ok(
                Map.of(
                    "message",
                    "세션 종료 및 분석 완료",
                    "diaryEntryId",
                    result.diary().id(),
                    "moodScore",
                    result.diary().moodScore()
                )
            );
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    private String resolveUserId(String userIdHeader) {
        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            throw new UnauthorizedException();
        }
        return userId;
    }

    private Map<String, Object> sessionToMap(InMemoryStubStore.Session session) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", session.id());
        data.put("userId", session.userId());
        data.put("status", session.status());
        data.put("createdAt", session.createdAt());
        data.put("finishedAt", session.finishedAt());
        data.put("diaryEntryId", session.diaryEntryId());
        data.put("turns", session.turns());
        return data;
    }

    public record TurnRequest(String text) {
    }

    private static class UnauthorizedException extends RuntimeException {
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<?> handleUnauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
    }
}
