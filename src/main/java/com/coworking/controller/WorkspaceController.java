package com.coworking.controller;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.dto.WorkspaceResponseDTO;
import com.coworking.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {
    private final WorkspaceService workspaceService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> create(@RequestBody WorkspaceRequestDTO dto) {
        workspaceService.createWorkspace(dto);
        return ResponseEntity.ok("Workspace created successfully!");
    }

    @GetMapping
    public ResponseEntity<List<WorkspaceResponseDTO>> getAll() {
        return ResponseEntity.ok(workspaceService.getAllWorkspaces(null, null, Pageable.unpaged()).getContent());
    }
}
