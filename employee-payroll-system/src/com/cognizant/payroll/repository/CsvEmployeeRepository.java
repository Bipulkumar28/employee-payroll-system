package com.cognizant.payroll.repository;

import com.cognizant.payroll.exception.InvalidInputException;
import com.cognizant.payroll.model.ContractEmployee;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.model.FullTimeEmployee;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * CSV-backed implementation of {@link EmployeeRepository} using Java NIO and try-with-resources.
 */
public class CsvEmployeeRepository implements EmployeeRepository {

    private static final String HEADER =
            "id,type,name,email,department,joinDate,primaryAmount,secondaryAmount";

    private final Path csvPath;

    public CsvEmployeeRepository(Path csvPath) {
        if (csvPath == null) {
            throw new IllegalArgumentException("CSV path cannot be null.");
        }
        this.csvPath = csvPath;
    }

    public Path getCsvPath() {
        return csvPath;
    }

    @Override
    public List<Employee> loadAll() {
        List<Employee> employees = new ArrayList<>();
        if (!Files.exists(csvPath)) {
            return employees;
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || (lineNumber == 1 && trimmed.startsWith("id,"))) {
                    continue;
                }
                employees.add(parseLine(trimmed, lineNumber));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read employees from " + csvPath, e);
        }

        return employees;
    }

    @Override
    public void saveAll(Collection<Employee> employees) {
        try {
            Path parent = csvPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Employee employee : employees) {
                    writer.write(serialize(employee));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save employees to " + csvPath, e);
        }
    }

    private Employee parseLine(String line, int lineNumber) {
        List<String> cols = parseCsvRow(line);
        if (cols.size() != 8) {
            throw new InvalidInputException(
                    "Malformed CSV row at line " + lineNumber + ": expected 8 columns, found " + cols.size());
        }

        String id = cols.get(0);
        String type = cols.get(1);
        String name = cols.get(2);
        String email = cols.get(3);
        String department = cols.get(4);
        LocalDate joinDate = LocalDate.parse(cols.get(5));
        double primaryAmount = Double.parseDouble(cols.get(6));

        return switch (type) {
            case "FULL_TIME" -> new FullTimeEmployee(
                    id, name, email, department, joinDate,
                    primaryAmount, Double.parseDouble(cols.get(7)));
            case "CONTRACT" -> new ContractEmployee(
                    id, name, email, department, joinDate,
                    primaryAmount, Integer.parseInt(cols.get(7)));
            default -> throw new InvalidInputException(
                    "Unknown employee type '" + type + "' at line " + lineNumber);
        };
    }

    private String serialize(Employee employee) {
        String primary;
        String secondary;
        if (employee instanceof FullTimeEmployee ft) {
            primary = String.format(java.util.Locale.ROOT, "%.2f", ft.getMonthlyBaseSalary());
            secondary = String.format(java.util.Locale.ROOT, "%.2f", ft.getMonthlyBonus());
        } else if (employee instanceof ContractEmployee ct) {
            primary = String.format(java.util.Locale.ROOT, "%.2f", ct.getHourlyRate());
            secondary = Integer.toString(ct.getHoursWorked());
        } else {
            throw new IllegalStateException("Unsupported employee subtype: " + employee.getClass().getName());
        }

        return String.join(",",
                escapeCsv(employee.getId()),
                escapeCsv(employee.getEmployeeType()),
                escapeCsv(employee.getName()),
                escapeCsv(employee.getEmail()),
                escapeCsv(employee.getDepartment()),
                escapeCsv(employee.getJoinDate().toString()),
                primary,
                secondary);
    }

    private static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvRow(String row) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < row.length(); i++) {
            char ch = row.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < row.length() && row.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
