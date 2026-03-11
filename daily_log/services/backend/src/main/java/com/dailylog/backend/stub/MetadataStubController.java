package com.dailylog.backend.stub;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metadata")
public class MetadataStubController {

    @GetMapping("/options")
    public Map<String, Object> options() {
        return Map.of(
            "purposes",
            new String[]{"꾸준히 일기 쓰기", "감정 정리", "일정 정리", "자기 이해", "회고 습관 만들기"},
            "interests",
            new String[]{"업무", "학습", "건강", "관계", "취미", "재정", "여행", "운동"}
        );
    }
}
