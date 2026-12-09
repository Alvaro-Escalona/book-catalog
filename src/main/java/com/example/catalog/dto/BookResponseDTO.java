package com.example.catalog.dto;

/** Representación pública de un libro: el modelo interno no sale del servidor. */
public record BookResponseDTO(Long id, String isbn, String title, String author, int year) {
}
