// src/main/java/com/example/hospitalappointmentsystem/repository/AppointmentRepository.java
package com.hospital.HospitalAppointmentSystemApplication.repository;

import com.hospital.HospitalAppointmentSystemApplication.model.Appointment;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for managing Appointment entities in MongoDB.
 * Extends MongoRepository to provide standard CRUD operations.
 */
@Repository // Marks this interface as a Spring Data repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {

    /**
     * Finds all appointments for a specific patient.
     * @param patient The User object representing the patient.
     * @return A list of appointments for the given patient.
     */
    List<Appointment> findByPatient(User patient);

    /**
     * Finds all appointments for a specific doctor.
     * @param doctor The User object representing the doctor.
     * @return A list of appointments for the given doctor.
     */
    List<Appointment> findByDoctor(User doctor);

    /**
     * Finds appointments for a specific doctor within a given date range.
     * @param doctor The User object representing the doctor.
     * @param startDateTime The start of the date range.
     * @param endDateTime The end of the date range.
     * @return A list of appointments for the doctor within the specified range.
     */
    List<Appointment> findByDoctorAndAppointmentDateTimeBetween(User doctor, LocalDateTime startDateTime, LocalDateTime endDateTime);

    /**
     * Checks if a doctor has an existing appointment at a specific date and time.
     * This is useful for preventing double bookings.
     * @param doctor The User object representing the doctor.
     * @param appointmentDateTime The specific date and time to check.
     * @return true if an appointment exists for the doctor at that time, false otherwise.
     */
    Boolean existsByDoctorAndAppointmentDateTime(User doctor, LocalDateTime appointmentDateTime);
}
