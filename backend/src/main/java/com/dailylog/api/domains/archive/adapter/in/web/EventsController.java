package com.dailylog.api.domains.archive.adapter.in.web;

import com.dailylog.api.global.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Events", description = "이벤트 수집 API")
@RestController
@RequestMapping("/events")
public class EventsController {

    @Operation(summary = "벌크 이벤트 수집 (스텁)")
    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkIngest(
            @RequestBody Map<String, Object> body) {
        // events 필드 래핑({events:[...]}) 또는 raw 배열([...]) 양쪽 허용
        Object eventsField = body.get("events");
        int count = (eventsField instanceof List<?> list) ? list.size() : 1;
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "inserted", 0,
                "skipped", count
        )));
    }
}
