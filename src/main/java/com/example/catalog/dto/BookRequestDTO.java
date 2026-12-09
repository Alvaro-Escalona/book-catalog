package com.example.catalog.dto;

/** Datos que el cliente envía para crear o modificar un libro. */
public record BookRequestDTO(String isbn, String title, String author, int year) {
}
