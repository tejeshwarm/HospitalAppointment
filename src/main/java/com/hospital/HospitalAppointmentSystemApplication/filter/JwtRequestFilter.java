// src/main/java/com/example/hospitalappointmentsystem/filter/JwtRequestFilter.java
package com.hospital.HospitalAppointmentSystemApplication.filter;

import com.hospital.HospitalAppointmentSystemApplication.service.UserDetailsServiceImpl;
import com.hospital.HospitalAppointmentSystemApplication.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Custom filter to intercept incoming HTTP requests and validate JWT tokens.
 * This filter extends OncePerRequestFilter to ensure it's executed only once per request.
 * If a valid JWT is found in the Authorization header, it authenticates the user
 * and sets the authentication in Spring Security's SecurityContext.
 */
@Component // Marks this class as a Spring component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired // Injects an instance of UserDetailsServiceImpl to load user details
    private UserDetailsServiceImpl userDetailsService;

    @Autowired // Injects an instance of JwtUtil for JWT operations (validation, extraction)
    private JwtUtil jwtUtil;

    /**
     * This method is executed for every incoming HTTP request.
     * It extracts the JWT from the Authorization header, validates it,
     * and sets the authentication in the SecurityContext if the token is valid.
     *
     * @param request The HttpServletRequest object.
     * @param response The HttpServletResponse object.
     * @param filterChain The FilterChain to proceed with the request.
     * @throws ServletException If a servlet-specific error occurs.
     * @throws IOException If an I/O error occurs.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Get the Authorization header from the request
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // Check if the Authorization header exists and starts with "Bearer "
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7); // Extract the JWT token (after "Bearer ")
            username = jwtUtil.extractUsername(jwt); // Extract username from the JWT
        }

        // If username is extracted and no authentication is currently set in the SecurityContext
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load UserDetails for the extracted username
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // Validate the JWT token against the loaded UserDetails
            if (jwtUtil.validateToken(jwt, userDetails)) {
                // If the token is valid, create an authentication token
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                // Set details from the request (e.g., remote IP address)
                usernamePasswordAuthenticationToken
                        .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set the authentication in the SecurityContextHolder
                // This marks the user as authenticated for the current request
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
        }
        // Continue the filter chain
        filterChain.doFilter(request, response);
    }
}
