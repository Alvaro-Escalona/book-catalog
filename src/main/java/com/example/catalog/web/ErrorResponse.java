package com.example.catalog.web;

import java.time.Instant;

/** Cuerpo uniforme de error de la API. */
public record ErrorResponse(String error, String message, Instant timestamp) {

    public static ErrorResponse of(String error, String message) {
        return new ErrorResponse(error, message, Instant.now());
    }
}
