package com.cognizant.payroll.exception;

/**
 * Thrown when attempting to register an employee whose ID already exists.
 */
public class DuplicateEmployeeException extends RuntimeException {

    public DuplicateEmployeeException(String employeeId) {
        super("Employee with ID '" + employeeId + "' already exists.");
    }
}
