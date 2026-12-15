package com.cognizant.payroll.exception;

/**
 * Thrown when an employee lookup by ID yields no matching record.
 */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String employeeId) {
        super("No employee found with ID '" + employeeId + "'.");
    }
}
