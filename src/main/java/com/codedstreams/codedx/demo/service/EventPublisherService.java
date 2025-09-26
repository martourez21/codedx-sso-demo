package com.codedstreams.codedx.demo.service;

import com.codedstreams.codedx.demo.event.AuthEvent;
import com.codedstreams.codedx.demo.event.UserEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPublisherService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Async
    public void publishUserEvent(String eventType, String userId, String email,
                                 String ipAddress, String userAgent, Object details) {
        try {
            UserEvent event = new UserEvent(
                    UUID.randomUUID().toString(),
                    eventType,
                    userId,
                    email,
                    LocalDateTime.now(),
                    ipAddress,
                    userAgent,
                    details
            );

            kafkaTemplate.send("user-events", userId, event);
            log.debug("Published user event: {} for user: {}", eventType, userId);
        } catch (Exception e) {
            log.error("Failed to publish user event", e);
        }
    }

    @Async
    public void publishAuthEvent(String eventType, String userId, String clientAppId,
                                 String ipAddress, String reason, Object metadata) {
        try {
            AuthEvent event = new AuthEvent(
                    UUID.randomUUID().toString(),
                    eventType,
                    userId,
                    clientAppId,
                    LocalDateTime.now(),
                    ipAddress,
                    reason,
                    metadata
            );

            kafkaTemplate.send("auth-events", userId, event);
            log.debug("Published auth event: {} for user: {}", eventType, userId);
        } catch (Exception e) {
            log.error("Failed to publish auth event", e);
        }
    }
}
