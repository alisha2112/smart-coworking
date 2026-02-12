package com.coworking.service;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.dto.WorkspaceResponseDTO;
import com.coworking.model.document.WorkspaceDetail;
import com.coworking.model.entity.Workspace;
import com.coworking.repository.jpa.WorkspaceRepository;
import com.coworking.repository.mongo.WorkspaceDetailRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkspaceService {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceDetailRepository workspaceDetailRepository;

    @Transactional
    public void createWorkspace(WorkspaceRequestDTO dto) {
        Workspace workspace = new Workspace();
        workspace.setName(dto.getName());
        workspace.setType(dto.getType());
        workspace.setPricePerHour(dto.getPricePerHour());
        workspace.setCapacity(dto.getCapacity());

        Workspace savedWorkspace = workspaceRepository.save(workspace);

        WorkspaceDetail detail = WorkspaceDetail.builder()
                .workspaceId(savedWorkspace.getId())
                .description(dto.getDescription())
                .amenities(dto.getAmenities())
                .build();

        workspaceDetailRepository.save(detail);
    }

    public List<WorkspaceResponseDTO> getAllWorkspaces() {
        List<Workspace> workspaces = workspaceRepository.findAll();
        List<WorkspaceDetail> details = workspaceDetailRepository.findAll();

        Map<Long, WorkspaceDetail> detailsMap = details.stream()
                .collect(Collectors.toMap(WorkspaceDetail::getWorkspaceId, Function.identity()));

        return workspaces.stream()
                .map(ws -> {
                    WorkspaceDetail detail = detailsMap.get(ws.getId());

                    return WorkspaceResponseDTO.builder()
                            .id(ws.getId())
                            .name(ws.getName())
                            .type(ws.getType())
                            .pricePerHour(ws.getPricePerHour())
                            .capacity(ws.getCapacity())
                            .description(detail != null ? detail.getDescription() : "")
                            .amenities(detail != null ? detail.getAmenities() : null)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public WorkspaceResponseDTO getWorkspaceById(Long id) {
        Workspace ws = workspaceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found: " + id));

        WorkspaceDetail detail = workspaceDetailRepository.findByWorkspaceId(id)
                .orElse(new WorkspaceDetail());

        return WorkspaceResponseDTO.builder()
                .id(ws.getId())
                .name(ws.getName())
                .type(ws.getType())
                .pricePerHour(ws.getPricePerHour())
                .capacity(ws.getCapacity())
                .description(detail.getDescription() != null ? detail.getDescription() : "No description available.")
                .amenities(detail.getAmenities() != null ? detail.getAmenities() : Collections.emptyMap())
                .build();
    }
}
