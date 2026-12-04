package com.campustech.hub.service;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.dto.WorkshopStatusRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business operations for managing technical workshops and real-time seat availability.
 */
@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;

    public WorkshopService(
            WorkshopRepository workshopRepository, EnrollmentRepository enrollmentRepository) {
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public WorkshopResponse createWorkshop(WorkshopRequest request) {
        Workshop workshop =
                new Workshop(
                        request.title().trim(),
                        request.description().trim(),
                        request.mentorName().trim(),
                        request.category().trim(),
                        request.eventDateTime(),
                        request.maxCapacity(),
                        WorkshopStatus.PROGRAMADO);

        Workshop saved = workshopRepository.save(workshop);
        return toResponse(saved, 0L);
    }

    @Transactional(readOnly = true)
    public List<WorkshopResponse> listWorkshops(WorkshopStatus status, String category) {
        String normalizedCategory =
                (category == null || category.isBlank()) ? null : category.trim();

        List<Workshop> workshops;
        if (status != null && normalizedCategory != null) {
            workshops =
                    workshopRepository.findByStatusAndCategoryIgnoreCase(status, normalizedCategory);
        } else if (status != null) {
            workshops = workshopRepository.findByStatus(status);
        } else if (normalizedCategory != null) {
            workshops = workshopRepository.findByCategoryIgnoreCase(normalizedCategory);
        } else {
            workshops = workshopRepository.findAll(Sort.by(Sort.Direction.ASC, "eventDateTime"));
        }

        Map<Long, Long> occupiedByWorkshopId = loadOccupiedCounts();
        return workshops.stream()
                .map(
                        workshop ->
                                toResponse(
                                        workshop,
                                        occupiedByWorkshopId.getOrDefault(workshop.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkshopResponse getWorkshopById(Long id) {
        Workshop workshop = findWorkshopOrThrow(id);
        long occupiedSpots = enrollmentRepository.countByWorkshopId(id);
        return toResponse(workshop, occupiedSpots);
    }

    @Transactional
    public WorkshopResponse updateWorkshop(Long id, WorkshopRequest request) {
        Workshop workshop = findWorkshopOrThrow(id);
        long occupiedSpots = enrollmentRepository.countByWorkshopId(id);
        if (request.maxCapacity() < occupiedSpots) {
            throw new BusinessRuleException(
                    "Max capacity cannot be lower than current enrolled attendees ("
                            + occupiedSpots
                            + ")");
        }

        workshop.setTitle(request.title().trim());
        workshop.setDescription(request.description().trim());
        workshop.setMentorName(request.mentorName().trim());
        workshop.setCategory(request.category().trim());
        workshop.setEventDateTime(request.eventDateTime());
        workshop.setMaxCapacity(request.maxCapacity());

        Workshop updated = workshopRepository.save(workshop);
        return toResponse(updated, occupiedSpots);
    }

    @Transactional
    public WorkshopResponse updateWorkshopStatus(Long id, WorkshopStatusRequest request) {
        Workshop workshop = findWorkshopOrThrow(id);
        workshop.setStatus(request.status());
        Workshop updated = workshopRepository.save(workshop);
        long occupiedSpots = enrollmentRepository.countByWorkshopId(id);
        return toResponse(updated, occupiedSpots);
    }

    private Workshop findWorkshopOrThrow(Long id) {
        return workshopRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id: " + id));
    }

    private Map<Long, Long> loadOccupiedCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : enrollmentRepository.countGroupedByWorkshopId()) {
            Long workshopId = (Long) row[0];
            Long count = (Long) row[1];
            counts.put(workshopId, count);
        }
        return counts;
    }

    private WorkshopResponse toResponse(Workshop workshop, long occupiedSpots) {
        long availableSpots = Math.max(0L, workshop.getMaxCapacity() - occupiedSpots);
        return new WorkshopResponse(
                workshop.getId(),
                workshop.getTitle(),
                workshop.getDescription(),
                workshop.getMentorName(),
                workshop.getCategory(),
                workshop.getEventDateTime(),
                workshop.getMaxCapacity(),
                occupiedSpots,
                availableSpots,
                workshop.getStatus(),
                workshop.getCreatedAt());
    }
}
