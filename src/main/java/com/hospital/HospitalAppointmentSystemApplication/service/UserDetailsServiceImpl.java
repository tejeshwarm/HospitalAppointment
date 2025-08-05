// src/main/java/com/example/hospitalappointmentsystem/service/UserDetailsServiceImpl.java
package com.hospital.HospitalAppointmentSystemApplication.service;

import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Custom implementation of Spring Security's UserDetailsService interface.
 * This service is responsible for loading user-specific data during the authentication process.
 * It fetches user details from the MongoDB database via UserRepository.
 */
@Service // Marks this class as a Spring Service, indicating it holds business logic
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired // Injects an instance of UserRepository
    private UserRepository userRepository;

    /**
     * Loads user details by username. This method is called by Spring Security
     * to retrieve user information, including roles, for authentication and authorization.
     *
     * @param username The username of the user to load.
     * @return A UserDetails object containing the user's information.
     * @throws UsernameNotFoundException If the user with the given username is not found.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find the user by username in the database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + username));

        // Convert the user's roles into Spring Security GrantedAuthority objects
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());

        // Build and return a Spring Security UserDetails object
        // The password stored in the database is already encoded
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}
