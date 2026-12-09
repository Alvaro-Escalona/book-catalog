package com.example.catalog.service;

/** El libro solicitado no existe en el catálogo. */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String message) {
        super(message);
    }
}
