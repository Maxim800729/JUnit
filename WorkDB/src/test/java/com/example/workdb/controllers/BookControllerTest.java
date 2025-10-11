package com.example.workdb.controllers;

import com.example.workdb.entities.Book;
import com.example.workdb.repositories.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings({"ALL", "removal"})
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean BookRepository repo;

    @Test
    void create_valid_returnsCreated() throws Exception {
        Book toCreate = new Book(null,"Clean Code","Robert C. Martin","9780132350884",2008,new BigDecimal("39.99"));
        Book saved    = new Book(1L, toCreate.getTitle(), toCreate.getAuthor(), toCreate.getIsbn(), toCreate.getPublishedYear(), toCreate.getPrice());

        when(repo.save(any(Book.class))).thenReturn(saved);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(toCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn", is("9780132350884")));
    }

    @Test
    void get_existing_returnsOk() throws Exception {
        Book b = new Book(10L,"DDD","Eric Evans","9780321125217",2003,new BigDecimal("49.90"));
        when(repo.findById(10L)).thenReturn(Optional.of(b));

        mockMvc.perform(get("/api/books/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DDD")));
    }

    @Test
    void get_absent_returns404() throws Exception {
        when(repo.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
