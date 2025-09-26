package com.codedstreams.codedx.demo.service;

import com.codedstreams.codedx.demo.entity.AuditLog;
import com.codedstreams.codedx.demo.event.AuthEvent;
import com.codedstreams.codedx.demo.event.UserEvent;
import com.codedstreams.codedx.demo.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventConsumerService {

    private final AuditLogRepository auditLogRepository;

    @KafkaListener(topics = "user-events", groupId = "demo-group")
    public void consumeUserEvent(UserEvent event) {
        log.info("Received user event: {} for user: {}", event.getEventType(), event.getUserId());

        // Store in audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setEventType("USER_" + event.getEventType());
        auditLog.setUserId(event.getUserId());
        auditLog.setAction(event.getEventType());
        auditLog.setResource("USER");
        auditLog.setIpAddress(event.getIpAddress());
        auditLog.setUserAgent(event.getUserAgent());
        auditLog.setDetails(event.getDetails().toString());

        auditLogRepository.save(auditLog);
    }

    @KafkaListener(topics = "auth-events", groupId = "demo-group")
    public void consumeAuthEvent(AuthEvent event) {
        log.info("Received auth event: {} for user: {}", event.getEventType(), event.getUserId());

        // Store in audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setEventType("AUTH_" + event.getEventType());
        auditLog.setUserId(event.getUserId());
        auditLog.setAction(event.getEventType());
        auditLog.setResource("AUTH");
        auditLog.setIpAddress(event.getIpAddress());
        auditLog.setDetails(event.getMetadata().toString());

        auditLogRepository.save(auditLog);
    }
}
