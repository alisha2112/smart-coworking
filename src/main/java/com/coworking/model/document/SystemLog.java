package com.coworking.model.document;

import org.springframework.data.annotation.Id;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "system_logs")
@Data
@Builder
public class SystemLog {
    @Id
    private String id;
    private String action;
    private Long userId;
    private String details;
    private LocalDateTime timestamp;
}
