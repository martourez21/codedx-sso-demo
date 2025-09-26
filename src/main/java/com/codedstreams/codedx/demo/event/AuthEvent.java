package com.codedstreams.codedx.demo.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthEvent {
    private String eventId;
    private String eventType; // AUTH_SUCCESS, AUTH_FAILURE, TOKEN_REFRESH
    private String userId;
    private String clientAppId;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String reason;
    private Object metadata;
}