package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.model.Book;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Reglas y almacenamiento en memoria del catálogo. No conoce tipos HTTP:
 * el controlador es quien decide códigos de estado y cabeceras.
 */
@Service
public class BookService {

    private final Map<Long, Book> books = new LinkedHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<BookResponseDTO> list() {
        return books.values().stream().map(BookService::toResponse).toList();
    }

    public BookResponseDTO get(Long id) {
        Book book = books.get(id);
        return book == null ? null : toResponse(book);
    }

    public BookResponseDTO create(BookRequestDTO request) {
        long id = nextId.getAndIncrement();
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        if (!books.containsKey(id)) {
            return null;
        }
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public void delete(Long id) {
        if (books.remove(id) == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
    }

    private static BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.id(), book.isbn(), book.title(), book.author(), book.year());
    }
}
