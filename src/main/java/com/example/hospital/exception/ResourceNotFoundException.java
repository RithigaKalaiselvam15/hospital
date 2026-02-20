package com.example.hospital.exception;

/**
 * Custom exception thrown when a requested resource is not found in the system.
 * <p>
 * This exception is used across services and controllers to indicate that
 * a specific entity (e.g., Patient, Doctor, Appointment, Prescription, Bill)
 * does not exist.
 * </p>
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     *
     * @param message the detail message explaining which resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
