package com.coworking.repository.jpa;

import com.coworking.model.entity.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {
    @Query("SELECT w FROM Workspace w WHERE " +
            "(:type IS NULL OR w.type = :type) AND " +
            "(:maxPrice IS NULL OR w.pricePerHour <= :maxPrice)")
    Page<Workspace> findByFilters(@Param("type") String type,
                                  @Param("maxPrice") BigDecimal maxPrice,
                                  Pageable pageable);
}
