package com.campustech.hub.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/test");

    private void assertError(ResponseEntity<ApiErrorResponse> response, HttpStatus status, String message) {
        assertEquals(status, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(status.value(), body.status());
        assertEquals(status.getReasonPhrase(), body.error());
        assertEquals(message, body.message());
        assertEquals("/api/test", body.path());
        assertNotNull(body.timestamp());
    }

    @Test
    void notFound_devuelve404() {
        assertError(handler.handleNotFound(new ResourceNotFoundException("No existe"), request),
                HttpStatus.NOT_FOUND, "No existe");
    }

    @Test
    void reglasDeNegocio_devuelven409() {
        assertError(handler.handleConflict(new BusinessRuleException("Regla"), request),
                HttpStatus.CONFLICT, "Regla");
        assertError(handler.handleConflict(new WorkshopFullException("Lleno"), request),
                HttpStatus.CONFLICT, "Lleno");
        assertError(handler.handleConflict(new DuplicateEnrollmentException("Duplicada"), request),
                HttpStatus.CONFLICT, "Duplicada");
    }

    @Test
    void validacion_devuelve400ConCampo() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult binding = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(binding);
        when(binding.getFieldErrors()).thenReturn(List.of(
                new FieldError("workshopRequest", "title", "no debe estar vacio")));

        assertError(handler.handleValidation(ex, request),
                HttpStatus.BAD_REQUEST, "title: no debe estar vacio");
    }

    @Test
    void autenticacion_devuelve401() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleAuth(new BadCredentialsException("x"), request);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(401, response.getBody().status());
    }

    @Test
    void accesoDenegado_devuelve403() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleDenied(new AccessDeniedException("x"), request);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(403, response.getBody().status());
    }

    @Test
    void formatoInvalidoOParametro_devuelven400() {
        HttpMessageNotReadableException jsonError =
                new HttpMessageNotReadableException("bad json", new MockHttpInputMessage(new byte[0]));
        MethodArgumentTypeMismatchException paramError =
                new MethodArgumentTypeMismatchException("INVALIDO", Enum.class, "status", null, null);

        assertError(handler.handleBadRequest(jsonError, request),
                HttpStatus.BAD_REQUEST, "Formato de solicitud o parametro invalido");
        assertError(handler.handleBadRequest(paramError, request),
                HttpStatus.BAD_REQUEST, "Formato de solicitud o parametro invalido");
    }

    @Test
    void errorGenerico_devuelve500SinExponerDetalles() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleGeneric(new RuntimeException("detalle interno secreto"), request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().message().contains("secreto"));
    }
}
