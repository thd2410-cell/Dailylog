package com.dailylog.api.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DiaryGeneratedEventPublisher {

    public static final String TOPIC = "diary-generated";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publish(DiaryGeneratedEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.getSessionId().toString(), objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize diary generated event. sessionId={}", event.getSessionId(), e);
        } catch (Exception e) {
            log.warn("Failed to publish diary generated event. sessionId={}", event.getSessionId(), e);
        }
    }
}
