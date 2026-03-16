package com.dailylog.api.global.external.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiServerClient {

    @Value("${ai.server.url}")
    private String aiServerUrl;

    // TODO: checkinNext, diaryGenerate, embed, insightText
}
