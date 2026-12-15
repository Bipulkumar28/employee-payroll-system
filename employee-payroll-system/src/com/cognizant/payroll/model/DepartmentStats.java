package com.cognizant.payroll.model;

/**
 * Immutable summary record representing payroll metrics for one department.
 */
public record DepartmentStats(
        String department,
        long headcount,
        double totalNetPayroll,
        double averageNetPay,
        double highestNetPay
) {
}
