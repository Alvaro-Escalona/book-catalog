package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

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

        assertNull(service.get(created.id()));
        assertTrue(service.list().isEmpty());
    }

    @Test
    void returnsNullForMissingBook() {
        assertNull(service.get(99L));
    }

    @Test
    void updateOfMissingBookReturnsNull() {
        assertNull(service.update(99L, request));
    }

    @Test
    void deleteOfMissingBookSignalsAbsence() {
        assertThrows(NoSuchElementException.class, () -> service.delete(99L));
    }
}
