package com.coworking.service;

import com.coworking.dto.ReviewRequestDTO;
import com.coworking.dto.WorkspaceRequestDTO;
import com.coworking.dto.WorkspaceResponseDTO;
import com.coworking.model.document.Review;
import com.coworking.model.document.WorkspaceDetail;
import com.coworking.model.entity.User;
import com.coworking.model.entity.Workspace;
import com.coworking.repository.jpa.BookingRepository;
import com.coworking.repository.jpa.UserRepository;
import com.coworking.repository.jpa.WorkspaceRepository;
import com.coworking.repository.mongo.WorkspaceDetailRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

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
                .imageUrl(dto.getImageUrl())
                .amenities(dto.getAmenities())
                .build();

        workspaceDetailRepository.save(detail);
    }

    @Transactional
    public void updateWorkspace(Long id, WorkspaceRequestDTO dto) {
        Workspace workspace = workspaceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));

        workspace.setName(dto.getName());
        workspace.setType(dto.getType());
        workspace.setPricePerHour(dto.getPricePerHour());
        workspace.setCapacity(dto.getCapacity());
        workspaceRepository.save(workspace);

        WorkspaceDetail detail = workspaceDetailRepository.findByWorkspaceId(id)
                .orElse(new WorkspaceDetail());

        if (detail.getWorkspaceId() == null) {
            detail.setWorkspaceId(id);
        }

        detail.setDescription(dto.getDescription());
        detail.setAmenities(dto.getAmenities());

        if (dto.getImageUrl() != null && !dto.getImageUrl().isEmpty()) {
            detail.setImageUrl(dto.getImageUrl());
        }

        workspaceDetailRepository.save(detail);
    }

    @Transactional
    public void deleteWorkspace(Long id) {
        boolean hasBookings = bookingRepository.existsByWorkspaceId(id);

        if (hasBookings) {
            throw new IllegalStateException("Не можна видалити цю кімнату, оскільки з нею пов'язані бронювання. Спочатку скасуйте їх або архівуйте кімнату.");
        }

        workspaceDetailRepository.deleteByWorkspaceId(id);
        workspaceRepository.deleteById(id);
    }

    public Page<WorkspaceResponseDTO> getAllWorkspaces(String type, BigDecimal maxPrice, Pageable pageable) {
        Page<Workspace> workspacePage = workspaceRepository.findByFilters(type, maxPrice, pageable);
        List<WorkspaceDetail> details = workspaceDetailRepository.findAll();

        Map<Long, WorkspaceDetail> detailsMap = details.stream()
                .collect(Collectors.toMap(
                        WorkspaceDetail::getWorkspaceId,
                        java.util.function.Function.identity(),
                        (existing, replacement) -> existing
                ));

        return workspacePage.map(ws -> {
                    WorkspaceDetail detail = detailsMap.get(ws.getId());

                    return WorkspaceResponseDTO.builder()
                            .id(ws.getId())
                            .name(ws.getName())
                            .type(ws.getType())
                            .pricePerHour(ws.getPricePerHour())
                            .capacity(ws.getCapacity())
                            .description(detail != null ? detail.getDescription() : "")
                            .imageUrl(detail != null ? detail.getImageUrl() : null)
                            .amenities(detail != null ? detail.getAmenities() : null)
                            .build();
                });
    }

    public WorkspaceResponseDTO getWorkspaceById(Long id) {
        Workspace ws = workspaceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found: " + id));

        WorkspaceDetail detail = workspaceDetailRepository.findByWorkspaceId(id)
                .orElse(new WorkspaceDetail());

        double averageRating = 0.0;
        int reviewCount = 0;

        if (detail.getReviews() != null && !detail.getReviews().isEmpty()) {
            reviewCount = detail.getReviews().size();
            averageRating = detail.getReviews().stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
        }

        averageRating = Math.round(averageRating * 10.0) / 10.0;

        return WorkspaceResponseDTO.builder()
                .id(ws.getId())
                .name(ws.getName())
                .type(ws.getType())
                .pricePerHour(ws.getPricePerHour())
                .capacity(ws.getCapacity())
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .description(detail.getDescription() != null ? detail.getDescription() : "No description available.")
                .imageUrl(detail.getImageUrl())
                .amenities(detail.getAmenities() != null ? detail.getAmenities() : Collections.emptyMap())
                .reviews(detail.getReviews() != null ? detail.getReviews() : new ArrayList<>())
                .build();
    }

    public void addReview(Long workspaceId, ReviewRequestDTO dto, String authorName) {
        User user = userRepository.findByEmail(authorName)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean hasBooking = bookingRepository.existsByUserIdAndWorkspaceId(user.getId(), workspaceId);

        if (!hasBooking) {
            throw new IllegalArgumentException("Ви не можете залишити відгук, оскільки не бронювали цю кімнату.");
        }

        WorkspaceDetail detail = workspaceDetailRepository.findByWorkspaceId(workspaceId)
                .orElse(new WorkspaceDetail());

        if (detail.getReviews() == null) {
            detail.setReviews(new ArrayList<>());
        }

        Review review = new Review();
        review.setAuthor(user.getFullName() != null ? user.getFullName() : authorName);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setTimestamp(LocalDateTime.now());

        detail.getReviews().add(review);

        if (detail.getWorkspaceId() == null) {
            detail.setWorkspaceId(workspaceId);
        }

        workspaceDetailRepository.save(detail);
    }

    public boolean canReview(Long workspaceId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElse(null);

        if (user == null) return false;

        return bookingRepository.existsByUserIdAndWorkspaceId(user.getId(), workspaceId);
    }
}
