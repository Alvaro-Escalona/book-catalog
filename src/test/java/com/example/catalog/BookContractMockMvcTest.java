package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas MockMvc del contrato completo sobre el CRUD real (sin mocks):
 * verbos, códigos, Location, DTOs y cuerpo uniforme de error.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookContractMockMvcTest {

    @Autowired MockMvc mvc;

    private static final String VALID = """
            {"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
            """;

    private String create() throws Exception {
        return mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/books/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.isbn").value("978-1"))
                .andExpect(jsonPath("$.title").value("DDD"))
                .andExpect(jsonPath("$.author").value("Evans"))
                .andExpect(jsonPath("$.year").value(2003))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void getCollectionStartsEmpty() throws Exception {
        mvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void postCreatesWithLocationAndRepresentation() throws Exception {
        create();
    }

    @Test
    void getByIdReturnsStoredBook() throws Exception {
        String location = create();

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DDD"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void putReplacesBookKeepingTheSameId() throws Exception {
        String location = create();
        String id = location.substring(location.lastIndexOf('/') + 1);

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("""
                        {"isbn":"978-2","title":"Refactoring","author":"Fowler","year":1999}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Long.parseLong(id)))
                .andExpect(jsonPath("$.isbn").value("978-2"))
                .andExpect(jsonPath("$.title").value("Refactoring"))
                .andExpect(jsonPath("$.year").value(1999));
    }

    @Test
    void deleteReturns204WithoutBodyAndRemovesTheBook() throws Exception {
        String location = create();

        mvc.perform(delete(location))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mvc.perform(get("/books")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getMissingBookReturnsNotFoundPayload() throws Exception {
        mvc.perform(get("/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void putMissingBookReturnsNotFoundPayload() throws Exception {
        mvc.perform(put("/books/99").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void deleteMissingBookReturnsNotFoundPayload() throws Exception {
        mvc.perform(delete("/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void invalidBookReturnsValidationErrorPayload() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content("""
                        {"isbn":"978-1","title":" ","author":"Evans","year":-1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("title")))
                .andExpect(jsonPath("$.message", containsString("year")))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void malformedJsonReturnsBadRequestPayload() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
