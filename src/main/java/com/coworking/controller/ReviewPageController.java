package com.coworking.controller;

import com.coworking.dto.ReviewRequestDTO;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewPageController {

    private final WorkspaceService workspaceService;

    @PostMapping("/{workspaceId}")
    public String addReview(@PathVariable Long workspaceId,
                            ReviewRequestDTO reviewDTO,
                            Principal principal,
                            RedirectAttributes redirectAttributes) {
        try {
            workspaceService.addReview(workspaceId, reviewDTO, principal.getName());

            redirectAttributes.addFlashAttribute("successMessage", "Дякуємо за ваш відгук!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/workspaces/" + workspaceId;
    }
}