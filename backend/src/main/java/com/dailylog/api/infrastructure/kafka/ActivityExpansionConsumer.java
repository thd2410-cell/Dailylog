package com.dailylog.api.infrastructure.kafka;

import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityExpansionCandidatePort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.ActivityExpansionCandidate;
import com.dailylog.api.global.external.ai.AiServerClient;
import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityExpansionConsumer {

    private static final int AUTO_PROMOTION_SEEN_THRESHOLD = 3;
    private static final int AUTO_PROMOTION_POSITIVE_THRESHOLD = 2;
    private static final double EMBEDDING_SIMILARITY_THRESHOLD = 0.85;
    private static final Pattern TOKEN_SPLIT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\p{IsIdeographic}]+");

    private final ObjectMapper objectMapper;
    private final ActivityExpansionCandidatePort activityExpansionCandidatePort;
    private final ActivityCatalogPort activityCatalogPort;
    private final AiServerClient aiServerClient;

    @KafkaListener(topics = DiaryGeneratedEventPublisher.TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consume(String payload) {
        try {
            DiaryGeneratedEvent event = objectMapper.readValue(payload, DiaryGeneratedEvent.class);
            process(event);
        } catch (Exception e) {
            log.warn("Failed to consume diary-generated event", e);
        }
    }

    void process(DiaryGeneratedEvent event) {
        if (event == null || event.getSelectedAxis() == null || event.getSelectedAxis().isBlank()) {
            return;
        }

        boolean positive = (event.getHappinessScore() != null && event.getHappinessScore() >= 0.3d)
                || "happiness".equalsIgnoreCase(event.getDominantEmotion());

        for (CandidateSeed seed : collectSeeds(event)) {
            upsertCandidate(event.getSelectedAxis(), seed, positive);
        }
    }

    private List<CandidateSeed> collectSeeds(DiaryGeneratedEvent event) {
        Set<String> dedup = new LinkedHashSet<>();
        List<CandidateSeed> seeds = new ArrayList<>();

        if (event.getActionTags() != null) {
            for (String tag : event.getActionTags()) {
                String source = clean(tag);
                String normalized = normalizeAction(source);
                if (normalized != null && dedup.add("tag:" + normalized)) {
                    seeds.add(new CandidateSeed(source, normalized, "action_tag"));
                }
            }
        }

        if (event.getTomorrowActionContent() != null) {
            String source = clean(event.getTomorrowActionContent());
            String normalized = normalizeAction(source);
            if (normalized != null && dedup.add("tomorrow:" + normalized)) {
                seeds.add(new CandidateSeed(source, normalized, "tomorrow_action"));
            }
        }

        return seeds;
    }

    private void upsertCandidate(String selectedAxis, CandidateSeed seed, boolean positive) {
        ActivityExpansionCandidate candidate = activityExpansionCandidatePort
                .findByAxisAndNormalizedAction(selectedAxis, seed.normalizedAction())
                .orElseGet(() -> findSimilarCandidateByEmbedding(selectedAxis, seed)
                .orElseGet(() -> {
                    ActivityExpansionCandidate created = new ActivityExpansionCandidate();
                    created.setSelectedAxis(selectedAxis);
                    created.setSourceText(seed.sourceText());
                    created.setNormalizedAction(seed.normalizedAction());
                    created.setSourceType(seed.sourceType());
                    created.setSeenCount(0);
                    created.setPositiveCount(0);
                    return created;
                }));

        candidate.setSourceText(seed.sourceText());
        candidate.setSourceType(seed.sourceType());
        candidate.setSeenCount((candidate.getSeenCount() != null ? candidate.getSeenCount() : 0) + 1);
        candidate.setPositiveCount((candidate.getPositiveCount() != null ? candidate.getPositiveCount() : 0) + (positive ? 1 : 0));

        if (candidate.getPromotedActivityId() == null
                && candidate.getSeenCount() >= AUTO_PROMOTION_SEEN_THRESHOLD
                && candidate.getPositiveCount() >= AUTO_PROMOTION_POSITIVE_THRESHOLD) {
            candidate.setPromotedActivityId(resolvePromotedActivityId(selectedAxis, seed.sourceText(), seed.normalizedAction()));
        }

        if (candidate.getCandidateId() == null) {
            activityExpansionCandidatePort.save(candidate);
        } else {
            activityExpansionCandidatePort.update(candidate);
        }
    }

    private Integer resolvePromotedActivityId(String selectedAxis, String sourceText, String normalizedAction) {
        ActivityCatalog existing = findExistingActivity(selectedAxis, normalizedAction).orElse(null);
        if (existing != null) {
            return existing.getActivityId();
        }

        ActivityCatalog created = new ActivityCatalog();
        created.setTargetAxis(selectedAxis);
        created.setTitle(sourceText);
        created.setDescription("사용자 행동 패턴에서 자동 확장된 추천 활동");
        created.setDurationMin(defaultDuration(selectedAxis));
        created.setPlaceType("any");
        created.setSocialType(defaultSocialType(selectedAxis));
        created.setIntensity(defaultIntensity(selectedAxis));
        created.setCategory(defaultCategory(selectedAxis));
        activityCatalogPort.save(created);
        return created.getActivityId();
    }

    private Optional<ActivityCatalog> findExistingActivity(String selectedAxis, String normalizedAction) {
        return activityCatalogPort.findByTargetAxis(selectedAxis).stream()
                .filter(activity -> normalizedAction.equals(normalizeAction(activity.getTitle())))
                .findFirst();
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    private String normalizeAction(String value) {
        String cleaned = clean(value);
        if (cleaned == null) {
            return null;
        }

        String lowered = cleaned.toLowerCase(Locale.ROOT);
        String canonical = canonicalize(lowered);
        if (canonical != null) {
            return canonical;
        }

        String normalized = TOKEN_SPLIT.matcher(lowered).replaceAll("");
        return normalized.isBlank() ? null : normalized;
    }

    private String canonicalize(String value) {
        if (containsAny(value, "rest", "relax", "recharge", "recover", "recovery", "break", "휴식", "쉬기")) {
            return "restrecovery";
        }
        if (containsAny(value, "reflect", "reflection", "self-awareness", "self awareness", "awareness", "회고", "돌아보기")) {
            return "selfreflection";
        }
        if (containsAny(value, "journal", "journaling", "write", "일기", "기록", "쓰기")) {
            return "journaling";
        }
        if (containsAny(value, "walk", "stroll", "산책")) {
            return "walk";
        }
        if (containsAny(value, "exercise", "workout", "stretch", "운동", "스트레칭")) {
            return "exercise";
        }
        if (containsAny(value, "ppt", "presentation", "발표")) {
            return "presentationprep";
        }
        return null;
    }

    private Optional<ActivityExpansionCandidate> findSimilarCandidateByEmbedding(String selectedAxis, CandidateSeed seed) {
        try {
            AiResponse.Embed seedEmbed = aiServerClient.embedEntry(AiRequest.Embed.builder()
                    .entryId("candidate-" + seed.normalizedAction())
                    .content(seed.sourceText())
                    .tags(List.of())
                    .build());
            if (seedEmbed == null || seedEmbed.getEmbedding() == null || seedEmbed.getEmbedding().isEmpty()) {
                return Optional.empty();
            }
            List<Double> seedVec = seedEmbed.getEmbedding();

            List<ActivityExpansionCandidate> existingCandidates =
                    activityExpansionCandidatePort.findByAxis(selectedAxis);

            for (ActivityExpansionCandidate existing : existingCandidates) {
                AiResponse.Embed existingEmbed = aiServerClient.embedEntry(AiRequest.Embed.builder()
                        .entryId("candidate-" + existing.getNormalizedAction())
                        .content(existing.getSourceText())
                        .tags(List.of())
                        .build());
                if (existingEmbed == null || existingEmbed.getEmbedding() == null) {
                    continue;
                }
                double similarity = cosineSimilarity(seedVec, existingEmbed.getEmbedding());
                if (similarity >= EMBEDDING_SIMILARITY_THRESHOLD) {
                    log.info("임베딩 유사도 매칭: '{}' ≈ '{}' (sim={})",
                            seed.sourceText(), existing.getSourceText(), String.format("%.3f", similarity));
                    return Optional.of(existing);
                }
            }
        } catch (Exception e) {
            log.warn("임베딩 유사도 비교 실패, 새 후보로 등록: {}", e.getMessage());
        }
        return Optional.empty();
    }

    private double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a.size() != b.size() || a.isEmpty()) {
            return 0.0;
        }
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < a.size(); i++) {
            dot += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }
        double denom = Math.sqrt(normA) * Math.sqrt(normB);
        return denom == 0.0 ? 0.0 : dot / denom;
    }

    private boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private Integer defaultDuration(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_PHYSICAL" -> 15;
            case "AXIS_OCCUPATIONAL", "AXIS_INTELLECTUAL" -> 20;
            default -> 10;
        };
    }

    private String defaultSocialType(String selectedAxis) {
        return "AXIS_SOCIAL".equals(selectedAxis) ? "group" : "solo";
    }

    private String defaultIntensity(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_OCCUPATIONAL", "AXIS_INTELLECTUAL" -> "medium";
            default -> "low";
        };
    }

    private String defaultCategory(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_PHYSICAL" -> "physical";
            case "AXIS_SOCIAL" -> "social";
            case "AXIS_INTELLECTUAL" -> "growth";
            case "AXIS_OCCUPATIONAL" -> "work";
            case "AXIS_SPIRITUAL" -> "mindful";
            default -> "emotional";
        };
    }

    private record CandidateSeed(String sourceText, String normalizedAction, String sourceType) {
    }
}
