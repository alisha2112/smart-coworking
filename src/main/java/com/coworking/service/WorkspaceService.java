package com.coworking.service;

import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.model.document.WorkspaceDetail;
import com.coworking.model.entity.Workspace;
import com.coworking.repository.jpa.WorkspaceRepository;
import com.coworking.repository.mongo.WorkspaceDetailRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
