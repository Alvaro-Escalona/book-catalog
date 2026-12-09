package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.model.Book;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
        return toResponse(find(id));
    }

    public BookResponseDTO create(BookRequestDTO request) {
        validate(request);
        long id = nextId.getAndIncrement();
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        find(id);
        validate(request);
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public void delete(Long id) {
        if (books.remove(id) == null) {
            throw new BookNotFoundException("Book not found: " + id);
        }
    }

    private Book find(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new BookNotFoundException("Book not found: " + id);
        }
        return book;
    }

    private static void validate(BookRequestDTO request) {
        if (request == null) {
            throw new InvalidBookException("Book data is required");
        }
        if (isBlank(request.isbn())) {
            throw new InvalidBookException("ISBN must not be blank");
        }
        if (isBlank(request.title())) {
            throw new InvalidBookException("Title must not be blank");
        }
        if (isBlank(request.author())) {
            throw new InvalidBookException("Author must not be blank");
        }
        if (request.year() < 0) {
            throw new InvalidBookException("Year must be zero or positive");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.id(), book.isbn(), book.title(), book.author(), book.year());
    }
}
