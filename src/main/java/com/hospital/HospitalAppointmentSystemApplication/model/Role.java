// src/main/java/com/example/hospitalappointmentsystem/model/Role.java
package com.hospital.HospitalAppointmentSystemApplication.model;

import com.hospital.HospitalAppointmentSystemApplication.model.enums.ERole;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Represents a Role entity in the MongoDB database.
 * This document stores the unique ID and the name of the role (e.g., ROLE_PATIENT, ROLE_DOCTOR, ROLE_ADMIN).
 */
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString methods
@Document(collection = "roles") // Specifies that this class maps to a MongoDB collection named "roles"
public class Role {
    @Id // Marks this field as the primary identifier for the document in MongoDB
    private String id;

    @Field(name = "name") // Maps this field to a document field named "name" in MongoDB
    private ERole name;

    /**
     * Default constructor. Required by Spring Data MongoDB.
     */
    public Role() {
    }

    /**
     * Constructor to create a Role with a specified ERole name.
     * @param name The name of the role from the ERole enum.
     */
    public Role(ERole name) {
        this.name = name;
    }
}
