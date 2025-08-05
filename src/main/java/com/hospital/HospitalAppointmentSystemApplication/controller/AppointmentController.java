// src/main/java/com/example/hospitalappointmentsystem/controller/AppointmentController.java
package com.hospital.HospitalAppointmentSystemApplication.controller;

import com.hospital.HospitalAppointmentSystemApplication.exception.ResourceNotFoundException;
import com.hospital.HospitalAppointmentSystemApplication.model.Appointment;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.service.AppointmentService;
import com.hospital.HospitalAppointmentSystemApplication.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for managing Appointment entities.
 * This controller provides endpoints for booking, viewing, updating, and deleting appointments.
 * Access to these endpoints is secured using Spring Security's role-based authorization.
 */
@RestController // Marks this class as a REST controller
@RequestMapping("/api/appointments") // Base path for all endpoints in this controller
public class AppointmentController {

    @Autowired // Injects an instance of AppointmentService
    private AppointmentService appointmentService;

    @Autowired // Injects an instance of UserService to fetch user details (e.g., current authenticated user)
    private UserService userService;

    /**
     * Books a new appointment.
     * Accessible by PATIENT, DOCTOR, and ADMIN roles.
     * Patients can book for themselves. Doctors/Admins can book for any patient.
     *
     * @param request The BookAppointmentRequest containing appointment details.
     * @return A ResponseEntity with the newly created Appointment object.
     */
    @PostMapping // Maps HTTP POST requests to /api/appointments
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<Appointment> bookAppointment(@Valid @RequestBody BookAppointmentRequest request) {
        // Get the current authenticated user's ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        // Determine the patientId for booking
        String patientIdToBook = request.getPatientId();
        if (patientIdToBook == null || patientIdToBook.isEmpty()) {
            // If patientId is not provided in the request, assume current user is the patient
            patientIdToBook = currentUser.getId();
        } else {
            // If patientId is provided, check if the current user is authorized to book for another patient
            // Only ADMIN or DOCTOR roles can book for other patients
            boolean isAuthorizedToBookForOthers = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_DOCTOR"));
            if (!isAuthorizedToBookForOthers && !patientIdToBook.equals(currentUser.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Forbidden if patient tries to book for someone else
            }
        }

        try {
            Appointment newAppointment = appointmentService.bookAppointment(
                    patientIdToBook,
                    request.getDoctorId(),
                    request.getAppointmentDateTime(),
                    request.getReason()
            );
            return new ResponseEntity<>(newAppointment, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null); // Return bad request for business logic errors
        }
    }

    /**
     * Retrieves a single appointment by its ID.
     * Accessible by PATIENT (if it's their appointment), DOCTOR (if it's their appointment or they are the assigned doctor), and ADMIN roles.
     *
     * @param id The ID of the appointment to retrieve.
     * @return A ResponseEntity containing the Appointment object if found and authorized.
     */
    @GetMapping("/{id}") // Maps HTTP GET requests to /api/appointments/{id}
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        Appointment appointment = appointmentService.getAppointmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));

        // Authorization check: Only admin, the patient, or the doctor of the appointment can view it
        boolean isAuthorized = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ||
                appointment.getPatient().getId().equals(currentUser.getId()) ||
                appointment.getDoctor().getId().equals(currentUser.getId());

        if (!isAuthorized) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Forbidden if not authorized
        }

        return ResponseEntity.ok(appointment);
    }

    /**
     * Retrieves all appointments for the authenticated patient.
     * Accessible by PATIENT role.
     *
     * @return A ResponseEntity containing a list of appointments for the current patient.
     */
    @GetMapping("/patient/me") // Maps HTTP GET requests to /api/appointments/patient/me
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<Appointment>> getMyAppointments() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(currentUser.getId());
        return ResponseEntity.ok(appointments);
    }

    /**
     * Retrieves all appointments for a specific patient (by ID).
     * Accessible by DOCTOR and ADMIN roles.
     *
     * @param patientId The ID of the patient whose appointments to retrieve.
     * @return A ResponseEntity containing a list of appointments for the specified patient.
     */
    @GetMapping("/patient/{patientId}") // Maps HTTP GET requests to /api/appointments/patient/{patientId}
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<List<Appointment>> getAppointmentsForPatient(@PathVariable String patientId) {
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);
        return ResponseEntity.ok(appointments);
    }


    /**
     * Retrieves all appointments for the authenticated doctor.
     * Accessible by DOCTOR role.
     *
     * @return A ResponseEntity containing a list of appointments for the current doctor.
     */
    @GetMapping("/doctor/me") // Maps HTTP GET requests to /api/appointments/doctor/me
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<Appointment>> getMyDoctorAppointments() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(currentUser.getId());
        return ResponseEntity.ok(appointments);
    }

    /**
     * Retrieves all appointments for a specific doctor (by ID).
     * Accessible by ADMIN role.
     *
     * @param doctorId The ID of the doctor whose appointments to retrieve.
     * @return A ResponseEntity containing a list of appointments for the specified doctor.
     */
    @GetMapping("/doctor/{doctorId}") // Maps HTTP GET requests to /api/appointments/doctor/{doctorId}
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Appointment>> getAppointmentsForDoctor(@PathVariable String doctorId) {
        List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * Updates an existing appointment's details.
     * Accessible by DOCTOR and ADMIN roles.
     * Doctors can only update appointments where they are the assigned doctor. Admins can update any.
     *
     * @param id The ID of the appointment to update.
     * @param request The UpdateAppointmentRequest containing updated information.
     * @return A ResponseEntity containing the updated Appointment object.
     */
    @PutMapping("/{id}") // Maps HTTP PUT requests to /api/appointments/{id}
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable String id, @Valid @RequestBody UpdateAppointmentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        Appointment existingAppointment = appointmentService.getAppointmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));

        // Authorization check for doctors: a doctor can only update their own appointments
        boolean isAuthorized = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ||
                existingAppointment.getDoctor().getId().equals(currentUser.getId());

        if (!isAuthorized) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Forbidden if not authorized
        }

        // Create a temporary Appointment object to pass to service, preserving patient/doctor refs
        Appointment updatedAppointmentDetails = new Appointment();
        updatedAppointmentDetails.setId(id); // Ensure ID is set for update
        updatedAppointmentDetails.setAppointmentDateTime(request.getAppointmentDateTime());
        updatedAppointmentDetails.setReason(request.getReason());
        updatedAppointmentDetails.setStatus(request.getStatus());
        updatedAppointmentDetails.setPatient(existingAppointment.getPatient()); // Keep existing patient
        updatedAppointmentDetails.setDoctor(existingAppointment.getDoctor());   // Keep existing doctor

        try {
            Appointment updated = appointmentService.updateAppointment(id, updatedAppointmentDetails);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null); // Return bad request for business logic errors
        }
    }

    /**
     * Deletes an appointment by its ID.
     * Accessible by DOCTOR and ADMIN roles.
     * Doctors can only delete appointments where they are the assigned doctor. Admins can delete any.
     *
     * @param id The ID of the appointment to delete.
     * @return A ResponseEntity indicating successful deletion.
     */
    @DeleteMapping("/{id}") // Maps HTTP DELETE requests to /api/appointments/{id}
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<HttpStatus> deleteAppointment(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        Appointment existingAppointment = appointmentService.getAppointmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));

        // Authorization check for doctors: a doctor can only delete their own appointments
        boolean isAuthorized = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ||
                existingAppointment.getDoctor().getId().equals(currentUser.getId());

        if (!isAuthorized) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Forbidden if not authorized
        }

        appointmentService.deleteAppointment(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
    }

    // Inner class for Book Appointment Request payload
    @Data // Lombok to generate getters/setters
    @NoArgsConstructor // Lombok to generate no-args constructor
    @AllArgsConstructor // Lombok to generate all-args constructor
    public static class BookAppointmentRequest {
        private String patientId; // Optional: if null, assumes current user is patient
        @NotBlank
        private String doctorId;
        @NotNull
        @FutureOrPresent
        private LocalDateTime appointmentDateTime;
        @NotBlank
        private String reason;
    }

    // Inner class for Update Appointment Request payload
    @Data // Lombok to generate getters/setters
    @NoArgsConstructor // Lombok to generate no-args constructor
    @AllArgsConstructor // Lombok to generate all-args constructor
    public static class UpdateAppointmentRequest {
        @NotNull
        @FutureOrPresent
        private LocalDateTime appointmentDateTime;
        @NotBlank
        private String reason;
        @NotBlank
        private String status;
    }
}
