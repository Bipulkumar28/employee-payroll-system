package com.cognizant.payroll.model;

import com.cognizant.payroll.exception.InvalidInputException;

import java.time.LocalDate;

/**
 * Contract employee paid by hourly rate and logged monthly hours,
 * with a flat 10% TDS (tax deducted at source).
 */
public class ContractEmployee extends Employee {

    public static final double TDS_RATE = 0.10;
    public static final int MAX_MONTHLY_HOURS = 300;

    private double hourlyRate;
    private int hoursWorked;

    public ContractEmployee(
            String id,
            String name,
            String email,
            String department,
            LocalDate joinDate,
            double hourlyRate,
            int hoursWorked) {
        super(id, name, email, department, joinDate);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    @Override
    public String getEmployeeType() {
        return "CONTRACT";
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public final void setHourlyRate(double hourlyRate) {
        this.hourlyRate = requireNonNegative(hourlyRate, "Hourly rate");
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public final void setHoursWorked(int hoursWorked) {
        if (hoursWorked < 0 || hoursWorked > MAX_MONTHLY_HOURS) {
            throw new InvalidInputException(
                    "Hours worked must be between 0 and " + MAX_MONTHLY_HOURS + ".");
        }
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculateGrossPay() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public double calculateNetPay() {
        return calculateGrossPay() * (1.0 - TDS_RATE);
    }

    @Override
    public String getPayBreakdown() {
        double gross = calculateGrossPay();
        double tds = gross * TDS_RATE;
        return String.format(
                "%d hrs x $%.2f/hr = Gross: $%.2f | TDS (10%%): -$%.2f | Net: $%.2f",
                hoursWorked, hourlyRate, gross, tds, calculateNetPay());
    }
}
