// src/main/java/com/example/hospitalappointmentsystem/service/UserService.java
package com.hospital.HospitalAppointmentSystemApplication.service;

import com.hospital.HospitalAppointmentSystemApplication.exception.ResourceNotFoundException;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing User-related business logic.
 * This class interacts with the UserRepository to perform CRUD operations
 * and other business validations for User entities.
 */
@Service // Marks this class as a Spring Service, indicating it holds business logic
public class UserService {

    @Autowired // Injects an instance of UserRepository
    private UserRepository userRepository;

    /**
     * Retrieves all users from the database.
     * @return A list of all User objects.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Retrieves a user by their unique ID.
     * @param id The ID of the user to retrieve.
     * @return An Optional containing the User if found, otherwise empty.
     */
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    /**
     * Creates a new user in the database.
     * Note: Password encoding and role assignment are typically handled in AuthController for registration.
     * This method is more for internal use or admin-level user creation.
     * @param user The User object to save.
     * @return The saved User object.
     */
    public User createUser(User user) {
        // In a real application, you might add more validation or business logic here
        // before saving the user. For example, ensuring roles are valid.
        return userRepository.save(user);
    }

    /**
     * Updates an existing user's information.
     * @param id The ID of the user to update.
     * @param userDetails The User object containing updated information.
     * @return The updated User object.
     * @throws ResourceNotFoundException if the user with the given ID is not found.
     */
    public User updateUser(String id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        // Update fields. Password update should be handled separately for security reasons.
        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        // Do NOT update password directly here. It should be handled via a dedicated password change endpoint.
        user.setRoles(userDetails.getRoles()); // Update roles

        return userRepository.save(user);
    }

    /**
     * Deletes a user by their unique ID.
     * @param id The ID of the user to delete.
     * @throws ResourceNotFoundException if the user with the given ID is not found.
     */
    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        userRepository.delete(user);
    }

    /**
     * Finds a user by username.
     * @param username The username to search for.
     * @return An Optional containing the User if found, otherwise empty.
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Finds a user by email.
     * @param email The email to search for.
     * @return An Optional containing the User if found, otherwise empty.
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
