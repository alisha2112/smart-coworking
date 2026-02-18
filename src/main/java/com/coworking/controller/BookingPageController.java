package com.coworking.controller;

import com.coworking.dto.BookingRequestDTO;
import com.coworking.exception.ResourceConflictException;
import com.coworking.model.entity.User;
import com.coworking.repository.jpa.UserRepository; // Потрібен, щоб дістати ID юзера
import com.coworking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingPageController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @PostMapping("/create")
    public String createBooking(BookingRequestDTO bookingRequest,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            bookingService.createBooking(
                    user.getId(),
                    bookingRequest.getWorkspaceId(),
                    bookingRequest.getStartTime(),
                    bookingRequest.getEndTime()
            );

            redirectAttributes.addFlashAttribute("successMessage", "Бронювання успішне!");
            return "redirect:/my-bookings";

        } catch (ResourceConflictException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/workspaces/" + bookingRequest.getWorkspaceId();
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelMyBooking(@PathVariable Long id,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBookingByUser(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Бронювання успішно скасовано.");
        } catch (IllegalStateException | SecurityException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Щось пішло не так.");
        }

        return "redirect:/my-bookings";
    }
}
