package com.coworking;

import com.coworking.model.entity.Booking;
import com.coworking.model.entity.User;
import com.coworking.model.entity.Workspace;
import com.coworking.model.enums.BookingStatus;
import com.coworking.model.enums.Role;
import com.coworking.repository.jpa.BookingRepository;
import com.coworking.repository.jpa.UserRepository;
import com.coworking.repository.jpa.WorkspaceRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@Transactional
public class BookingRepositoryTest {
    @BeforeAll
    static void setup() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private WorkspaceRepository workspaceRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    public void testOverlappingBookings() {
        User user = userRepository.save(User.builder().email("test@overlap.com").password("pass").role(Role.USER).build());
        Workspace workspace = workspaceRepository.save(new Workspace(null, "Test Room", "Type", BigDecimal.TEN, 5));

        LocalDateTime existingStart = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime existingEnd = existingStart.plusHours(2);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setWorkspace(workspace);
        booking.setStartTime(existingStart);
        booking.setEndTime(existingEnd);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        boolean overlapA = bookingRepository.existsOverlappingBooking(
                workspace.getId(),
                existingStart.plusMinutes(30),
                existingEnd.minusMinutes(30)
        );
        System.out.println("Test A (Inside): " + overlapA);
        assertTrue(overlapA);

        boolean overlapB = bookingRepository.existsOverlappingBooking(
                workspace.getId(),
                existingStart.plusHours(1),
                existingEnd.plusHours(1)
        );
        System.out.println("Test B (End overlap): " + overlapB);
        assertTrue(overlapB);

        boolean overlapC = bookingRepository.existsOverlappingBooking(
                workspace.getId(),
                existingStart.minusHours(2),
                existingStart.minusHours(1)
        );
        System.out.println("Test C (Before): " + overlapC);
        assertFalse(overlapC);
    }
}
