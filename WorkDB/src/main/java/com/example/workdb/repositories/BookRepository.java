package com.example.workdb.repositories;

import com.example.workdb.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface BookRepository extends JpaRepository<Book, Long> {

    // По названию / автору
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    // Диапазоны
    Page<Book> findByPriceBetween(BigDecimal min, BigDecimal max, Pageable pageable);
    Page<Book> findByPublishedYearBetween(int from, int to, Pageable pageable);


    Page<Book> findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndPriceBetweenAndPublishedYearBetween(
            String title, String author, BigDecimal min, BigDecimal max, int yearFrom, int yearTo, Pageable pageable
    );
}
