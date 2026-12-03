package com.campustech.hub.controller;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.dto.WorkshopStatusRequest;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for creating, querying, updating, and changing status of technical workshops.
 */
@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Workshops", description = "Technical workshops catalog and administration endpoints")
public class WorkshopController {

    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a workshop",
            description = "Creates a new workshop in PROGRAMADO status. Restricted to ADMIN users.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Workshop created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid workshop request payload"),
        @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions (ADMIN required)")
    })
    public ResponseEntity<WorkshopResponse> createWorkshop(
            @Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workshopService.createWorkshop(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
            summary = "List workshops",
            description = "Lists workshops with real-time seat availability, optionally filtered by status and/or category.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Workshops retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status filter value"),
        @ApiResponse(responseCode = "401", description = "Authentication required or invalid token")
    })
    public ResponseEntity<List<WorkshopResponse>> listWorkshops(
            @Parameter(description = "Optional operational status filter")
                    @RequestParam(required = false)
                    WorkshopStatus status,
            @Parameter(description = "Optional case-insensitive category filter")
                    @RequestParam(required = false)
                    String category) {
        return ResponseEntity.ok(workshopService.listWorkshops(status, category));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
            summary = "Get workshop by ID",
            description = "Retrieves detailed workshop information including occupied and available spots.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Workshop found"),
        @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
        @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<WorkshopResponse> getWorkshopById(@PathVariable Long id) {
        return ResponseEntity.ok(workshopService.getWorkshopById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update a workshop",
            description = "Updates workshop details and capacity. Restricted to ADMIN users.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Workshop updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid workshop request payload"),
        @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions (ADMIN required)"),
        @ApiResponse(responseCode = "404", description = "Workshop not found"),
        @ApiResponse(
                responseCode = "409",
                description = "Max capacity cannot be lower than current enrolled attendees")
    })
    public ResponseEntity<WorkshopResponse> updateWorkshop(
            @PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.ok(workshopService.updateWorkshop(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update workshop status",
            description = "Updates the operational lifecycle status of a workshop. Restricted to ADMIN users.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Workshop status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status request payload"),
        @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions (ADMIN required)"),
        @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<WorkshopResponse> updateWorkshopStatus(
            @PathVariable Long id, @Valid @RequestBody WorkshopStatusRequest request) {
        return ResponseEntity.ok(workshopService.updateWorkshopStatus(id, request));
    }
}
