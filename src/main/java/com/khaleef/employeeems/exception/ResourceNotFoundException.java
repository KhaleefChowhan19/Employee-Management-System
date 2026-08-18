package com.khaleef.employeeems.exception;

/** Thrown when a requested employee ID or email doesn't exist in the database. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
