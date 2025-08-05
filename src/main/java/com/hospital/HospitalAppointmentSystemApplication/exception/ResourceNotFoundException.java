// src/main/java/com/example/hospitalappointmentsystem/exception/ResourceNotFoundException.java
package com.hospital.HospitalAppointmentSystemApplication.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception to be thrown when a resource (e.g., User, Appointment)
 * is not found in the database.
 *
 * It is annotated with @ResponseStatus(value = HttpStatus.NOT_FOUND)
 * so that Spring Boot automatically returns an HTTP 404 Not Found status
 * when this exception is thrown from a controller method.
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND) // Sets the HTTP status code for this exception
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L; // Recommended for Serializable classes

    /**
     * Constructor for ResourceNotFoundException.
     * @param message The detail message (which is saved for later retrieval by the getMessage() method).
     */
    public ResourceNotFoundException(String message) {
        super(message); // Call the constructor of the parent class (RuntimeException)
    }
}
