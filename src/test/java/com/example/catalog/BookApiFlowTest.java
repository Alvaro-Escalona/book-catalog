package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Flujo real del CRUD (sin mocks): alta, consulta, modificación y borrado.
 * El contrato de éxito no cambia desde la entrega 3, así que se conserva
 * aunque se active otra semilla.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookApiFlowTest {

    @Autowired MockMvc mvc;

    private static final String BOOK = """
            {"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
            """;

    private String create() throws Exception {
        return mvc.perform(post("/books").contentType("application/json").content(BOOK))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/books/")))
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void fullCrudFlow() throws Exception {
        mvc.perform(get("/books")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

        String location = create();
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DDD"));

        mvc.perform(put(location).contentType("application/json").content("""
                        {"isbn":"978-1","title":"DDD 2","author":"Evans","year":2004}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DDD 2"))
                .andExpect(jsonPath("$.year").value(2004));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(get("/books")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void createsIndependentResources() throws Exception {
        String first = create();
        String second = create();

        mvc.perform(get(first)).andExpect(status().isOk());
        mvc.perform(get(second)).andExpect(status().isOk());
        mvc.perform(get("/books")).andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(delete(first)).andExpect(status().isNoContent());
        mvc.perform(get(second)).andExpect(status().isOk());
        mvc.perform(get("/books")).andExpect(jsonPath("$", hasSize(1)));
    }
}
