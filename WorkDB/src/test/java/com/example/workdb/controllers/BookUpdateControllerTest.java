package com.example.workdb.controllers;

import com.example.workdb.entities.Book;
import com.example.workdb.repositories.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookUpdateControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper om;
    @MockBean BookRepository repo;

    @Test
    void put_existing_returnsOk() throws Exception {
        Book existing = new Book(1L, "Old", "A", "9780132350884", 2000, new BigDecimal("10"));
        Book updated  = new Book(1L, "New", "B", "9780321125217", 2005, new BigDecimal("20"));

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Book.class))).thenReturn(updated);

        mockMvc.perform(put("/api/books/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New")))
                .andExpect(jsonPath("$.price").value(20));
    }

    @Test
    void put_absent_returns404() throws Exception {
        Book incoming = new Book(null, "X","Y","9780132350884", 2010, new BigDecimal("10"));
        when(repo.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/books/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(incoming)))
                .andExpect(status().isNotFound());
    }

    @Test
    void patch_partial_update_returnsOk() throws Exception {
        Book existing = new Book(5L, "Old", "A", "9780132350884", 2000, new BigDecimal("10"));
        when(repo.findById(5L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        String patchJson = """
          {"price": 99.99}
        """;

        mockMvc.perform(patch("/api/books/{id}", 5L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(99.99))
                .andExpect(jsonPath("$.title", is("Old")));
    }

    @Test
    void put_invalid_returns400() throws Exception {
        Book bad = new Book(null, "", "A", "9780132350884", 2000, new BigDecimal("10")); // пустой title
        mockMvc.perform(put("/api/books/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }
}
