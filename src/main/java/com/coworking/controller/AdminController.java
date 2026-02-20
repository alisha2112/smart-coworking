package com.coworking.controller;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.dto.WorkspaceResponseDTO;
import com.coworking.service.BookingService;
import com.coworking.service.FileStorageService;
import com.coworking.service.LogService;
import com.coworking.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    private final FileStorageService fileStorageService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("logs", logService.getAllLogs());
        model.addAttribute("workspaces", workspaceService.getAllWorkspaces(null, null, Pageable.unpaged()).getContent());
        return "admin/admin";
    }

    @GetMapping("/workspaces/new")
    public String showCreateForm(Model model) {
        model.addAttribute("workspace", new WorkspaceRequestDTO());
        return "admin/workspace-form";
    }

    @PostMapping("/workspaces")
    public String createWorkspace(@Valid @ModelAttribute("workspace") WorkspaceRequestDTO dto,
                                  BindingResult bindingResult,
                                  @RequestParam(required = false) List<String> amenityItems,
                                  @RequestParam("image") org.springframework.web.multipart.MultipartFile file,
                                  org.springframework.ui.Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEditMode", false);
            return "admin/workspace-form";
        }

        if (!file.isEmpty()) {
            String fileName = fileStorageService.storeFile(file);
            dto.setImageUrl(fileName);
        }

        Map<String, Object> amenities = new HashMap<>();
        if (amenityItems != null) {
            for (String item : amenityItems) amenities.put(item, true);
        }
        dto.setAmenities(amenities);

        workspaceService.createWorkspace(dto);
        return "redirect:/admin";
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
                                  @Valid @ModelAttribute("workspace") WorkspaceRequestDTO dto,
                                  BindingResult bindingResult,
                                  @RequestParam(required = false) List<String> amenityItems,
                                  @RequestParam("image") MultipartFile file,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEditMode", true);
            return "admin/workspace-form";
        }

        if (!file.isEmpty()) {
            String fileName = fileStorageService.storeFile(file);
            dto.setImageUrl(fileName);
        }

        Map<String, Object> amenities = new HashMap<>();
        if (amenityItems != null) {
            for (String item : amenityItems) amenities.put(item, true);
        }
        dto.setAmenities(amenities);
        workspaceService.updateWorkspace(id, dto);

        return "redirect:/admin";
    }

    @PostMapping("/workspaces/{id}/delete")
    public String deleteWorkspace(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            workspaceService.deleteWorkspace(id);
            redirectAttributes.addFlashAttribute("successMessage", "Кімнату успішно видалено!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Сталася помилка при видаленні.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Бронювання успішно скасовано.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Помилка при скасуванні: " + e.getMessage());
        }
        return "redirect:/admin";
    }
}
