package com.coworking.integration;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.model.entity.Booking;
import com.coworking.model.entity.User;
import com.coworking.model.enums.Role;
import com.coworking.repository.jpa.BookingRepository;
import com.coworking.repository.jpa.UserRepository;
import com.coworking.repository.jpa.WorkspaceRepository;
import com.coworking.service.BookingService;
import com.coworking.service.EmailService;
import com.coworking.service.WorkspaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BookingIntegrationTest {

    @Autowired
    private WorkspaceService workspaceService;

    @Autowired
    private WorkspaceRepository workspaceRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private EmailService emailService;

    @Test
    public void testCreateWorkspaceAndBookIt() {
        User user = new User();
        user.setEmail("test-integration@gmail.com");
        user.setFullName("Test User");
        user.setPassword("hashed_password");
        user.setRole(Role.USER);
        user = userRepository.save(user);

        WorkspaceRequestDTO wsDto = new WorkspaceRequestDTO();
        wsDto.setName("Integration Room");
        wsDto.setType("MEETING_ROOM");
        wsDto.setPricePerHour(BigDecimal.valueOf(500));
        wsDto.setCapacity(10);

        workspaceService.createWorkspace(wsDto);

        Long workspaceId = workspaceRepository.findAll().get(0).getId();

        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        bookingService.createBooking(user.getId(), workspaceId, start, end);

        List<Booking> bookings = bookingRepository.findAll();

        assertFalse(bookings.isEmpty(), "Список бронювань не має бути пустим");
        assertEquals(1, bookings.size(), "Має бути рівно 1 бронювання");

        Booking savedBooking = bookings.get(0);
        assertEquals(user.getId(), savedBooking.getUser().getId(), "ID юзера має збігатися");
        assertEquals(workspaceId, savedBooking.getWorkspace().getId(), "ID кімнати має збігатися");
        assertEquals("CONFIRMED", savedBooking.getStatus().name(), "Статус має бути CONFIRMED");
    }
}