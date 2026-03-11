package com.dailylog.backend.stub;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class InMemoryStubStore {

    private final Map<String, User> usersById = new LinkedHashMap<>();
    private final Map<String, String> userIdByEmail = new LinkedHashMap<>();
    private final Map<String, Session> sessionsById = new LinkedHashMap<>();
    private final Map<String, DiaryEntry> diariesById = new LinkedHashMap<>();
    private final Map<String, FeedbackItem> feedbacksById = new LinkedHashMap<>();
    private final Random random = new Random();

    public synchronized User register(String email, String password, String name) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userIdByEmail.containsKey(normalizedEmail)) {
            throw new IllegalStateException("이미 가입된 이메일입니다.");
        }

        User user = new User(
            createId("user"),
            normalizedEmail,
            password.trim(),
            name.trim(),
            nowIso()
        );
        usersById.put(user.id(), user);
        userIdByEmail.put(normalizedEmail, user.id());
        return user;
    }

    public synchronized User login(String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        String userId = userIdByEmail.get(normalizedEmail);
        if (userId == null) {
            return null;
        }
        User user = usersById.get(userId);
        if (user == null || !Objects.equals(user.password(), password.trim())) {
            return null;
        }
        return user;
    }

    public synchronized String resolveUserId(String userIdHeader) {
        if (userIdHeader != null && !userIdHeader.isBlank()) {
            return usersById.containsKey(userIdHeader) ? userIdHeader : null;
        }
        return usersById.values().stream().findFirst().map(User::id).orElse(null);
    }

    public synchronized Session createSession(String userId) {
        requireUser(userId);
        Session session = new Session(createId("session"), userId, nowIso());
        session.turns().add(
            new Turn(
                createId("turn"),
                "assistant",
                "오늘 하루 중 가장 기억에 남는 순간은 무엇이었나요?",
                nowIso()
            )
        );
        sessionsById.put(session.id(), session);
        return session;
    }

    public synchronized Session getSession(String sessionId, String userId) {
        Session session = sessionsById.get(sessionId);
        if (session == null || !Objects.equals(session.userId(), userId)) {
            return null;
        }
        return session;
    }

    public synchronized Session cancelSession(String sessionId, String userId) {
        Session session = getSession(sessionId, userId);
        if (session == null) {
            return null;
        }
        session.setStatus("cancelled");
        return session;
    }

    public synchronized Session addTurn(String sessionId, String userId, String text) {
        Session session = getSession(sessionId, userId);
        if (session == null) {
            return null;
        }
        if (!Objects.equals(session.status(), "active")) {
            throw new IllegalStateException("이미 종료되었거나 취소된 세션입니다.");
        }

        session.turns().add(new Turn(createId("turn"), "user", text.trim(), nowIso()));

        String reply = buildFollowupQuestion(session.turns().size());
        session.turns().add(new Turn(createId("turn"), "assistant", reply, nowIso()));
        return session;
    }

    public synchronized FinishResult finishSession(String sessionId, String userId) {
        Session session = getSession(sessionId, userId);
        if (session == null) {
            return null;
        }
        if (!Objects.equals(session.status(), "active")) {
            throw new IllegalStateException("종료 가능한 활성 세션이 아닙니다.");
        }

        Turn lastUserTurn = null;
        List<Turn> turns = session.turns();
        for (int i = turns.size() - 1; i >= 0; i--) {
            if (Objects.equals(turns.get(i).role(), "user")) {
                lastUserTurn = turns.get(i);
                break;
            }
        }

        String summary = (lastUserTurn == null)
            ? "오늘의 핵심 기록이 아직 충분하지 않습니다."
            : "오늘의 핵심 기록: " + shrink(lastUserTurn.text(), 80);

        DiaryEntry diary = new DiaryEntry(
            createId("diary"),
            userId,
            session.id(),
            summary,
            random.nextInt(41) + 60,
            nowIso()
        );
        diariesById.put(diary.id(), diary);

        session.setStatus("finished");
        session.setFinishedAt(nowIso());
        session.setDiaryEntryId(diary.id());

        FeedbackItem feedback = new FeedbackItem(
            createId("feedback"),
            userId,
            diary.id(),
            "오늘의 감정을 한 문장으로 정리하고, 내일 실행할 행동 1개를 적어보세요.",
            null,
            false,
            nowIso()
        );
        feedbacksById.put(feedback.id(), feedback);

        return new FinishResult(diary, feedback);
    }

    public synchronized DiaryEntry latestDiary(String userId) {
        return diariesById.values().stream()
            .filter(item -> Objects.equals(item.userId(), userId))
            .max(Comparator.comparing(DiaryEntry::createdAt))
            .orElse(null);
    }

    public synchronized DiaryEntry getDiary(String entryId, String userId) {
        DiaryEntry entry = diariesById.get(entryId);
        if (entry == null || !Objects.equals(entry.userId(), userId)) {
            return null;
        }
        return entry;
    }

    public synchronized FeedbackItem latestFeedback(String userId) {
        return feedbacksById.values().stream()
            .filter(item -> Objects.equals(item.userId(), userId))
            .max(Comparator.comparing(FeedbackItem::createdAt))
            .orElse(null);
    }

    public synchronized FeedbackItem rateFeedback(String feedbackId, String userId, int rating) {
        FeedbackItem item = feedbacksById.get(feedbackId);
        if (item == null || !Objects.equals(item.userId(), userId)) {
            return null;
        }
        item.setRating(Math.max(1, Math.min(5, rating)));
        return item;
    }

    public synchronized FeedbackItem completeFeedback(String feedbackId, String userId) {
        FeedbackItem item = feedbacksById.get(feedbackId);
        if (item == null || !Objects.equals(item.userId(), userId)) {
            return null;
        }
        item.setCompleted(true);
        return item;
    }

    public synchronized List<SessionSummary> recentSessions(String userId, int limit) {
        return sessionsById.values().stream()
            .filter(item -> Objects.equals(item.userId(), userId))
            .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
            .limit(limit)
            .map(item -> new SessionSummary(item.id(), item.status(), item.createdAt(), item.finishedAt()))
            .toList();
    }

    private User requireUser(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new IllegalStateException("로그인이 필요합니다.");
        }
        return user;
    }

    private String buildFollowupQuestion(int turnCount) {
        if (turnCount < 3) {
            return "그 순간 어떤 감정이 가장 크게 느껴졌나요?";
        }
        if (turnCount < 5) {
            return "그 감정에 영향을 준 사건은 무엇이었나요?";
        }
        return "오늘을 한 문장으로 정리하면 어떤 문장인가요?";
    }

    private String nowIso() {
        return Instant.now().toString();
    }

    private String createId(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String shrink(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength);
    }

    public record User(String id, String email, String password, String name, String createdAt) {
    }

    public static class Session {
        private final String id;
        private final String userId;
        private final String createdAt;
        private String status;
        private String finishedAt;
        private String diaryEntryId;
        private final List<Turn> turns;

        public Session(String id, String userId, String createdAt) {
            this.id = id;
            this.userId = userId;
            this.createdAt = createdAt;
            this.status = "active";
            this.turns = new ArrayList<>();
        }

        public String id() {
            return id;
        }

        public String userId() {
            return userId;
        }

        public String createdAt() {
            return createdAt;
        }

        public String status() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String finishedAt() {
            return finishedAt;
        }

        public void setFinishedAt(String finishedAt) {
            this.finishedAt = finishedAt;
        }

        public String diaryEntryId() {
            return diaryEntryId;
        }

        public void setDiaryEntryId(String diaryEntryId) {
            this.diaryEntryId = diaryEntryId;
        }

        public List<Turn> turns() {
            return turns;
        }
    }

    public record Turn(String id, String role, String text, String createdAt) {
    }

    public record DiaryEntry(
        String id,
        String userId,
        String sessionId,
        String summary,
        int moodScore,
        String createdAt
    ) {
    }

    public static class FeedbackItem {
        private final String id;
        private final String userId;
        private final String diaryEntryId;
        private final String content;
        private Integer rating;
        private boolean completed;
        private final String createdAt;

        public FeedbackItem(
            String id,
            String userId,
            String diaryEntryId,
            String content,
            Integer rating,
            boolean completed,
            String createdAt
        ) {
            this.id = id;
            this.userId = userId;
            this.diaryEntryId = diaryEntryId;
            this.content = content;
            this.rating = rating;
            this.completed = completed;
            this.createdAt = createdAt;
        }

        public String id() {
            return id;
        }

        public String userId() {
            return userId;
        }

        public String diaryEntryId() {
            return diaryEntryId;
        }

        public String content() {
            return content;
        }

        public Integer rating() {
            return rating;
        }

        public void setRating(Integer rating) {
            this.rating = rating;
        }

        public boolean completed() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }

        public String createdAt() {
            return createdAt;
        }
    }

    public record FinishResult(DiaryEntry diary, FeedbackItem feedback) {
    }

    public record SessionSummary(String id, String status, String createdAt, String finishedAt) {
    }
}
