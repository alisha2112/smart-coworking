package com.coworking.service;

import com.coworking.exception.ResourceConflictException;
import com.coworking.model.entity.Booking;
import com.coworking.model.entity.User;
import com.coworking.model.entity.Workspace;
import com.coworking.model.enums.BookingStatus;
import com.coworking.repository.jpa.BookingRepository;
import com.coworking.repository.jpa.UserRepository;
import com.coworking.repository.jpa.WorkspaceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final LogService logService;
    private final EmailService emailService;

    public void createBooking(Long userId, Long workspaceId, LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        if (start.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("You can`t book for the past");
        }

        boolean isOccupied = bookingRepository.existsOverlappingBooking(workspaceId, start, end);

        if (isOccupied) {
            throw new ResourceConflictException("This interval is already taken. Try another one");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found with id: " + workspaceId));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setWorkspace(workspace);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setStatus(BookingStatus.CONFIRMED);

        bookingRepository.save(booking);

        logService.logAction(
                userId,
                "BOOKING_CREATED",
                "User booked workspace ID: " + workspaceId + " from " + start + " to " + end
        );

        String subject = "Smart Coworking: Підтвердження бронювання";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String message = String.format(
                "Вітаємо, %s!\n\nВи успішно забронювали кімнату '%s'.\nЧас: з %s до %s.\n\nЧекаємо на вас!",
                user.getFullName() != null ? user.getFullName() : "Клієнт",
                workspace.getName(),
                start.format(formatter),
                end.format(formatter)
        );

        emailService.sendBookingConfirmation(user.getEmail(), subject, message);
    }

    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void cancelBookingByUser(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Ви не можете скасувати чуже бронювання!");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Бронювання вже скасовано.");
        }

        LocalDateTime deadline = LocalDateTime.now().plusHours(24);
        if (booking.getStartTime().isBefore(deadline)) {
            throw new IllegalStateException("Скасування можливе не пізніше ніж за 24 години до початку.");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return bookingRepository.findByUserOrderByStartTimeDesc(user);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByStartTimeDesc();
    }
}
