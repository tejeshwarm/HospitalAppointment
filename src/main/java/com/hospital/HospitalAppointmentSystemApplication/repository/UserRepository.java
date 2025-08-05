// src/main/java/com/example/hospitalappointmentsystem/repository/UserRepository.java
package com.hospital.HospitalAppointmentSystemApplication.repository;

import com.hospital.HospitalAppointmentSystemApplication.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing User entities in MongoDB.
 * Extends MongoRepository to provide standard CRUD operations.
 */
@Repository // Marks this interface as a Spring Data repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Finds a User by their username.
     * @param username The username to search for.
     * @return An Optional containing the found User, or empty if not found.
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a User by their email.
     * @param email The email to search for.
     * @return An Optional containing the found User, or empty if not found.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given username exists.
     * @param username The username to check.
     * @return true if a user with the username exists, false otherwise.
     */
    Boolean existsByUsername(String username);

    /**
     * Checks if a user with the given email exists.
     * @param email The email to check.
     * @return true if a user with the email exists, false otherwise.
     */
    Boolean existsByEmail(String email);
}
