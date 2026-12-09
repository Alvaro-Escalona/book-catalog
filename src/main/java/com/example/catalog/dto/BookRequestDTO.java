package com.example.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Datos que el cliente envía para crear o modificar un libro. */
public record BookRequestDTO(
        @NotBlank(message = "ISBN must not be blank") String isbn,
        @NotBlank(message = "Title must not be blank") String title,
        @NotBlank(message = "Author must not be blank") String author,
        @Min(value = 0, message = "Year must be zero or positive") int year) {
}
