package com.cognizant.payroll;

import com.cognizant.payroll.model.DepartmentStats;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.repository.CsvEmployeeRepository;
import com.cognizant.payroll.repository.EmployeeRepository;
import com.cognizant.payroll.repository.JdbcEmployeeRepository;
import com.cognizant.payroll.service.PayrollService;
import com.cognizant.payroll.ui.ConsoleMenu;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application entry point.
 *
 * <p>Usage:</p>
 * <ul>
 *   <li>Default (CSV storage): {@code java -cp out com.cognizant.payroll.Main}</li>
 *   <li>Demo summary mode: {@code java -cp out com.cognizant.payroll.Main --demo}</li>
 *   <li>JDBC database mode: {@code java -cp "out;lib/*" com.cognizant.payroll.Main --jdbc jdbc:sqlite:data/payroll.db}</li>
 * </ul>
 */
public class Main {

    private static final Path DEFAULT_CSV_PATH = Paths.get("data", "employees.csv");
    private static final Path DEFAULT_REPORT_PATH = Paths.get("data", "payroll_report.txt");

    public static void main(String[] args) {
        boolean demoMode = false;
        String jdbcUrl = null;
        String dbUser = null;
        String dbPassword = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--demo" -> demoMode = true;
                case "--jdbc" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Missing JDBC URL after --jdbc");
                        System.exit(1);
                    }
                    jdbcUrl = args[++i];
                }
                case "--user" -> {
                    if (i + 1 < args.length) {
                        dbUser = args[++i];
                    }
                }
                case "--password" -> {
                    if (i + 1 < args.length) {
                        dbPassword = args[++i];
                    }
                }
                default -> {
                    // Ignore unknown flags gracefully
                }
            }
        }

        EmployeeRepository repository;
        if (jdbcUrl != null) {
            System.out.println("Storage Mode: JDBC (" + jdbcUrl + ")");
            repository = new JdbcEmployeeRepository(jdbcUrl, dbUser, dbPassword);
        } else {
            System.out.println("Storage Mode: CSV (" + DEFAULT_CSV_PATH + ")");
            repository = new CsvEmployeeRepository(DEFAULT_CSV_PATH);
        }

        PayrollService service = new PayrollService(repository);
        if (service.seedSampleDataIfEmpty()) {
            System.out.println("Seeded initial sample employees.");
        }

        if (demoMode) {
            runDemo(service);
        } else {
            new ConsoleMenu(service, DEFAULT_REPORT_PATH).run();
        }
    }

    private static void runDemo(PayrollService service) {
        System.out.println();
        System.out.println("=== Employee Directory (Sorted by Net Pay Desc) ===");
        for (Employee employee : service.listSortedByNetPayDesc()) {
            System.out.println(employee);
            System.out.println("   " + employee.getPayBreakdown());
        }

        System.out.println();
        System.out.println("=== Department Payroll Analytics ===");
        for (DepartmentStats ds : service.getDepartmentBreakdown()) {
            System.out.printf("  %-14s | Headcount: %2d | Total Net: $%9.2f | Avg Net: $%8.2f | Max: $%8.2f%n",
                    ds.department(), ds.headcount(), ds.totalNetPayroll(),
                    ds.averageNetPay(), ds.highestNetPay());
        }

        Path exported = service.exportPayrollReport(DEFAULT_REPORT_PATH);
        System.out.println();
        System.out.printf("Total Monthly Net Payroll: $%.2f%n", service.calculateTotalMonthlyNetPayroll());
        System.out.println("Exported Payroll Report  : " + exported);
    }
}
