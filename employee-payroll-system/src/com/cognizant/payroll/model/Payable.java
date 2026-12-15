package com.cognizant.payroll.model;

/**
 * Contract for any entity that participates in monthly payroll calculation.
 */
public interface Payable {

    /**
     * Calculates net monthly payout after any applicable deductions.
     *
     * @return net monthly pay
     */
    double calculateNetPay();

    /**
     * Calculates gross monthly payout before deductions.
     *
     * @return gross monthly pay
     */
    double calculateGrossPay();

    /**
     * Returns a human-readable breakdown of how the payout was computed.
     *
     * @return pay breakdown description
     */
    String getPayBreakdown();
}
