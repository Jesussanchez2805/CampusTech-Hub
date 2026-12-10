package com.campustech.hub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Comentario no debe exceder los 200 caracteres")
        String comentario,

        @NotNull(message = "Puntuacion es requerida")
        @Min(value = 1, message = "puntuacion minima de 1")
        @Max(value = 5, message = "Puntuacion maxima de 5")
        Integer puntuacion) {
}

