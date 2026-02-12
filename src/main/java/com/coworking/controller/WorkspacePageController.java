package com.coworking.controller;

import com.coworking.dto.BookingRequestDTO;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class WorkspacePageController {
    private final WorkspaceService workspaceService;

    @GetMapping("/catalog")
    public String showCatalog(Model model) {
        model.addAttribute("workspaces", workspaceService.getAllWorkspaces());
        return "catalog";
    }

    @GetMapping("/workspaces/{id}")
    public String showWorkspaceDetails(@PathVariable Long id, Model model) {
        model.addAttribute("workspace", workspaceService.getWorkspaceById(id));
        model.addAttribute("bookingRequest", new BookingRequestDTO());
        return "details";
    }

    @GetMapping("/my-bookings")
    public String myBookings() {
        return "my-bookings";
    }
}
