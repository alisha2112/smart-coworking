package com.coworking.service;

import com.coworking.model.entity.Booking;
import com.coworking.model.entity.User;
import com.coworking.model.entity.Workspace;
import com.coworking.repository.jpa.BookingRepository;
import com.coworking.repository.jpa.UserRepository;
import com.coworking.repository.jpa.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private WorkspaceRepository workspaceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private LogService logService;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldCreateBookingWhenSlotIsFree() {
        Long userId = 1L;
        Long workspaceId = 10L;
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        when(bookingRepository.existsOverlappingBooking(workspaceId, start, end))
                .thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(new User()));

        when(workspaceRepository.findById(workspaceId))
                .thenReturn(Optional.of(new Workspace()));

        bookingService.createBooking(userId, workspaceId, start, end);

        verify(bookingRepository).save(any(Booking.class));

        verify(logService).logAction(any(), any(), any());
    }
}