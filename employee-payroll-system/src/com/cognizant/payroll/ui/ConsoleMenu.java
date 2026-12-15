package com.cognizant.payroll.ui;

import com.cognizant.payroll.exception.DuplicateEmployeeException;
import com.cognizant.payroll.exception.EmployeeNotFoundException;
import com.cognizant.payroll.exception.InvalidInputException;
import com.cognizant.payroll.model.ContractEmployee;
import com.cognizant.payroll.model.DepartmentStats;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.model.FullTimeEmployee;
import com.cognizant.payroll.service.PayrollService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive command-line interface for the Employee & Payroll Management System.
 */
public class ConsoleMenu {

    private final PayrollService service;
    private final Path reportPath;
    private final Scanner scanner;

    public ConsoleMenu(PayrollService service, Path reportPath) {
        this.service = service;
        this.reportPath = reportPath;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Select an option");
            System.out.println();

            try {
                switch (choice) {
                    case "1" -> listEmployees(service.listAll(), "All Employees");
                    case "2" -> addFullTimeEmployee();
                    case "3" -> addContractEmployee();
                    case "4" -> searchEmployees();
                    case "5" -> updateEmployee();
                    case "6" -> removeEmployee();
                    case "7" -> showPayrollAnalytics();
                    case "8" -> exportReport();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting Employee & Payroll Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose 0-8.");
                }
            } catch (InvalidInputException | DuplicateEmployeeException | EmployeeNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("====================================================");
        System.out.println("      EMPLOYEE & PAYROLL MANAGEMENT SYSTEM");
        System.out.println("====================================================");
        System.out.println("1. View All Employees & Pay Breakdown");
        System.out.println("2. Add Full-Time Employee");
        System.out.println("3. Add Contract Employee");
        System.out.println("4. Search / Filter Employees");
        System.out.println("5. Update Employee Department or Compensation");
        System.out.println("6. Remove Employee");
        System.out.println("7. Payroll Summary & Department Analytics");
        System.out.println("8. Export Monthly Payroll Report");
        System.out.println("0. Exit");
        System.out.println("----------------------------------------------------");
    }

    private void listEmployees(List<Employee> employees, String heading) {
        System.out.println("--- " + heading + " (" + employees.size() + ") ---");
        if (employees.isEmpty()) {
            System.out.println("No matching employee records found.");
            return;
        }
        for (Employee employee : employees) {
            System.out.println(employee);
            System.out.println("   " + employee.getPayBreakdown()
                    + " | Joined: " + employee.getJoinDate()
                    + " (" + employee.getTenureYears() + " yrs)");
        }
    }

    private void addFullTimeEmployee() {
        System.out.println("--- Add Full-Time Employee ---");
        String id = prompt("Employee ID (e.g., EMP106)");
        String name = prompt("Full Name");
        String email = prompt("Email");
        String department = prompt("Department");
        LocalDate joinDate = promptDate("Join Date (YYYY-MM-DD, blank for today)");
        double baseSalary = promptDouble("Monthly Base Salary ($)");
        double bonus = promptDouble("Monthly Bonus ($)");

        Employee employee = new FullTimeEmployee(id, name, email, department, joinDate, baseSalary, bonus);
        service.addEmployee(employee);
        System.out.println("Added full-time employee: " + employee.getId() + " (" + employee.getName() + ")");
    }

    private void addContractEmployee() {
        System.out.println("--- Add Contract Employee ---");
        String id = prompt("Employee ID (e.g., EMP107)");
        String name = prompt("Full Name");
        String email = prompt("Email");
        String department = prompt("Department");
        LocalDate joinDate = promptDate("Join Date (YYYY-MM-DD, blank for today)");
        double hourlyRate = promptDouble("Hourly Rate ($)");
        int hoursWorked = promptInt("Monthly Hours Worked (0-300)");

        Employee employee = new ContractEmployee(id, name, email, department, joinDate, hourlyRate, hoursWorked);
        service.addEmployee(employee);
        System.out.println("Added contract employee: " + employee.getId() + " (" + employee.getName() + ")");
    }

    private void searchEmployees() {
        System.out.println("Search by: [1] ID  [2] Name  [3] Department  [4] Highest Paid First");
        String subChoice = prompt("Select search mode");
        switch (subChoice) {
            case "1" -> {
                String id = prompt("Enter Employee ID");
                Employee found = service.getByIdOrThrow(id);
                listEmployees(List.of(found), "Lookup Result");
            }
            case "2" -> {
                String query = prompt("Enter name substring");
                listEmployees(service.searchByName(query), "Name Search: " + query);
            }
            case "3" -> {
                System.out.println("Available departments: " + service.getUniqueDepartments());
                String dept = prompt("Enter Department");
                listEmployees(service.findByDepartment(dept), "Department: " + dept);
            }
            case "4" -> listEmployees(service.listSortedByNetPayDesc(), "Employees Sorted by Net Pay (Desc)");
            default -> System.out.println("Invalid search option.");
        }
    }

    private void updateEmployee() {
        String id = prompt("Enter Employee ID to update");
        Employee employee = service.getByIdOrThrow(id);
        System.out.println("Selected: " + employee);
        System.out.println("Update: [1] Department  [2] Compensation");
        String subChoice = prompt("Select update action");

        switch (subChoice) {
            case "1" -> {
                String newDept = prompt("Enter new department");
                service.updateDepartment(employee.getId(), newDept);
                System.out.println("Updated department for " + employee.getId() + " to " + newDept + ".");
            }
            case "2" -> {
                if (employee instanceof FullTimeEmployee) {
                    double base = promptDouble("New Monthly Base Salary ($)");
                    double bonus = promptDouble("New Monthly Bonus ($)");
                    service.updateFullTimeCompensation(employee.getId(), base, bonus);
                } else if (employee instanceof ContractEmployee) {
                    double rate = promptDouble("New Hourly Rate ($)");
                    int hours = promptInt("New Monthly Hours Worked (0-300)");
                    service.updateContractCompensation(employee.getId(), rate, hours);
                }
                System.out.println("Updated compensation for " + employee.getId() + ".");
            }
            default -> System.out.println("Invalid update option.");
        }
    }

    private void removeEmployee() {
        String id = prompt("Enter Employee ID to remove");
        Employee removed = service.removeEmployee(id);
        System.out.println("Removed employee: " + removed.getId() + " (" + removed.getName() + ")");
    }

    private void showPayrollAnalytics() {
        System.out.println("--- Payroll Summary & Department Analytics ---");
        System.out.printf("Total Headcount     : %d%n", service.getEmployeeCount());
        System.out.printf("Total Gross Payroll : $%.2f%n", service.calculateTotalMonthlyGrossPayroll());
        System.out.printf("Total Net Payroll   : $%.2f%n", service.calculateTotalMonthlyNetPayroll());
        service.findHighestPaidEmployee().ifPresent(top ->
                System.out.printf("Highest Paid        : %s (%s) - $%.2f%n",
                        top.getName(), top.getId(), top.calculateNetPay()));

        System.out.println();
        System.out.println("Department Breakdown:");
        for (DepartmentStats ds : service.getDepartmentBreakdown()) {
            System.out.printf("  %-14s | Headcount: %2d | Total Net: $%9.2f | Avg Net: $%8.2f | Max: $%8.2f%n",
                    ds.department(), ds.headcount(), ds.totalNetPayroll(),
                    ds.averageNetPay(), ds.highestNetPay());
        }
    }

    private void exportReport() {
        Path written = service.exportPayrollReport(reportPath);
        System.out.println("Payroll report exported to: " + written.toAbsolutePath());
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private LocalDate promptDate(String label) {
        String raw = prompt(label);
        if (raw.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Invalid date '" + raw + "'. Expected format YYYY-MM-DD.");
        }
    }

    private double promptDouble(String label) {
        String raw = prompt(label);
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid decimal number: " + raw);
        }
    }

    private int promptInt(String label) {
        String raw = prompt(label);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid integer: " + raw);
        }
    }
}
