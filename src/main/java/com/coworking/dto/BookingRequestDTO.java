package com.coworking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class BookingRequestDTO {
    @NotNull
    private Long workspaceId;

    @NotNull(message = "Оберіть час початку")
    @FutureOrPresent(message = "Час початку не може бути в минулому")
    private LocalDateTime startTime;

    @NotNull(message = "Оберіть час завершення")
    @Future(message = "Час завершення має бути в майбутньому")
    private LocalDateTime endTime;
}