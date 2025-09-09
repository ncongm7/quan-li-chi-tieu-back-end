package com.example.backendquanlichitieu.dto;


import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Integer id;
    private String title;
    private String message;
    private String type;
    private Boolean read;
    private Instant createdAt;
    private LocalDateTime readAt;
    private String relatedEntityType;
    private Integer relatedEntityId;
    private String actionUrl;
    private Long userId; // chỉ trả về ID thay vì cả object User
    private LocalDateTime created;
}
