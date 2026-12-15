package com.cognizant.payroll;

import com.cognizant.payroll.exception.DuplicateEmployeeException;
import com.cognizant.payroll.exception.EmployeeNotFoundException;
import com.cognizant.payroll.exception.InvalidInputException;
import com.cognizant.payroll.model.ContractEmployee;
import com.cognizant.payroll.model.DepartmentStats;
import com.cognizant.payroll.model.Employee;
import com.cognizant.payroll.model.FullTimeEmployee;
import com.cognizant.payroll.repository.CsvEmployeeRepository;
import com.cognizant.payroll.service.PayrollService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Self-contained unit & integration test suite for the Employee & Payroll System.
 * Uses pure Core Java with no external JUnit dependency.
 */
public class PayrollServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        runTest("Polymorphic Pay Calculation", PayrollServiceTest::testPolymorphicPayCalculation);
        runTest("Validation Rules", PayrollServiceTest::testValidationRules);
        runTest("Duplicate & Missing Employee Exceptions", PayrollServiceTest::testDuplicateAndNotFound);
        runTest("Search, Filter & Department Analytics", PayrollServiceTest::testSearchFilterAndAnalytics);
        runTest("CSV Persistence Round-Trip & Report Export", PayrollServiceTest::testCsvPersistenceAndReportExport);

        System.out.println();
        System.out.printf("Test Summary: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testPolymorphicPayCalculation() throws Exception {
        Employee ft = new FullTimeEmployee(
                "EMP001", "Aarav", "aarav@cognizant.com", "Engineering",
                LocalDate.of(2023, 1, 10), 5000.0, 1000.0);
        Employee ct = new ContractEmployee(
                "EMP002", "Rohan", "rohan@cognizant.com", "QA",
                LocalDate.of(2024, 2, 1), 50.0, 100);

        assertClose(6000.0, ft.calculateGrossPay(), 0.001, "Full-time gross pay");
        assertClose(4980.0, ft.calculateNetPay(), 0.001, "Full-time net pay after 17% deductions");

        assertClose(5000.0, ct.calculateGrossPay(), 0.001, "Contract gross pay");
        assertClose(4500.0, ct.calculateNetPay(), 0.001, "Contract net pay after 10% TDS");
    }

    private static void testValidationRules() {
        assertThrows(InvalidInputException.class, () ->
                new FullTimeEmployee("", "Name", "a@b.com", "Eng", LocalDate.now(), 1000, 0),
                "Blank ID should fail");

        assertThrows(InvalidInputException.class, () ->
                new FullTimeEmployee("E1", "Name", "invalid-email", "Eng", LocalDate.now(), 1000, 0),
                "Invalid email should fail");

        assertThrows(InvalidInputException.class, () ->
                new FullTimeEmployee("E1", "Name", "a@b.com", "Eng", LocalDate.now().plusDays(1), 1000, 0),
                "Future join date should fail");

        assertThrows(InvalidInputException.class, () ->
                new ContractEmployee("E2", "Name", "a@b.com", "QA", LocalDate.now(), 40, 350),
                "Contract hours > 300 should fail");
    }

    private static void testDuplicateAndNotFound() throws Exception {
        Path tempDir = Files.createTempDirectory("payroll-test-dup-");
        try {
            PayrollService service = new PayrollService(new CsvEmployeeRepository(tempDir.resolve("employees.csv")));
            Employee e1 = new FullTimeEmployee(
                    "EMP101", "Priya", "priya@cognizant.com", "Engineering",
                    LocalDate.of(2022, 5, 1), 7000, 500);
            service.addEmployee(e1);

            assertThrows(DuplicateEmployeeException.class, () ->
                    service.addEmployee(new FullTimeEmployee(
                            "emp101", "Duplicate", "dup@cognizant.com", "Engineering",
                            LocalDate.of(2022, 5, 1), 6000, 0)),
                    "Case-insensitive duplicate ID should fail");

            assertTrue(service.findById("EMP999").isEmpty(), "Missing Optional should be empty");
            assertThrows(EmployeeNotFoundException.class, () ->
                    service.getByIdOrThrow("EMP999"),
                    "getByIdOrThrow should throw EmployeeNotFoundException");
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    private static void testSearchFilterAndAnalytics() throws Exception {
        Path tempDir = Files.createTempDirectory("payroll-test-analytics-");
        try {
            PayrollService service = new PayrollService(new CsvEmployeeRepository(tempDir.resolve("employees.csv")));
            service.seedSampleDataIfEmpty();

            assertEquals(5, service.getEmployeeCount(), "Seeded employee count");
            assertEquals(2, service.findByDepartment("qa").size(), "Case-insensitive QA filter");
            assertEquals(1, service.searchByName("priya").size(), "Case-insensitive name search");

            List<Employee> sorted = service.listSortedByNetPayDesc();
            assertEquals("EMP102", sorted.get(0).getId(), "Highest paid employee should be EMP102");

            List<DepartmentStats> stats = service.getDepartmentBreakdown();
            assertEquals("Engineering", stats.get(0).department(), "Top payroll department should be Engineering");
            assertEquals(2L, stats.get(0).headcount(), "Engineering headcount");
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    private static void testCsvPersistenceAndReportExport() throws Exception {
        Path tempDir = Files.createTempDirectory("payroll-test-io-");
        try {
            Path csvPath = tempDir.resolve("employees.csv");
            PayrollService writerService = new PayrollService(new CsvEmployeeRepository(csvPath));
            writerService.addEmployee(new FullTimeEmployee(
                    "EMP201", "Neha, K.", "neha@cognizant.com", "CloudOps",
                    LocalDate.of(2023, 4, 15), 6200.0, 300.0));
            writerService.addEmployee(new ContractEmployee(
                    "EMP202", "Karan Gill", "karan@cognizant.com", "CloudOps",
                    LocalDate.of(2024, 3, 1), 45.0, 120));

            // Reload from disk into a fresh service instance
            PayrollService readerService = new PayrollService(new CsvEmployeeRepository(csvPath));
            assertEquals(2, readerService.getEmployeeCount(), "Reloaded employee count");
            assertEquals("Neha, K.", readerService.getByIdOrThrow("EMP201").getName(),
                    "CSV escaping should preserve commas in names");

            readerService.updateDepartment("EMP202", "Platform");
            assertEquals("Platform", readerService.getByIdOrThrow("EMP202").getDepartment(),
                    "Updated department should persist");

            Path reportPath = tempDir.resolve("payroll_report.txt");
            readerService.exportPayrollReport(reportPath);
            String reportContent = Files.readString(reportPath);
            assertTrue(reportContent.contains("MONTHLY PAYROLL SUMMARY REPORT"), "Report header present");
            assertTrue(reportContent.contains("EMP201"), "Report includes EMP201");

            readerService.removeEmployee("EMP201");
            assertEquals(1, readerService.getEmployeeCount(), "Count after removal");
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void execute() throws Exception;
    }

    private static void runTest(String name, TestCase testCase) {
        try {
            testCase.execute();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertClose(double expected, double actual, double delta, String message) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return;
            }
            throw new AssertionError(message + " (expected " + expectedType.getSimpleName()
                    + " but got " + thrown.getClass().getSimpleName() + ")", thrown);
        }
        throw new AssertionError(message + " (expected " + expectedType.getSimpleName() + " to be thrown)");
    }

    private static void deleteDirQuietly(Path dir) {
        try (var stream = Files.walk(dir)) {
            stream.sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (Exception ignored) {
                        }
                    });
        } catch (Exception ignored) {
        }
    }
}
