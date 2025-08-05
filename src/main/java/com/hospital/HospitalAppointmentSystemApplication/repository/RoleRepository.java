// src/main/java/com/example/hospitalappointmentsystem/repository/RoleRepository.java
package com.hospital.HospitalAppointmentSystemApplication.repository;

import com.hospital.HospitalAppointmentSystemApplication.model.Role;
import com.hospital.HospitalAppointmentSystemApplication.model.enums.ERole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing Role entities in MongoDB.
 * Extends MongoRepository to provide standard CRUD operations.
 */
@Repository // Marks this interface as a Spring Data repository
public interface RoleRepository extends MongoRepository<Role, String> {

    /**
     * Finds a Role by its name (e.g., ROLE_PATIENT, ROLE_DOCTOR, ROLE_ADMIN).
     * Spring Data automatically generates the query based on the method name.
     * @param name The ERole enum value representing the role name.
     * @return An Optional containing the found Role, or empty if not found.
     */
    Optional<Role> findByName(ERole name);
}
