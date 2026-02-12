package com.coworking.controller;

import com.coworking.service.BookingService;
import com.coworking.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final BookingService bookingService;
    private final LogService logService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String dashboard(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("logs", logService.getAllLogs());
        return "admin";
    }
}
