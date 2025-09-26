package com.codedstreams.codedx.demo.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private String eventId;
    private String eventType; // LOGIN, LOGOUT, REGISTER, PROFILE_UPDATE
    private String userId;
    private String email;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;
    private Object details;
}
