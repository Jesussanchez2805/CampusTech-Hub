package com.campustech.hub.repository;

import com.campustech.hub.model.Enrollment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Data access operations for {@link Enrollment} entities.
 */
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);

    long countByWorkshopId(Long workshopId);

    List<Enrollment> findByUserId(Long userId);

    List<Enrollment> findByWorkshopId(Long workshopId);

    Optional<Enrollment> findByUserIdAndWorkshopId(Long userId, Long workshopId);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.workshop WHERE e.user.id = :userId ORDER BY e.enrolledAt DESC")
    List<Enrollment> findByUserIdWithWorkshop(@Param("userId") Long userId);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.user WHERE e.workshop.id = :workshopId ORDER BY e.enrolledAt ASC")
    List<Enrollment> findByWorkshopIdWithUser(@Param("workshopId") Long workshopId);

    @Query("SELECT e.workshop.id, COUNT(e) FROM Enrollment e GROUP BY e.workshop.id")
    List<Object[]> countGroupedByWorkshopId();
}
