package com.coworking.controller;

import com.coworking.dto.BookingRequestDTO;
import com.coworking.model.entity.Booking;
import com.coworking.service.BookingService;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class WorkspacePageController {
    private final WorkspaceService workspaceService;
    private final BookingService bookingService;

    @GetMapping("/catalog")
    public String showCatalog(@RequestParam(required = false) String type,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              Model model) {
        if (type != null && type.isEmpty()) {
            type = null;
        }

        model.addAttribute("workspaces", workspaceService.getAllWorkspaces(type, maxPrice));
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedMaxPrice", maxPrice);
        return "catalog";
    }

    @GetMapping("/workspaces/{id}")
    public String showWorkspaceDetails(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("workspace", workspaceService.getWorkspaceById(id));
        model.addAttribute("bookingRequest", new BookingRequestDTO());

        boolean canReview = false;
        if (principal != null) {
            canReview = workspaceService.canReview(id, principal.getName());
        }

        model.addAttribute("canReview", canReview);

        return "details";
    }

    @GetMapping("/my-bookings")
    public String myBookings(Model model, Principal principal) {
        List<Booking> bookings = bookingService.getUserBookings(principal.getName());
        model.addAttribute("bookings", bookings);
        return "my-bookings";
    }
}
