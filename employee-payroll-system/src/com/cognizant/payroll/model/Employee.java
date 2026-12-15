package com.cognizant.payroll.model;

import com.cognizant.payroll.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Abstract base class representing common state and behavior for all employees.
 */
public abstract class Employee implements Payable {

    private final String id;
    private String name;
    private String email;
    private String department;
    private final LocalDate joinDate;

    protected Employee(String id, String name, String email, String department, LocalDate joinDate) {
        this.id = requireNonBlank(id, "Employee ID").toUpperCase();
        setName(name);
        setEmail(email);
        setDepartment(department);
        if (joinDate == null) {
            throw new InvalidInputException("Join date cannot be null.");
        }
        if (joinDate.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Join date cannot be in the future.");
        }
        this.joinDate = joinDate;
    }

    public abstract String getEmployeeType();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = requireNonBlank(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        String cleaned = requireNonBlank(email, "Email");
        if (!cleaned.contains("@") || !cleaned.contains(".")) {
            throw new InvalidInputException("Invalid email format: " + cleaned);
        }
        this.email = cleaned.toLowerCase();
    }

    public String getDepartment() {
        return department;
    }

    public final void setDepartment(String department) {
        this.department = requireNonBlank(department, "Department");
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public int getTenureYears() {
        return Period.between(joinDate, LocalDate.now()).getYears();
    }

    protected static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    protected static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new InvalidInputException(fieldName + " must be a non-negative number.");
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | %-10s | Dept: %-12s | Net Pay: $%.2f",
                id, name, getEmployeeType(), department, calculateNetPay());
    }
}
