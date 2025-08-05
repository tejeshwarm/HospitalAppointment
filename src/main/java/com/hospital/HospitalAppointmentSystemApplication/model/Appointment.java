// src/main/java/com/example/hospitalappointmentsystem/model/Appointment.java
package com.hospital.HospitalAppointmentSystemApplication.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Represents an Appointment entity in the MongoDB database.
 * This document stores details about a booked appointment,
 * including the patient, doctor, date, time, and status.
 */
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString methods
@Document(collection = "appointments") // Specifies that this class maps to a MongoDB collection named "appointments"
public class Appointment {
    @Id // Marks this field as the primary identifier for the document in MongoDB
    private String id;

    @DBRef // Establishes a database reference to the 'users' collection for the patient
    @NotNull(message = "Patient cannot be null") // Ensures that the patient field is not null
    private User patient;

    @DBRef // Establishes a database reference to the 'users' collection for the doctor
    @NotNull(message = "Doctor cannot be null") // Ensures that the doctor field is not null
    private User doctor;

    @NotNull(message = "Appointment date and time cannot be null") // Ensures the appointmentDateTime is not null
    @FutureOrPresent(message = "Appointment date and time must be in the present or future") // Ensures the date is not in the past
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) // Specifies the format for date and time
    private LocalDateTime appointmentDateTime;

    @NotBlank(message = "Reason for appointment cannot be blank") // Ensures the reason is not null or empty
    private String reason;

    private String status; // e.g., "PENDING", "CONFIRMED", "CANCELLED", "COMPLETED"

    /**
     * Default constructor. Required by Spring Data MongoDB.
     */
    public Appointment() {
        this.status = "PENDING"; // Default status for new appointments
    }

    /**
     * Constructor to create an Appointment with specified patient, doctor, date/time, and reason.
     * The status is set to "PENDING" by default.
     * @param patient The User object representing the patient.
     * @param doctor The User object representing the doctor.
     * @param appointmentDateTime The LocalDateTime of the appointment.
     * @param reason The reason for the appointment.
     */
    public Appointment(User patient, User doctor, LocalDateTime appointmentDateTime, String reason) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDateTime = appointmentDateTime;
        this.reason = reason;
        this.status = "PENDING"; // Default status
    }
}
