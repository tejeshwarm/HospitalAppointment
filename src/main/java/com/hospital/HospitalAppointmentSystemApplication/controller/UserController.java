// src/main/java/com/example/hospitalappointmentsystem/controller/UserController.java
package com.hospital.HospitalAppointmentSystemApplication.controller;

import com.hospital.HospitalAppointmentSystemApplication.exception.ResourceNotFoundException;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing User entities.
 * This controller provides endpoints for retrieving, updating, and deleting users.
 * Access to these endpoints is secured using Spring Security's role-based authorization.
 */
@RestController // Marks this class as a REST controller
@RequestMapping("/api/admin/users") // Base path for all endpoints in this controller, typically admin-only
public class UserController {

    @Autowired // Injects an instance of UserService
    private UserService userService;

    /**
     * Retrieves all users.
     * This endpoint is accessible only by users with the 'ADMIN' role.
     * @return A ResponseEntity containing a list of all users.
     */
    @GetMapping // Maps HTTP GET requests to /api/admin/users
    @PreAuthorize("hasRole('ADMIN')") // Requires the authenticated user to have the 'ADMIN' role
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Retrieves a single user by their ID.
     * This endpoint is accessible only by users with the 'ADMIN' role.
     * @param id The ID of the user to retrieve.
     * @return A ResponseEntity containing the User object if found.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @GetMapping("/{id}") // Maps HTTP GET requests to /api/admin/users/{id}
    @PreAuthorize("hasRole('ADMIN')") // Requires the authenticated user to have the 'ADMIN' role
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        User user = userService.getUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        return ResponseEntity.ok(user);
    }

    /**
     * Updates an existing user's details.
     * This endpoint is accessible only by users with the 'ADMIN' role.
     * @param id The ID of the user to update.
     * @param userDetails The User object with updated information.
     * @return A ResponseEntity containing the updated User object.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @PutMapping("/{id}") // Maps HTTP PUT requests to /api/admin/users/{id}
    @PreAuthorize("hasRole('ADMIN')") // Requires the authenticated user to have the 'ADMIN' role
    public ResponseEntity<User> updateUser(@PathVariable String id, @Valid @RequestBody User userDetails) {
        User updatedUser = userService.updateUser(id, userDetails);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Deletes a user by their ID.
     * This endpoint is accessible only by users with the 'ADMIN' role.
     * @param id The ID of the user to delete.
     * @return A ResponseEntity indicating successful deletion.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @DeleteMapping("/{id}") // Maps HTTP DELETE requests to /api/admin/users/{id}
    @PreAuthorize("hasRole('ADMIN')") // Requires the authenticated user to have the 'ADMIN' role
    public ResponseEntity<HttpStatus> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
    }
}
