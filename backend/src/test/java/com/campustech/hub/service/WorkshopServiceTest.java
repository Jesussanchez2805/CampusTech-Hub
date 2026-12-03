package com.campustech.hub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.dto.WorkshopStatusRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

class WorkshopServiceTest {

    private WorkshopRepository workshopRepository;
    private EnrollmentRepository enrollmentRepository;
    private WorkshopService workshopService;

    @BeforeEach
    void setUp() {
        workshopRepository = mock(WorkshopRepository.class);
        enrollmentRepository = mock(EnrollmentRepository.class);
        workshopService = new WorkshopService(workshopRepository, enrollmentRepository);
    }

    @Test
    void shouldCreateWorkshopWithProgramadoStatusAndTrimmedFields() {
        LocalDateTime eventDate = LocalDateTime.now().plusDays(7);
        WorkshopRequest request =
                new WorkshopRequest(
                        "  Spring Boot Avanzado  ",
                        "  Arquitectura REST con JWT  ",
                        "  Jesus Sanchez  ",
                        "  Backend  ",
                        eventDate,
                        25);

        when(workshopRepository.save(any(Workshop.class)))
                .thenAnswer(
                        invocation -> {
                            Workshop saved = invocation.getArgument(0);
                            ReflectionTestUtils.setField(saved, "id", 1L);
                            return saved;
                        });

        WorkshopResponse response = workshopService.createWorkshop(request);

        assertEquals(1L, response.id());
        assertEquals("Spring Boot Avanzado", response.title());
        assertEquals("Arquitectura REST con JWT", response.description());
        assertEquals("Jesus Sanchez", response.mentorName());
        assertEquals("Backend", response.category());
        assertEquals(WorkshopStatus.PROGRAMADO, response.status());
        assertEquals(25, response.maxCapacity());
        assertEquals(0L, response.occupiedSpots());
        assertEquals(25L, response.availableSpots());
    }

    @Test
    void shouldListWorkshopsFilteredByStatusAndCategoryAndComputeSpots() {
        Workshop w1 = buildWorkshop(10L, "Docker 101", "DevOps", 20, WorkshopStatus.PROGRAMADO);
        when(workshopRepository.findByStatusAndCategoryIgnoreCase(
                        WorkshopStatus.PROGRAMADO, "DevOps"))
                .thenReturn(List.of(w1));
        when(enrollmentRepository.countGroupedByWorkshopId())
                .thenReturn(List.<Object[]>of(new Object[] {10L, 6L}));

        List<WorkshopResponse> responses =
                workshopService.listWorkshops(WorkshopStatus.PROGRAMADO, "  DevOps  ");

        assertEquals(1, responses.size());
        assertEquals(6L, responses.get(0).occupiedSpots());
        assertEquals(14L, responses.get(0).availableSpots());
    }

    @Test
    void shouldListWorkshopsByStatusOnlyWhenCategoryIsBlank() {
        Workshop w1 = buildWorkshop(1L, "Java 21", "Backend", 10, WorkshopStatus.EN_CURSO);
        when(workshopRepository.findByStatus(WorkshopStatus.EN_CURSO)).thenReturn(List.of(w1));
        when(enrollmentRepository.countGroupedByWorkshopId()).thenReturn(List.of());

        List<WorkshopResponse> responses =
                workshopService.listWorkshops(WorkshopStatus.EN_CURSO, "   ");

        assertEquals(1, responses.size());
        assertEquals(WorkshopStatus.EN_CURSO, responses.get(0).status());
        assertEquals(0L, responses.get(0).occupiedSpots());
        assertEquals(10L, responses.get(0).availableSpots());
        verify(workshopRepository).findByStatus(WorkshopStatus.EN_CURSO);
    }

