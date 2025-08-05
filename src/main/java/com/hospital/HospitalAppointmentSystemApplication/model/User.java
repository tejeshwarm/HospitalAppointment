// src/main/java/com/example/hospitalappointmentsystem/model/User.java
package com.hospital.HospitalAppointmentSystemApplication.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a User entity in the MongoDB database.
 * This document stores user details, including username, email, password, and associated roles.
 */
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString methods
@Document(collection = "users") // Specifies that this class maps to a MongoDB collection named "users"
public class User {
    @Id // Marks this field as the primary identifier for the document in MongoDB
    private String id;

    @NotBlank // Ensures the username is not null and contains at least one non-whitespace character
    @Size(max = 20) // Specifies the maximum size of the username
    @Indexed(unique = true) // Creates a unique index on the username field for faster lookups and uniqueness enforcement
    private String username;

    @NotBlank // Ensures the email is not null and contains at least one non-whitespace character
    @Size(max = 50) // Specifies the maximum size of the email
    @Email // Validates that the string is a well-formed email address
    @Indexed(unique = true) // Creates a unique index on the email field
    private String email;

    @NotBlank // Ensures the password is not null and contains at least one non-whitespace character
    @Size(max = 120) // Specifies the maximum size of the password (after encoding)
    private String password;

    @DBRef // Establishes a database reference to the 'roles' collection. This means roles are stored in a separate collection.
    private Set<Role> roles = new HashSet<>(); // A set to store multiple roles for a user

    /**
     * Default constructor. Required by Spring Data MongoDB.
     */
    public User() {
    }

    /**
     * Constructor to create a User with specified username, email, and password.
     * @param username The user's chosen username.
     * @param email The user's email address.
     * @param password The user's password (will be encoded before saving).
     */
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
