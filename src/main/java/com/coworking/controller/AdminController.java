package com.coworking.controller;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.dto.WorkspaceResponseDTO;
import com.coworking.service.BookingService;
import com.coworking.service.LogService;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final BookingService bookingService;
    private final LogService logService;
    private final WorkspaceService workspaceService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("logs", logService.getAllLogs());
        model.addAttribute("workspaces", workspaceService.getAllWorkspaces());
        return "admin/admin";
    }

    @GetMapping("/workspaces/new")
    public String showCreateForm(Model model) {
        model.addAttribute("workspace", new WorkspaceRequestDTO());
        return "admin/workspace-form";
    }

    @PostMapping("/workspaces")
    public String createWorkspace(@ModelAttribute WorkspaceRequestDTO dto,
                                  @RequestParam(required = false) List<String> amenityItems) {

        Map<String, Object> amenities = new HashMap<>();
        if (amenityItems != null) {
            for (String item : amenityItems) {
                amenities.put(item, true);
            }
        }
        dto.setAmenities(amenities);

        workspaceService.createWorkspace(dto);

        return "redirect:/catalog";
    }

    @GetMapping("/workspaces/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        WorkspaceResponseDTO existing = workspaceService.getWorkspaceById(id);
        model.addAttribute("workspace", existing);
        model.addAttribute("isEditMode", true);
        return "admin/workspace-form";
    }

    @PostMapping("/workspaces/{id}")
    public String updateWorkspace(@PathVariable Long id,
                                  @ModelAttribute WorkspaceRequestDTO dto,
                                  @RequestParam(required = false) List<String> amenityItems) {
        Map<String, Object> amenities = new HashMap<>();
        if (amenityItems != null) {
            for (String item : amenityItems) amenities.put(item, true);
        }
        dto.setAmenities(amenities);
        workspaceService.updateWorkspace(id, dto);
        return "redirect:/admin";
    }
}
