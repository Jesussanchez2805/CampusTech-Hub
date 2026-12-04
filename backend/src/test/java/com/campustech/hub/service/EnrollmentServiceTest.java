package com.campustech.hub.service;


import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import com.campustech.hub.dto.EnrollmentResponse;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final String EMAIL = "user@campus.com";
    private static final Long WORKSHOP_ID = 10L;
    private static final Long USER_ID = 1L;

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private WorkshopRepository workshopRepository;
    @Mock private UserRepository userRepository;
    @Mock private User user;
    @Mock private Workshop workshop;
    @Mock private EntityManager entityManager;    

    private EnrollmentService service;

    @BeforeEach
    void setUp() {
        service = new EnrollmentService(enrollmentRepository, workshopRepository, userRepository, entityManager);
    }

    private void stubWorkshopAndUser(WorkshopStatus status) {
        when(entityManager.find(Workshop.class, WORKSHOP_ID, LockModeType.PESSIMISTIC_WRITE)).thenReturn(workshop);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(workshop.getStatus()).thenReturn(status);
    }

    @Test
    void enrollUser_exito_guardaInscripcion() {
        stubWorkshopAndUser(WorkshopStatus.PROGRAMADO);
        when(user.getId()).thenReturn(USER_ID);
        when(workshop.getMaxCapacity()).thenReturn(5);
        when(workshop.getTitle()).thenReturn("Spring Boot");
        when(enrollmentRepository.existsByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID)).thenReturn(false);
        when(enrollmentRepository.countByWorkshopId(WORKSHOP_ID)).thenReturn(4L);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        EnrollmentResponse response = service.enrollUser(WORKSHOP_ID, EMAIL);

        assertEquals("Spring Boot", response.workshopTitle());
        assertEquals("PROGRAMADO", response.workshopStatus());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void enrollUser_tallerNoExiste_lanza404() {
        when(entityManager.find(Workshop.class, WORKSHOP_ID, LockModeType.PESSIMISTIC_WRITE)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> service.enrollUser(WORKSHOP_ID, EMAIL));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollUser_tallerNoProgramado_lanzaBusinessRule() {
        for (WorkshopStatus status : new WorkshopStatus[]{
                WorkshopStatus.EN_CURSO, WorkshopStatus.FINALIZADO, WorkshopStatus.CANCELADO}) {
            reset(entityManager, userRepository, workshop);
            stubWorkshopAndUser(status);
            assertThrows(BusinessRuleException.class, () -> service.enrollUser(WORKSHOP_ID, EMAIL));
        }
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollUser_inscripcionDuplicada_lanzaDuplicate() {
        stubWorkshopAndUser(WorkshopStatus.PROGRAMADO);
        when(user.getId()).thenReturn(USER_ID);
        when(enrollmentRepository.existsByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID)).thenReturn(true);

        assertThrows(DuplicateEnrollmentException.class, () -> service.enrollUser(WORKSHOP_ID, EMAIL));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollUser_tallerLleno_lanzaWorkshopFull() {
        stubWorkshopAndUser(WorkshopStatus.PROGRAMADO);
        when(user.getId()).thenReturn(USER_ID);
        when(workshop.getMaxCapacity()).thenReturn(5);
        when(enrollmentRepository.existsByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID)).thenReturn(false);
        when(enrollmentRepository.countByWorkshopId(WORKSHOP_ID)).thenReturn(5L);

        assertThrows(WorkshopFullException.class, () -> service.enrollUser(WORKSHOP_ID, EMAIL));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void cancelEnrollment_exito_eliminaInscripcion() {
        Enrollment enrollment = mock(Enrollment.class);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(USER_ID);
        when(enrollmentRepository.findByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID))
                .thenReturn(Optional.of(enrollment));
        when(enrollment.getWorkshop()).thenReturn(workshop);
        when(workshop.getStatus()).thenReturn(WorkshopStatus.PROGRAMADO);

        service.cancelEnrollment(WORKSHOP_ID, EMAIL);

        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void cancelEnrollment_sinInscripcion_lanza404() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(USER_ID);
        when(enrollmentRepository.findByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.cancelEnrollment(WORKSHOP_ID, EMAIL));
    }

    @Test
    void cancelEnrollment_tallerNoProgramado_lanzaBusinessRule() {
        Enrollment enrollment = mock(Enrollment.class);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(USER_ID);
        when(enrollmentRepository.findByUserIdAndWorkshopId(USER_ID, WORKSHOP_ID))
                .thenReturn(Optional.of(enrollment));
        when(enrollment.getWorkshop()).thenReturn(workshop);
        when(workshop.getStatus()).thenReturn(WorkshopStatus.EN_CURSO);

        assertThrows(BusinessRuleException.class, () -> service.cancelEnrollment(WORKSHOP_ID, EMAIL));
        verify(enrollmentRepository, never()).delete(any(Enrollment.class));
    }

    @Test
    void getWorkshopAttendees_tallerNoExiste_lanza404() {
        when(workshopRepository.findById(WORKSHOP_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getWorkshopAttendees(WORKSHOP_ID));
    }

    @Test
    void getWorkshopAttendees_devuelveListaMapeada() {
        Enrollment enrollment = mock(Enrollment.class);
        LocalDateTime now = LocalDateTime.now();
        when(workshopRepository.findById(WORKSHOP_ID)).thenReturn(Optional.of(workshop));
        when(enrollmentRepository.findByWorkshopId(WORKSHOP_ID)).thenReturn(List.of(enrollment));
        when(enrollment.getId()).thenReturn(7L);
        when(enrollment.getUser()).thenReturn(user);
        when(enrollment.getEnrolledAt()).thenReturn(now);
        when(user.getId()).thenReturn(USER_ID);
        when(user.getName()).thenReturn("Ana");
        when(user.getEmail()).thenReturn(EMAIL);

        var result = service.getWorkshopAttendees(WORKSHOP_ID);

        assertEquals(1, result.size());
        assertEquals("Ana", result.get(0).userName());
        assertEquals(EMAIL, result.get(0).userEmail());
    }
}