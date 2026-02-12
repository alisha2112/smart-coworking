package com.coworking.controller;

import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/catalog")
@RequiredArgsConstructor
public class WorkspacePageController {

    private final WorkspaceService workspaceService;

    @GetMapping
    public String showCatalog(Model model) {
        model.addAttribute("workspaces", workspaceService.getAllWorkspaces());
        return "catalog";
    }
}