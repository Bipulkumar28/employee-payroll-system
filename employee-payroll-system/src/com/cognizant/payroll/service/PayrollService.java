package com.cognizant.payroll.service;

import com.cognizant.payroll.exception.DuplicateEmployeeException;
import com.cognizant.payroll.exception.EmployeeNotFoundException;
import com.cognizant.payroll.exception.InvalidInputException;
import com.cognizant.payroll.model.ContractEmployee;
import com.cognizant.payroll.model.DepartmentStats;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.model.FullTimeEmployee;
import com.cognizant.payroll.repository.EmployeeRepository;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Core business service handling employee CRUD, search/filtering,
 * payroll calculations, department analytics, and report generation.
 */
public class PayrollService {

    private final EmployeeRepository repository;
    private final Map<String, Employee> employeesById = new LinkedHashMap<>();

    public PayrollService(EmployeeRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }
        this.repository = repository;
        reload();
    }

    public final void reload() {
        employeesById.clear();
        for (Employee employee : repository.loadAll()) {
            employeesById.put(employee.getId(), employee);
        }
    }

    public boolean seedSampleDataIfEmpty() {
        if (!employeesById.isEmpty()) {
            return false;
        }
        List<Employee> samples = List.of(
                new FullTimeEmployee("EMP101", "Aarav Sharma", "aarav.sharma@cognizant.com",
                        "Engineering", LocalDate.of(2022, 6, 15), 6500.00, 750.00),
                new FullTimeEmployee("EMP102", "Priya Nair", "priya.nair@cognizant.com",
                        "Engineering", LocalDate.of(2021, 3, 10), 7800.00, 1100.00),
                new ContractEmployee("EMP103", "Rohan Verma", "rohan.verma@cognizant.com",
                        "QA", LocalDate.of(2024, 1, 8), 42.00, 160),
                new FullTimeEmployee("EMP104", "Sneha Iyer", "sneha.iyer@cognizant.com",
                        "CloudOps", LocalDate.of(2023, 9, 1), 6000.00, 500.00),
                new ContractEmployee("EMP105", "Vikram Patel", "vikram.patel@cognizant.com",
                        "QA", LocalDate.of(2024, 5, 20), 38.50, 145)
        );
        for (Employee sample : samples) {
            employeesById.put(sample.getId(), sample);
        }
        repository.saveAll(employeesById.values());
        return true;
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidInputException("Employee cannot be null.");
        }
        if (employeesById.containsKey(employee.getId())) {
            throw new DuplicateEmployeeException(employee.getId());
        }
        employeesById.put(employee.getId(), employee);
        repository.saveAll(employeesById.values());
    }

    public Optional<Employee> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(employeesById.get(id.trim().toUpperCase()));
    }

    public Employee getByIdOrThrow(String id) {
        return findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id == null ? "" : id.trim()));
    }

    public List<Employee> listAll() {
        return List.copyOf(employeesById.values());
    }

    public List<Employee> listSortedByNetPayDesc() {
        return employeesById.values().stream()
                .sorted(Comparator.comparingDouble(Employee::calculateNetPay).reversed()
                        .thenComparing(Employee::getName))
                .toList();
    }

    public List<Employee> listSortedByName() {
        return employeesById.values().stream()
                .sorted(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Employee> findByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            return List.of();
        }
        String target = department.trim();
        return employeesById.values().stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(target))
                .sorted(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Employee> searchByName(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        String lower = query.trim().toLowerCase();
        return employeesById.values().stream()
                .filter(e -> e.getName().toLowerCase().contains(lower))
                .sorted(Comparator.comparing(Employee::getId))
                .toList();
    }

    public void updateDepartment(String id, String newDepartment) {
        Employee employee = getByIdOrThrow(id);
        employee.setDepartment(newDepartment);
        repository.saveAll(employeesById.values());
    }

    public void updateFullTimeCompensation(String id, double baseSalary, double bonus) {
        Employee employee = getByIdOrThrow(id);
        if (!(employee instanceof FullTimeEmployee ft)) {
            throw new InvalidInputException("Employee '" + employee.getId() + "' is not a full-time employee.");
        }
        ft.setMonthlyBaseSalary(baseSalary);
        ft.setMonthlyBonus(bonus);
        repository.saveAll(employeesById.values());
    }

    public void updateContractCompensation(String id, double hourlyRate, int hoursWorked) {
        Employee employee = getByIdOrThrow(id);
        if (!(employee instanceof ContractEmployee ct)) {
            throw new InvalidInputException("Employee '" + employee.getId() + "' is not a contract employee.");
        }
        ct.setHourlyRate(hourlyRate);
        ct.setHoursWorked(hoursWorked);
        repository.saveAll(employeesById.values());
    }

    public Employee removeEmployee(String id) {
        Employee existing = getByIdOrThrow(id);
        employeesById.remove(existing.getId());
        repository.saveAll(employeesById.values());
        return existing;
    }

    public int getEmployeeCount() {
        return employeesById.size();
    }

    public Set<String> getUniqueDepartments() {
        return employeesById.values().stream()
                .map(Employee::getDepartment)
                .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));
    }

    public double calculateTotalMonthlyGrossPayroll() {
        return employeesById.values().stream()
                .mapToDouble(Employee::calculateGrossPay)
                .sum();
    }

    public double calculateTotalMonthlyNetPayroll() {
        return employeesById.values().stream()
                .mapToDouble(Employee::calculateNetPay)
                .sum();
    }

    public Optional<Employee> findHighestPaidEmployee() {
        return employeesById.values().stream()
                .max(Comparator.comparingDouble(Employee::calculateNetPay));
    }

    public List<DepartmentStats> getDepartmentBreakdown() {
        Map<String, DoubleSummaryStatistics> grouped = employeesById.values().stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.summarizingDouble(Employee::calculateNetPay)));

        return grouped.entrySet().stream()
                .map(entry -> {
                    DoubleSummaryStatistics stats = entry.getValue();
                    return new DepartmentStats(
                            entry.getKey(),
                            stats.getCount(),
                            stats.getSum(),
                            stats.getAverage(),
                            stats.getMax());
                })
                .sorted(Comparator.comparingDouble(DepartmentStats::totalNetPayroll).reversed())
                .toList();
    }

    public Path exportPayrollReport(Path reportPath) {
        try {
            Path parent = reportPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(reportPath, StandardCharsets.UTF_8)) {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                writer.write("=========================================================================");
                writer.newLine();
                writer.write("                    MONTHLY PAYROLL SUMMARY REPORT");
                writer.newLine();
                writer.write("Generated: " + timestamp);
                writer.newLine();
                writer.write("=========================================================================");
                writer.newLine();
                writer.newLine();

                writer.write(String.format("Total Employees : %d%n", getEmployeeCount()));
                writer.write(String.format("Total Gross Pay : $%.2f%n", calculateTotalMonthlyGrossPayroll()));
                writer.write(String.format("Total Net Pay   : $%.2f%n", calculateTotalMonthlyNetPayroll()));
                writer.newLine();

                writer.write("--- Department Breakdown ---");
                writer.newLine();
                for (DepartmentStats ds : getDepartmentBreakdown()) {
                    writer.write(String.format(
                            "%-14s | Headcount: %2d | Total Net: $%9.2f | Avg Net: $%8.2f | Max: $%8.2f%n",
                            ds.department(), ds.headcount(), ds.totalNetPayroll(),
                            ds.averageNetPay(), ds.highestNetPay()));
                }
                writer.newLine();

                writer.write("--- Employee Payout Details (Sorted by Net Pay Desc) ---");
                writer.newLine();
                for (Employee employee : listSortedByNetPayDesc()) {
                    writer.write(employee.toString());
                    writer.newLine();
                    writer.write("   " + employee.getPayBreakdown());
                    writer.newLine();
                }
            }
            return reportPath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to export payroll report to " + reportPath, e);
        }
    }
}
