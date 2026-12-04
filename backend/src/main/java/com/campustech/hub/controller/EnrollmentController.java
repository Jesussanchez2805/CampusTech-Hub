package com.campustech.hub.controller;

import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.dto.WorkshopAttendeeResponse;
import com.campustech.hub.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Inscripciones", description = "Inscripcion a talleres, cupos y asistentes")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/workshops/{workshopId}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Inscribirse a un taller (solo USER)",
            description = "Registra la inscripcion del participante autenticado validando estado PROGRAMADO, cupo disponible y no duplicidad.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Inscripcion creada"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "Taller no programado, lleno o inscripcion duplicada")
    })
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable Long workshopId, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enrollUser(workshopId, auth.getName()));
    }

    @GetMapping("/enrollments/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Historial de inscripciones del usuario autenticado",
            description = "Consulta todos los talleres a los que se ha inscrito el participante autenticado.")
    @ApiResponse(responseCode = "200", description = "Listado de inscripciones")
    public ResponseEntity<List<EnrollmentResponse>> myEnrollments(Authentication auth) {
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(auth.getName()));
    }

    @DeleteMapping("/workshops/{workshopId}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Cancelar inscripcion (solo si el taller esta PROGRAMADO)",
            description = "Elimina la inscripcion del participante y libera automaticamente el cupo mientras el taller siga PROGRAMADO.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Inscripcion cancelada"),
            @ApiResponse(responseCode = "404", description = "Inscripcion no encontrada"),
            @ApiResponse(responseCode = "409", description = "El taller ya no esta PROGRAMADO")
    })
    public ResponseEntity<Void> cancel(@PathVariable Long workshopId, Authentication auth) {
        enrollmentService.cancelEnrollment(workshopId, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/workshops/{workshopId}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Asistentes inscritos en un taller (solo ADMIN)",
            description = "Devuelve la lista de participantes inscritos en un taller para control de asistencia.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de asistentes"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<List<WorkshopAttendeeResponse>> attendees(@PathVariable Long workshopId) {
        return ResponseEntity.ok(enrollmentService.getWorkshopAttendees(workshopId));
    }
}
