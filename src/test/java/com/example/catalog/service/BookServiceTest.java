package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias con almacenamiento real (sin mocks): la semilla de la
 * entrega 4 solo comprueba que el controlador delega en el servicio.
 */
class BookServiceTest {

    private final BookService service = new BookService();
    private final BookRequestDTO request = new BookRequestDTO("978-1", "DDD", "Evans", 2003);

    @Test
    void createsAndStoresBookWithGeneratedId() {
        BookResponseDTO created = service.create(request);

        assertNotNull(created.id());
        assertEquals("978-1", created.isbn());
        assertEquals("DDD", created.title());
        assertEquals(created, service.get(created.id()));
    }

    @Test
    void listsStoredBooksInCreationOrder() {
        BookResponseDTO first = service.create(request);
        BookResponseDTO second = service.create(new BookRequestDTO("978-2", "Refactoring", "Fowler", 1999));

        assertEquals(List.of(first, second), service.list());
    }

    @Test
    void generatesIndependentIncreasingIds() {
        BookResponseDTO first = service.create(request);
        BookResponseDTO second = service.create(request);

        assertNotEquals(first.id(), second.id());
        assertTrue(second.id() > first.id());
    }

    @Test
    void updatesExistingBookKeepingItsId() {
        BookResponseDTO created = service.create(request);

        BookResponseDTO updated = service.update(created.id(),
                new BookRequestDTO("978-1", "DDD 2", "Evans", 2004));

        assertEquals(created.id(), updated.id());
        assertEquals("DDD 2", updated.title());
        assertEquals(2004, updated.year());
        assertEquals(updated, service.get(created.id()));
    }

    @Test
    void deletesExistingBook() {
        BookResponseDTO created = service.create(request);

        service.delete(created.id());

        assertTrue(service.list().isEmpty());
        assertThrows(BookNotFoundException.class, () -> service.get(created.id()));
    }

    @Test
    void getOfMissingBookThrowsNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void updateOfMissingBookThrowsNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.update(99L, request));
    }

    @Test
    void deleteOfMissingBookThrowsNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.delete(99L));
    }

    @Test
    void rejectsBlankFieldsWithoutStoringAnything() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", " ", "Evans", 2003)));
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO(" ", "DDD", "Evans", 2003)));
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", "DDD", "", 2003)));
        assertTrue(service.list().isEmpty());
    }

    @Test
    void rejectsNegativeYear() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", "DDD", "Evans", -1)));
    }

    @Test
    void updateRejectsInvalidRequestWithoutChangingStoredBook() {
        BookResponseDTO created = service.create(request);

        assertThrows(InvalidBookException.class,
                () -> service.update(created.id(), new BookRequestDTO("978-1", " ", "Evans", 2003)));
        assertEquals(created, service.get(created.id()));
    }
}
