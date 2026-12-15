package com.cognizant.payroll.repository;

import com.cognizant.payroll.exception.InvalidInputException;
import com.cognizant.payroll.model.ContractEmployee;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.model.FullTimeEmployee;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * JDBC-backed implementation of {@link EmployeeRepository}.
 * Demonstrates standard {@code java.sql} usage: {@link Connection},
 * {@link PreparedStatement} (preventing SQL injection), transactions,
 * {@link ResultSet} mapping, and {@code try-with-resources}.
 *
 * <p>Works with any standard JDBC driver (e.g., SQLite, MySQL, PostgreSQL)
 * placed on the runtime classpath.</p>
 */
public class JdbcEmployeeRepository implements EmployeeRepository {

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS employees (
                id               VARCHAR(20) PRIMARY KEY,
                employee_type    VARCHAR(20) NOT NULL,
                name             VARCHAR(120) NOT NULL,
                email            VARCHAR(150) NOT NULL,
                department       VARCHAR(100) NOT NULL,
                join_date        DATE NOT NULL,
                primary_amount   DOUBLE PRECISION NOT NULL,
                secondary_amount DOUBLE PRECISION NOT NULL
            )
            """;

    private static final String SELECT_ALL_SQL = """
            SELECT id, employee_type, name, email, department, join_date, primary_amount, secondary_amount
            FROM employees
            ORDER BY id
            """;

    private static final String DELETE_ALL_SQL = "DELETE FROM employees";

    private static final String INSERT_EMPLOYEE_SQL = """
            INSERT INTO employees
                (id, employee_type, name, email, department, join_date, primary_amount, secondary_amount)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public JdbcEmployeeRepository(String jdbcUrl) {
        this(jdbcUrl, null, null);
    }

    public JdbcEmployeeRepository(String jdbcUrl, String username, String password) {
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("JDBC URL cannot be empty.");
        }
        this.jdbcUrl = jdbcUrl.trim();
        this.username = username;
        this.password = password;
        initializeSchema();
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    private Connection openConnection() throws SQLException {
        if (username != null && !username.isEmpty()) {
            return DriverManager.getConnection(jdbcUrl, username, password);
        }
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initializeSchema() {
        try (Connection conn = openConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to initialize SQL schema for URL '" + jdbcUrl
                            + "'. Ensure the matching JDBC driver JAR is on the classpath.", e);
        }
    }

    @Override
    public List<Employee> loadAll() {
        List<Employee> employees = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load employees from database.", e);
        }
        return employees;
    }

    @Override
    public void saveAll(Collection<Employee> employees) {
        try (Connection conn = openConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement deletePs = conn.prepareStatement(DELETE_ALL_SQL);
                 PreparedStatement insertPs = conn.prepareStatement(INSERT_EMPLOYEE_SQL)) {

                deletePs.executeUpdate();
                for (Employee employee : employees) {
                    bindEmployee(insertPs, employee);
                    insertPs.addBatch();
                }
                insertPs.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save employees to database.", e);
        }
    }

    private static Employee mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String type = rs.getString("employee_type");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String department = rs.getString("department");
        LocalDate joinDate = parseJoinDate(rs);
        double primaryAmount = rs.getDouble("primary_amount");
        double secondaryAmount = rs.getDouble("secondary_amount");

        return switch (type) {
            case "FULL_TIME" -> new FullTimeEmployee(
                    id, name, email, department, joinDate, primaryAmount, secondaryAmount);
            case "CONTRACT" -> new ContractEmployee(
                    id, name, email, department, joinDate, primaryAmount, (int) Math.round(secondaryAmount));
            default -> throw new InvalidInputException("Unknown employee_type in DB: " + type);
        };
    }

    private static LocalDate parseJoinDate(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("join_date");
        if (sqlDate != null) {
            return sqlDate.toLocalDate();
        }
        String raw = rs.getString("join_date");
        return LocalDate.parse(raw);
    }

    private static void bindEmployee(PreparedStatement ps, Employee employee) throws SQLException {
        ps.setString(1, employee.getId());
        ps.setString(2, employee.getEmployeeType());
        ps.setString(3, employee.getName());
        ps.setString(4, employee.getEmail());
        ps.setString(5, employee.getDepartment());
        ps.setDate(6, Date.valueOf(employee.getJoinDate()));

        if (employee instanceof FullTimeEmployee ft) {
            ps.setDouble(7, ft.getMonthlyBaseSalary());
            ps.setDouble(8, ft.getMonthlyBonus());
        } else if (employee instanceof ContractEmployee ct) {
            ps.setDouble(7, ct.getHourlyRate());
            ps.setDouble(8, ct.getHoursWorked());
        } else {
            throw new IllegalStateException("Unsupported employee subtype: " + employee.getClass().getName());
        }
    }
}
