package com.dailylog.api.global.admin;

import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.recommendation.application.port.out.DiaryEmbeddingPort;
import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
import com.dailylog.api.global.external.ai.AiServerClient;
import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DiaryPort diaryPort;
    private final DiaryEmbeddingPort diaryEmbeddingPort;
    private final AiServerClient aiServerClient;

    @PostMapping("/reembed-all")
    public ResponseEntity<Map<String, Object>> reembedAll() {
        List<Diary> diaries = diaryPort.findAll();
        int success = 0;
        int failed = 0;
        int skipped = 0;

        for (Diary diary : diaries) {
            if (diary.getBody() == null || diary.getBody().isBlank()) {
                skipped++;
                continue;
            }

            try {
                AiResponse.Embed response = aiServerClient.embedEntry(AiRequest.Embed.builder()
                        .entryId(String.valueOf(diary.getDiaryId()))
                        .content(diary.getBody())
                        .tags(List.of())
                        .build());

                if (response == null || response.getEmbedding() == null || response.getEmbedding().isEmpty()) {
                    failed++;
                    log.warn("임베딩 응답 비어있음: diaryId={}", diary.getDiaryId());
                    continue;
                }

                // hash-fallback이면 스킵
                if ("hash-fallback".equals(response.getModelVersion())) {
                    failed++;
                    log.warn("hash fallback 반환됨: diaryId={}", diary.getDiaryId());
                    continue;
                }

                DiaryEmbedding embedding = new DiaryEmbedding();
                embedding.setDiaryId(diary.getDiaryId());
                embedding.setUserId(diary.getUserId());
                embedding.setEmbeddingLiteral(toVectorLiteral(response.getEmbedding()));
                embedding.setModelVersion(response.getModelVersion());
                diaryEmbeddingPort.save(embedding);
                success++;
                log.info("재임베딩 완료: diaryId={}", diary.getDiaryId());
            } catch (Exception e) {
                failed++;
                log.warn("재임베딩 실패: diaryId={} error={}", diary.getDiaryId(), e.getMessage());
            }
        }

        return ResponseEntity.ok(Map.of(
                "total", diaries.size(),
                "success", success,
                "failed", failed,
                "skipped", skipped
        ));
    }

    private String toVectorLiteral(List<Double> embedding) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < embedding.size(); i++) {
            if (i > 0) builder.append(',');
            builder.append(embedding.get(i));
        }
        builder.append(']');
        return builder.toString();
    }
}
