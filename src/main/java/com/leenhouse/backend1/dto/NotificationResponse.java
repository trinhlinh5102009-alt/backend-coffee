package com.leenhouse.backend1.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private String title;
    private String body;
    private String type;
    private boolean isRead;
    private LocalDateTime createdAt;
}