package com.cognizant.payroll.exception;

/**
 * Thrown when user input or domain data fails validation rules.
 */
public class InvalidInputException extends RuntimeException {

    public InvalidInputException(String message) {
        super(message);
    }
}
