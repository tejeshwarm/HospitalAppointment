// src/main/java/com/example/hospitalappointmentsystem/service/AppointmentService.java
package com.hospital.HospitalAppointmentSystemApplication.service;

import com.hospital.HospitalAppointmentSystemApplication.exception.ResourceNotFoundException;
import com.hospital.HospitalAppointmentSystemApplication.model.Appointment;
import com.hospital.HospitalAppointmentSystemApplication.model.User;
import com.hospital.HospitalAppointmentSystemApplication.model.enums.ERole;
import com.hospital.HospitalAppointmentSystemApplication.repository.AppointmentRepository;
import com.hospital.HospitalAppointmentSystemApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing Appointment-related business logic.
 * This class interacts with the AppointmentRepository and UserRepository
 * to perform operations related to appointment booking, viewing, and management.
 */
@Service // Marks this class as a Spring Service
public class AppointmentService {

    @Autowired // Injects an instance of AppointmentRepository
    private AppointmentRepository appointmentRepository;

    @Autowired // Injects an instance of UserRepository to fetch patient/doctor details
    private UserRepository userRepository;

    /**
     * Books a new appointment.
     * Validates if the patient and doctor exist and if the doctor is available at the requested time.
     *
     * @param patientId The ID of the patient booking the appointment.
     * @param doctorId The ID of the doctor for the appointment.
     * @param appointmentDateTime The desired date and time for the appointment.
     * @param reason The reason for the appointment.
     * @return The newly created Appointment object.
     * @throws ResourceNotFoundException if patient or doctor is not found.
     * @throws IllegalArgumentException if the doctor is not actually a DOCTOR role or is already booked.
     */
    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime appointmentDateTime, String reason) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));

        // Ensure the selected user is actually a doctor
        boolean isDoctor = doctor.getRoles().stream()
                .anyMatch(role -> role.getName().equals(ERole.ROLE_DOCTOR));

        if (!isDoctor) {
            throw new IllegalArgumentException("User with ID " + doctorId + " is not a doctor.");
        }

        // Check for doctor's availability
        if (appointmentRepository.existsByDoctorAndAppointmentDateTime(doctor, appointmentDateTime)) {
            throw new IllegalArgumentException("Doctor is already booked at this time.");
        }

        Appointment appointment = new Appointment(patient, doctor, appointmentDateTime, reason);
        return appointmentRepository.save(appointment);
    }

    /**
     * Retrieves an appointment by its ID.
     * @param id The ID of the appointment to retrieve.
     * @return An Optional containing the Appointment if found, otherwise empty.
     */
    public Optional<Appointment> getAppointmentById(String id) {
        return appointmentRepository.findById(id);
    }

    /**
     * Retrieves all appointments for a specific patient.
     * @param patientId The ID of the patient.
     * @return A list of appointments for the given patient.
     * @throws ResourceNotFoundException if the patient is not found.
     */
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));
        return appointmentRepository.findByPatient(patient);
    }

    /**
     * Retrieves all appointments for a specific doctor.
     * @param doctorId The ID of the doctor.
     * @return A list of appointments for the given doctor.
     * @throws ResourceNotFoundException if the doctor is not found.
     */
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
        return appointmentRepository.findByDoctor(doctor);
    }

    /**
     * Updates an existing appointment's details.
     * Only certain fields like status, date/time, or reason might be updatable.
     * This method assumes the patient and doctor references remain the same.
     *
     * @param id The ID of the appointment to update.
     * @param updatedAppointment The Appointment object with updated information.
     * @return The updated Appointment object.
     * @throws ResourceNotFoundException if the appointment is not found.
     */
    public Appointment updateAppointment(String id, Appointment updatedAppointment) {
        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));

        // Update allowed fields. For example, status, reason, or even reschedule if logic permits.
        existingAppointment.setAppointmentDateTime(updatedAppointment.getAppointmentDateTime());
        existingAppointment.setReason(updatedAppointment.getReason());
        existingAppointment.setStatus(updatedAppointment.getStatus());

        // Re-check doctor availability if appointmentDateTime is changed
        if (appointmentRepository.existsByDoctorAndAppointmentDateTime(existingAppointment.getDoctor(), updatedAppointment.getAppointmentDateTime()) &&
                !existingAppointment.getId().equals(updatedAppointment.getId())) { // Exclude itself from the check
            throw new IllegalArgumentException("Doctor is already booked at this new time.");
        }

        return appointmentRepository.save(existingAppointment);
    }

    /**
     * Deletes an appointment by its ID.
     * @param id The ID of the appointment to delete.
     * @throws ResourceNotFoundException if the appointment is not found.
     */
    public void deleteAppointment(String id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        appointmentRepository.delete(appointment);
    }
}
