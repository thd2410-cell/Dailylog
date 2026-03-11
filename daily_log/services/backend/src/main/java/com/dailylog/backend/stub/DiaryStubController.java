package com.dailylog.backend.stub;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diary/entries")
public class DiaryStubController {

    private final InMemoryStubStore store;

    public DiaryStubController(InMemoryStubStore store) {
        this.store = store;
    }

    @GetMapping("/latest")
    public ResponseEntity<?> latest(@RequestHeader(value = "x-user-id", required = false) String userIdHeader) {
        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
        }

        InMemoryStubStore.DiaryEntry entry = store.latestDiary(userId);
        return ResponseEntity.ok(Map.of("entry", entry));
    }

    @GetMapping("/{entryId}")
    public ResponseEntity<?> detail(
        @PathVariable String entryId,
        @RequestHeader(value = "x-user-id", required = false) String userIdHeader
    ) {
        String userId = store.resolveUserId(userIdHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "로그인이 필요합니다."));
        }

        InMemoryStubStore.DiaryEntry entry = store.getDiary(entryId, userId);
        if (entry == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "일기 엔트리를 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("entry", entry));
    }
}
