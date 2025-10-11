package com.example.workdb.controllers;


import com.example.workdb.entities.Author;
import com.example.workdb.repositories.AuthorRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javafaker.Faker;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.hamcrest.Matcher.*;
import static org.hamcrest.Matchers.is;         // или: import static org.hamcrest.Matchers.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)

    public class AuthorControllerTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
  private  Faker faker ;


    @Test
    public void create_author_valid_data_return_author() throws Exception {
        Author author = new Author();
        author.setEmail(faker.internet().emailAddress());
        author.setName(faker.name().firstName());
        author.setSurname(faker.name().lastName());


        mockMvc.perform(
                post("/api/author")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(author)))
                        .andExpect(status().isOk())
                        .andExpect((ResultMatcher) jsonPath("$.email",is(author.getEmail())))
                        .andExpect((ResultMatcher) jsonPath("$.name",is(author.getName())))
                        .andExpect((ResultMatcher) jsonPath("$.surname",is(author.getSurname())));

    }
    @Test
    public void get_author_existing_id_return_author() throws Exception {

        Author author = new Author();
        author.setEmail(faker.internet().emailAddress());
        author.setName(faker.name().firstName());
        author.setSurname(faker.name().lastName());

Author result = authorRepository.save(author);
        mockMvc.perform(

        get("/api/author/{id}",author.getId())

        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(author)))

                .andExpect(status().isOk())
                .andExpect( jsonPath("$.email", is(result.getEmail())))
                .andExpect(jsonPath("$.name", is(result.getName())))
                .andExpect( jsonPath("$.id").value(result.getId()))
                .andExpect( jsonPath("$.surname", is(result.getSurname())));
    }
}
