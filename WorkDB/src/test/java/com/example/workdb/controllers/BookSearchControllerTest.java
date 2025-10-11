package com.example.workdb.controllers;

import com.example.workdb.entities.Book;
import com.example.workdb.repositories.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookSearchControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper om;
    @MockBean BookRepository repo;

    @Test
    void search_byTitle_partial_ok() throws Exception {
        Page<Book> page = new PageImpl<>(
                List.of(
                        new Book(1L,"Clean Code","Robert C. Martin","9780132350884",2008,new BigDecimal("39.99")),
                        new Book(2L,"Clean Architecture","Robert C. Martin","9780134494166",2017,new BigDecimal("42.00")),
                        new Book(3L,"Clean Agile","Robert C. Martin","9780135781869",2019,new BigDecimal("35.00"))
                ),
                PageRequest.of(0,10),
                3
        );

        when(repo.findByTitleContainingIgnoreCase(eq("clean"), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("title","clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)));
    }

    @Test
    void search_byAuthor_ok() throws Exception {
        Page<Book> page = new PageImpl<>(
                List.of(
                        new Book(1L,"A","Martin","9780000000001",2000,new BigDecimal("10")),
                        new Book(2L,"B","Martin","9780000000002",2001,new BigDecimal("11")),
                        new Book(3L,"C","Martin","9780000000003",2002,new BigDecimal("12")),
                        new Book(4L,"D","Martin","9780000000004",2003,new BigDecimal("13")),
                        new Book(5L,"E","Martin","9780000000005",2004,new BigDecimal("14"))
                ),
                PageRequest.of(0,10),
                5
        );

        when(repo.findByAuthorContainingIgnoreCase(eq("martin"), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/books/search").param("author","martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)));
    }

    @Test
    void filter_byPriceRange_ok() throws Exception {
        Page<Book> page = new PageImpl<>(List.of(), PageRequest.of(0,10), 4);

        when(repo.findByPriceBetween(eq(new BigDecimal("10")), eq(new BigDecimal("20")), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/books/search")
                        .param("minPrice","10")
                        .param("maxPrice","20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0))); // поставь 4, если вернёшь 4 объекта выше
    }

    @Test
    void filter_byYearRange_ok() throws Exception {
        Page<Book> page = new PageImpl<>(List.of(), PageRequest.of(0,10), 2);

        when(repo.findByPublishedYearBetween(eq(2000), eq(2010), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/books/search")
                        .param("yearFrom","2000")
                        .param("yearTo","2010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0))); // поставь 2, если вернёшь 2 объекта выше
    }
}
