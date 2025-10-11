package com.example.workdb.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class BookPatchDto {
    // nullable поля — значит “не трогать”
    private String title;
    private String author;

    @Pattern(regexp = "^(?:97[89]\\d{10}|\\d{9}[\\dX])$", message = "ISBN must be ISBN-10 or ISBN-13")
    private String isbn;

    private Integer publishedYear;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;

    // getters/setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getPublishedYear() { return publishedYear; }
    public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
