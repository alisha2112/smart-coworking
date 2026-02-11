package com.coworking.service;

import com.coworking.model.document.SystemLog;
import com.coworking.repository.mongo.SystemLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogService {
    private final SystemLogRepository systemLogRepository;

    public void logAction(Long userId, String action, String details) {
        SystemLog log = SystemLog.builder()
                .userId(userId)
                .action(action)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(log);
    }
}