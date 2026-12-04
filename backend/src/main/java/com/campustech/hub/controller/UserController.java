package com.campustech.hub.controller;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrator-only endpoints for internal user registration and listing.
 */
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Registro interno y consulta de usuarios (solo ADMIN)")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(
            summary = "Registrar usuario interno",
            description = "Crea una cuenta USER o ADMIN. Disponible unicamente para administradores.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de registro invalidos"),
        @ApiResponse(responseCode = "401", description = "Autenticacion requerida o token invalido"),
        @ApiResponse(responseCode = "403", description = "Permisos insuficientes (solo ADMIN)"),
        @ApiResponse(responseCode = "409", description = "El correo ya se encuentra registrado")
    })
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Consulta todos los usuarios registrados en la plataforma (solo ADMIN).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de usuarios obtenido"),
        @ApiResponse(responseCode = "401", description = "Autenticacion requerida o token invalido"),
        @ApiResponse(responseCode = "403", description = "Permisos insuficientes (solo ADMIN)")
    })
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }
}
