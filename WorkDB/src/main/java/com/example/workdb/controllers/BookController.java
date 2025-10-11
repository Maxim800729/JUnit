package com.example.workdb.controllers;

import com.example.workdb.dtos.BookPatchDto;
import com.example.workdb.entities.Book;
import com.example.workdb.repositories.BookRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository repo;

    public BookController(BookRepository repo) { this.repo = repo; }

    // ====== Read all + pagination (задача 5) ======
    @GetMapping
    public ResponseEntity<List<Book>> getAll() {
        List<Book> books = repo.findAll();
        return books.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(books);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return ResponseEntity.of(repo.findById(id));
    }

    // ====== Create (Задание 1/2) ======
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Book> create(@Valid @RequestBody Book book) {
        if (book.getPublishedYear() > Year.now().getValue()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "publishedYear cannot be in the future");
        }
        Book saved = repo.save(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ====== PUT (полное обновление) — Задание 3 ======
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Book> update(@PathVariable Long id, @Valid @RequestBody Book incoming) {
        if (incoming.getPublishedYear() > Year.now().getValue()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "publishedYear cannot be in the future");
        }

        return repo.findById(id)
                .map(ex -> {
                    ex.setTitle(incoming.getTitle());
                    ex.setAuthor(incoming.getAuthor());
                    ex.setIsbn(incoming.getIsbn());
                    ex.setPublishedYear(incoming.getPublishedYear());
                    ex.setPrice(incoming.getPrice());
                    return ResponseEntity.ok(repo.save(ex));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ====== PATCH (частичное обновление) — Задание 3 ======
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Book> patch(@PathVariable Long id, @Valid @RequestBody BookPatchDto patch) {
        return repo.findById(id)
                .map(ex -> {
                    if (patch.getTitle() != null)  ex.setTitle(patch.getTitle());
                    if (patch.getAuthor() != null) ex.setAuthor(patch.getAuthor());
                    if (patch.getIsbn() != null)   ex.setIsbn(patch.getIsbn());
                    if (patch.getPublishedYear() != null) {
                        int year = patch.getPublishedYear();
                        if (year > Year.now().getValue())
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "publishedYear cannot be in the future");
                        ex.setPublishedYear(year);
                    }
                    if (patch.getPrice() != null)  ex.setPrice(patch.getPrice());
                    return ResponseEntity.ok(repo.save(ex));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ====== Поиск и фильтрация (Задание 4) ======
    // универсальная точка с query-параметрами + пагинация/сортировка (Задание 5)
    @GetMapping("/search")
    public Page<Book> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            // пагинация/сортировка
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir
    ) {
        Sort s = "desc".equalsIgnoreCase(dir) ? Sort.by(sort).descending() : Sort.by(sort).ascending();
        Pageable pageable = PageRequest.of(page, size, s);

        // самые популярные варианты:
        if (title != null && author == null && minPrice == null && yearFrom == null) {
            return repo.findByTitleContainingIgnoreCase(title, pageable);
        }
        if (author != null && title == null && minPrice == null && yearFrom == null) {
            return repo.findByAuthorContainingIgnoreCase(author, pageable);
        }
        if (minPrice != null && maxPrice != null && title == null && author == null && yearFrom == null) {
            return repo.findByPriceBetween(minPrice, maxPrice, pageable);
        }
        if (yearFrom != null && yearTo != null && title == null && author == null && minPrice == null) {
            return repo.findByPublishedYearBetween(yearFrom, yearTo, pageable);
        }
        // комбо — если заданы все сразу (для простоты)
        if (title != null && author != null && minPrice != null && maxPrice != null && yearFrom != null && yearTo != null) {
            return repo.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndPriceBetweenAndPublishedYearBetween(
                    title, author, minPrice, maxPrice, yearFrom, yearTo, pageable
            );
        }
        // дефолт — всё
        return repo.findAll(pageable);
    }
}