    @Test
    void shouldListWorkshopsByCategoryOnlyWhenStatusIsNull() {
        Workshop w1 = buildWorkshop(2L, "PostgreSQL Tuning", "Datos", 15, WorkshopStatus.PROGRAMADO);
        when(workshopRepository.findByCategoryIgnoreCase("Datos")).thenReturn(List.of(w1));
        when(enrollmentRepository.countGroupedByWorkshopId())
                .thenReturn(List.<Object[]>of(new Object[] {2L, 15L}));

        List<WorkshopResponse> responses = workshopService.listWorkshops(null, " Datos ");

        assertEquals(1, responses.size());
        assertEquals(15L, responses.get(0).occupiedSpots());
        assertEquals(0L, responses.get(0).availableSpots());
        verify(workshopRepository).findByCategoryIgnoreCase("Datos");
    }

    @Test
    void shouldListAllWorkshopsSortedWhenNoFiltersProvided() {
        Workshop w1 = buildWorkshop(3L, "Git Flow", "Herramientas", 12, WorkshopStatus.PROGRAMADO);
        when(workshopRepository.findAll(Sort.by(Sort.Direction.ASC, "eventDateTime")))
                .thenReturn(List.of(w1));
        when(enrollmentRepository.countGroupedByWorkshopId())
                .thenReturn(List.<Object[]>of(new Object[] {3L, 14L}));

        List<WorkshopResponse> responses = workshopService.listWorkshops(null, null);

        assertEquals(1, responses.size());
        assertEquals(14L, responses.get(0).occupiedSpots());
        assertEquals(0L, responses.get(0).availableSpots());
        verify(workshopRepository).findAll(Sort.by(Sort.Direction.ASC, "eventDateTime"));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenWorkshopDoesNotExist() {
        when(workshopRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> workshopService.getWorkshopById(99L));
        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        workshopService.updateWorkshopStatus(
                                99L, new WorkshopStatusRequest(WorkshopStatus.CANCELADO)));
    }

    @Test
    void shouldThrowBusinessRuleExceptionWhenNewCapacityIsLowerThanOccupiedSpots() {
        Workshop existing = buildWorkshop(5L, "Clean Code", "Arquitectura", 20, WorkshopStatus.PROGRAMADO);
        when(workshopRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(enrollmentRepository.countByWorkshopId(5L)).thenReturn(12L);

        WorkshopRequest updateRequest =
                new WorkshopRequest(
                        "Clean Code",
                        "Principios SOLID",
                        "Juan Montoya",
                        "Arquitectura",
                        LocalDateTime.now().plusDays(10),
                        10);

        assertThrows(
                BusinessRuleException.class,
                () -> workshopService.updateWorkshop(5L, updateRequest));
    }

    @Test
    void shouldUpdateWorkshopAndStatusSuccessfullyWhenValid() {
        Workshop existing = buildWorkshop(7L, "REST APIs", "Backend", 20, WorkshopStatus.PROGRAMADO);
        when(workshopRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(enrollmentRepository.countByWorkshopId(7L)).thenReturn(8L);
        when(workshopRepository.save(any(Workshop.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkshopRequest updateRequest =
                new WorkshopRequest(
                        "REST APIs v2",
                        "OpenAPI y seguridad",
                        "Jesus Sanchez",
                        "Backend",
                        LocalDateTime.now().plusDays(5),
                        8);

        WorkshopResponse updated = workshopService.updateWorkshop(7L, updateRequest);
        assertEquals("REST APIs v2", updated.title());
        assertEquals(8, updated.maxCapacity());
        assertEquals(8L, updated.occupiedSpots());
        assertEquals(0L, updated.availableSpots());

        WorkshopResponse statusUpdated =
                workshopService.updateWorkshopStatus(
                        7L, new WorkshopStatusRequest(WorkshopStatus.FINALIZADO));
        assertEquals(WorkshopStatus.FINALIZADO, statusUpdated.status());
        assertEquals(8L, statusUpdated.occupiedSpots());
    }

    private Workshop buildWorkshop(
            Long id, String title, String category, int maxCapacity, WorkshopStatus status) {
        Workshop workshop =
                new Workshop(
                        title,
                        "Descripción técnica",
                        "Mentor Demo",
                        category,
                        LocalDateTime.now().plusDays(3),
                        maxCapacity,
                        status);
        ReflectionTestUtils.setField(workshop, "id", id);
        return workshop;
    }
}
