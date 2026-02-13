package com.coworking.controller;

import com.coworking.dto.ReviewRequestDTO;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewPageController {

    private final WorkspaceService workspaceService;

    @PostMapping("/{workspaceId}")
    public String addReview(@PathVariable Long workspaceId,
                            ReviewRequestDTO reviewDTO,
                            Principal principal) {
        workspaceService.addReview(workspaceId, reviewDTO, principal.getName());

        return "redirect:/workspaces/" + workspaceId;
    }
}