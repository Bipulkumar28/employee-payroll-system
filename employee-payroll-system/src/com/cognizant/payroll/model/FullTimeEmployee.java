package com.cognizant.payroll.model;

import java.time.LocalDate;

/**
 * Full-time salaried employee with monthly base salary, performance bonus,
 * and standard tax/provident fund deductions.
 */
public class FullTimeEmployee extends Employee {

    public static final double TAX_RATE = 0.12;
    public static final double PF_RATE = 0.05;

    private double monthlyBaseSalary;
    private double monthlyBonus;

    public FullTimeEmployee(
            String id,
            String name,
            String email,
            String department,
            LocalDate joinDate,
            double monthlyBaseSalary,
            double monthlyBonus) {
        super(id, name, email, department, joinDate);
        setMonthlyBaseSalary(monthlyBaseSalary);
        setMonthlyBonus(monthlyBonus);
    }

    @Override
    public String getEmployeeType() {
        return "FULL_TIME";
    }

    public double getMonthlyBaseSalary() {
        return monthlyBaseSalary;
    }

    public final void setMonthlyBaseSalary(double monthlyBaseSalary) {
        this.monthlyBaseSalary = requireNonNegative(monthlyBaseSalary, "Monthly base salary");
    }

    public double getMonthlyBonus() {
        return monthlyBonus;
    }

    public final void setMonthlyBonus(double monthlyBonus) {
        this.monthlyBonus = requireNonNegative(monthlyBonus, "Monthly bonus");
    }

    @Override
    public double calculateGrossPay() {
        return monthlyBaseSalary + monthlyBonus;
    }

    public double calculateDeductions() {
        return calculateGrossPay() * (TAX_RATE + PF_RATE);
    }

    @Override
    public double calculateNetPay() {
        return calculateGrossPay() - calculateDeductions();
    }

    @Override
    public String getPayBreakdown() {
        double gross = calculateGrossPay();
        double deductions = calculateDeductions();
        return String.format(
                "Base: $%.2f + Bonus: $%.2f = Gross: $%.2f | Deductions (17%%): -$%.2f | Net: $%.2f",
                monthlyBaseSalary, monthlyBonus, gross, deductions, calculateNetPay());
    }
}
