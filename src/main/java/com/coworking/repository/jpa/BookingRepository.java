package com.coworking.repository.jpa;

import com.coworking.model.entity.Booking;
import com.coworking.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT COUNT(b) > 0 FROM Booking b " +
    "WHERE b.workspace.id = :workspaceId " +
    "AND ((:start < b.endTime) AND (:end > b.startTime))")
    boolean existsOverlappingBooking(@Param("workspaceId") Long workspaceId,
                                     @Param("start")LocalDateTime start,
                                     @Param("end")LocalDateTime end);

    List<Booking> findByUserOrderByStartTimeDesc(User user);
    List<Booking> findAllByOrderByStartTimeDesc();

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.user.id = :userId AND b.workspace.id = :workspaceId")
    boolean existsByUserIdAndWorkspaceId(Long userId, Long workspaceId);
    boolean existsByWorkspaceId(Long workspaceId);
}
