// src/main/java/com/example/hospitalappointmentsystem/util/JwtUtil.java
package com.hospital.HospitalAppointmentSystemApplication.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class for handling JSON Web Tokens (JWT).
 * Provides methods for generating, validating, and extracting information from JWTs.
 */
@Component // Marks this class as a Spring component, making it discoverable for dependency injection
public class JwtUtil {

    // Secret key for signing JWTs, loaded from application.properties
    @Value("${jwt.secret}")
    private String SECRET_KEY;

    // Expiration time for JWTs in milliseconds, loaded from application.properties
    @Value("${jwt.expiration}")
    private long JWT_EXPIRATION_MS;

    /**
     * Extracts the username from a JWT token.
     * @param token The JWT token.
     * @return The username (subject) from the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the expiration date from a JWT token.
     * @param token The JWT token.
     * @return The expiration Date from the token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts a specific claim from the JWT token.
     * @param token The JWT token.
     * @param claimsResolver A function to resolve the desired claim from the Claims object.
     * @param <T> The type of the claim.
     * @return The extracted claim.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extracts all claims from a JWT token.
     * @param token The JWT token.
     * @return All claims as a Claims object.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey()) // Set the signing key for parsing
                .build()
                .parseClaimsJws(token) // Parse the token
                .getBody(); // Get the claims body
    }

    /**
     * Checks if the JWT token is expired.
     * @param token The JWT token.
     * @return true if the token is expired, false otherwise.
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date()); // Check if expiration date is before current date
    }

    /**
     * Validates a JWT token against user details.
     * @param token The JWT token.
     * @param userDetails The UserDetails object containing user information.
     * @return true if the token is valid for the given user, false otherwise.
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // Check if the username matches and the token is not expired
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Generates a JWT token for a given username.
     * @param username The username for whom the token is to be generated.
     * @return The generated JWT token.
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        // You can add custom claims here if needed, e.g., user roles
        return createToken(claims, username);
    }

    /**
     * Creates the JWT token with specified claims and subject (username).
     * @param claims Custom claims to include in the token.
     * @param username The subject of the token (username).
     * @return The built JWT token string.
     */
    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .setClaims(claims) // Set custom claims
                .setSubject(username) // Set the subject (username)
                .setIssuedAt(new Date(System.currentTimeMillis())) // Set issue date
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION_MS)) // Set expiration date
                .signWith(getSignKey(), SignatureAlgorithm.HS256) // Sign the token with the secret key and HS256 algorithm
                .compact(); // Compact the token into a URL-safe string
    }

    /**
     * Decodes the secret key from base64 and returns it as a Key object.
     * @return The signing Key.
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY); // Decode the base64 secret key
        return Keys.hmacShaKeyFor(keyBytes); // Create an HMAC-SHA key from the byte array
    }
}
