package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Data access operations for {@link Workshop} entities.
 */
public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    List<Workshop> findByStatus(WorkshopStatus status);

    List<Workshop> findByCategoryIgnoreCase(String category);

    List<Workshop> findByStatusAndCategoryIgnoreCase(WorkshopStatus status, String category);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Workshop w WHERE w.id = :id")
    Optional<Workshop> findByIdForUpdate(@Param("id") Long id);
}
