package com.khaleef.employeeems.exception;

/** Thrown when trying to create an employee with an email that's already in use. */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
