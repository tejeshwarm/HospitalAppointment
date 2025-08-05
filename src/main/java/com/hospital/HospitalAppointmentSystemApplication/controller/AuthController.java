// src/main/java/com/example/hospitalappointmentsystem/controller/AuthController.java
package com.hospital.HospitalAppointmentSystemApplication.controller;

import com.hospital.HospitalAppointmentSystemApplication.model.Role;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.model.enums.ERole;
import com.hospital.HospitalAppointmentSystemApplication.repository.RoleRepository;
import com.hospital.HospitalAppointmentSystemApplication.repository.UserRepository;
import com.hospital.HospitalAppointmentSystemApplication.util.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

/**
 * REST Controller for user authentication operations, including registration and login.
 */
@RestController // Marks this class as a REST controller, handling incoming web requests
@RequestMapping("/api/auth") // Base path for all endpoints in this controller
public class AuthController {

    @Autowired // Injects the AuthenticationManager for user authentication
    private AuthenticationManager authenticationManager;

    @Autowired // Injects UserRepository for database operations on User entities
    private UserRepository userRepository;

    @Autowired // Injects RoleRepository for database operations on Role entities
    private RoleRepository roleRepository;

    @Autowired // Injects PasswordEncoder for hashing passwords
    private PasswordEncoder encoder;

    @Autowired // Injects JwtUtil for generating JWT tokens
    private JwtUtil jwtUtil;

    /**
     * Handles user login requests.
     * Authenticates the user with provided credentials and returns a JWT token if successful.
     *
     * @param loginRequest A map containing "username" and "password" for login.
     * @return ResponseEntity with JWT token and success message, or error message.
     */
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Authenticate the user using Spring Security's AuthenticationManager
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            // Set the authenticated user in the SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate JWT token for the authenticated user
            String jwt = jwtUtil.generateToken(authentication.getName());

            // Return success response with the JWT token
            return ResponseEntity.ok(new JwtResponse(jwt, "User authenticated successfully!"));
        } catch (Exception e) {
            // Return error response if authentication fails
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Invalid username or password!");
        }
    }

    /**
     * Handles user registration requests.
     * Registers a new user with default role (ROLE_PATIENT) or specified roles.
     *
     * @param signUpRequest A map containing user registration details (username, email, password, roles).
     * @return ResponseEntity with success message or error message.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        // Check if username already exists
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body("Error: Username is already taken!");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User(signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword())); // Encode password before saving

        Set<String> strRoles = signUpRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        // Assign roles based on request, default to ROLE_PATIENT if no roles specified
        if (strRoles == null || strRoles.isEmpty()) {
            Role patientRole = roleRepository.findByName(ERole.ROLE_PATIENT)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(patientRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    case "doctor":
                        Role doctorRole = roleRepository.findByName(ERole.ROLE_DOCTOR)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(doctorRole);
                        break;
                    default:
                        Role patientRole = roleRepository.findByName(ERole.ROLE_PATIENT)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(patientRole);
                }
            });
        }

        user.setRoles(roles); // Set the determined roles for the user
        userRepository.save(user); // Save the new user to the database

        return ResponseEntity.ok("User registered successfully!");
    }

    // Inner class for Login Request payload
    @Data // Lombok to generate getters/setters
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    // Inner class for Sign Up Request payload
    @Data // Lombok to generate getters/setters
    public static class SignUpRequest {
        @NotBlank
        @Size(min = 3, max = 20)
        private String username;

        @NotBlank
        @Size(max = 50)
        @Email
        private String email;

        @NotBlank
        @Size(min = 6, max = 40)
        private String password;

        private Set<String> roles; // Optional: roles can be specified during signup
    }

    // Inner class for JWT Response payload
    @Data // Lombok to generate getters/setters
    @AllArgsConstructor // Lombok to generate all-args constructor
    public static class JwtResponse {
        private String token;
        private String message;
    }
}
