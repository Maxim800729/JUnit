package com.example.workdb.controllers;

import com.example.workdb.entities.Book;
import com.example.workdb.repositories.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookPaginationControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean BookRepository repo;

    @Test
    void first_page_limit10() throws Exception {
        Page<Book> page = new PageImpl<>(
                List.of(
                        new Book(1L,"A","a","9780132350884",2000,new BigDecimal("10")),
                        new Book(2L,"B","b","9780132350885",2001,new BigDecimal("11"))
                ),
                PageRequest.of(0,10, Sort.by("id")),
                12
        );
        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("page","0").param("size","10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.totalElements").value(12));
    }

    @Test
    void concrete_page() throws Exception {
        Page<Book> page = new PageImpl<>(List.of(), PageRequest.of(3, 10), 25);
        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("page", "3").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(3));
    }

    @Test
    void sort_by_price_asc() throws Exception {
        Page<Book> page = new PageImpl<>(
                List.of(
                        new Book(1L,"A","a","9780132350884",2000,new BigDecimal("10")),
                        new Book(2L,"B","b","9780132350885",2001,new BigDecimal("12"))
                ),
                PageRequest.of(0,10, Sort.by("price").ascending()),
                2
        );
        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("sort", "price").param("dir","asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].price").value(10))
                .andExpect(jsonPath("$.content[1].price").value(12));
    }

    @Test
    void sort_by_year_desc() throws Exception {
        Page<Book> page = new PageImpl<>(
                List.of(
                        new Book(1L,"A","a","9780132350884",2020,new BigDecimal("10")),
                        new Book(2L,"B","b","9780132350885",2010,new BigDecimal("12"))
                ),
                PageRequest.of(0,10, Sort.by("publishedYear").descending()),
                2
        );
        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("sort","publishedYear").param("dir","desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].publishedYear").value(2020))
                .andExpect(jsonPath("$.content[1].publishedYear").value(2010));
    }

    @Test
    void empty_page_when_out_of_range() throws Exception {
        Page<Book> empty = Page.empty(PageRequest.of(99, 10));
        when(repo.findAll(any(Pageable.class))).thenReturn(empty);

        mockMvc.perform(get("/api/books/search").param("page","99").param("size","10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }
}
