package com.example.workdb.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

private Long Id;
private String Name;
private String Surname;
private String Email;

    public Author(Long id) {
        Id = id;
    }

    public Author(String email, String surname, String name) {
        Email = email;
        Surname = surname;
        Name = name;
    }

    public Author(Long id, String name, String surname, String email) {
        Id = id;
        Name = name;
        Surname = surname;
        Email = email;
    }

    public Author() {

    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getSurname() {
        return Surname;
    }

    public void setSurname(String surname) {
        Surname = surname;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }
}
