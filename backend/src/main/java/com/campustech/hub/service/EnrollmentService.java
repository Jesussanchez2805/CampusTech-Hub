package com.campustech.hub.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.dto.WorkshopAttendeeResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.exception.WorkshopFullException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             WorkshopRepository workshopRepository,
                             UserRepository userRepository,
                             EntityManager entityManager) {
        this.enrollmentRepository = enrollmentRepository;
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;    
    }

    @Transactional
    public EnrollmentResponse enrollUser(Long workshopId, String userEmail) {
        Workshop workshop = entityManager.find(Workshop.class, workshopId, LockModeType.PESSIMISTIC_WRITE);
        if (workshop == null) {
            throw new ResourceNotFoundException("Taller no encontrado con id " + workshopId);
        }
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));

        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException(
                    "Solo se puede inscribir a talleres en estado PROGRAMADO (estado actual: "
                            + workshop.getStatus() + ")");
        }
        if (enrollmentRepository.existsByUserIdAndWorkshopId(user.getId(), workshopId)) {
            throw new DuplicateEnrollmentException("Ya estas inscrito en este taller");
        }
        long occupied = enrollmentRepository.countByWorkshopId(workshopId);
        if (occupied >= workshop.getMaxCapacity()) {
            throw new WorkshopFullException("El taller no tiene cupos disponibles");
        }

        Enrollment enrollment = new Enrollment(user, workshop);
        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));
        return enrollmentRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void cancelEnrollment(Long workshopId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));
        Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(), workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("No tienes una inscripcion en este taller"));

        if (enrollment.getWorkshop().getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException("Solo se puede cancelar la inscripcion de talleres PROGRAMADOS");
        }
        enrollmentRepository.delete(enrollment);
    }

    @Transactional(readOnly = true)
    public List<WorkshopAttendeeResponse> getWorkshopAttendees(Long workshopId) {
        findWorkshop(workshopId);
        return enrollmentRepository.findByWorkshopId(workshopId).stream()
                .map(e -> new WorkshopAttendeeResponse(
                        e.getId(),
                        e.getUser().getId(),
                        e.getUser().getName(),
                        e.getUser().getEmail(),
                        e.getEnrolledAt()))
                .toList();
    }

    private Workshop findWorkshop(Long id) {
        return workshopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado con id " + id));
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        Workshop w = e.getWorkshop();
        return new EnrollmentResponse(
                e.getId(), w.getId(), w.getTitle(), w.getCategory(), w.getMentorName(),
                w.getEventDateTime(), w.getStatus().name(), e.getEnrolledAt());
    }
}
