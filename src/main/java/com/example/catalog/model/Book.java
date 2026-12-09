package com.example.catalog.model;

/**
 * Modelo interno del catálogo. No es una entidad JPA: la práctica usa
 * almacenamiento en memoria.
 */
public record Book(Long id, String isbn, String title, String author, int year) {
}
