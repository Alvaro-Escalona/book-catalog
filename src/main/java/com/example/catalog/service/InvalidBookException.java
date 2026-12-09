package com.example.catalog.service;

/** Los datos del libro no cumplen las reglas del catálogo. */
public class InvalidBookException extends RuntimeException {

    public InvalidBookException(String message) {
        super(message);
    }
}
