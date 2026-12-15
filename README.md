# Employee & Payroll Management System (Core Java + JDBC + SQL)

A clean, layered **Core Java (JDK 17+ / JDK 21)** application built with zero external build dependencies. It demonstrates core OOP design, Collections, Java 8+ Streams & `Optional`, custom exception handling, file I/O persistence, automated unit tests, and relational SQL/JDBC integration.

---

## Project Structure

```text
employee-payroll-system/
├── src/com/cognizant/payroll/
│   ├── Main.java                             # Entry point (CSV default, --demo, --jdbc modes)
│   ├── exception/
│   │   ├── DuplicateEmployeeException.java   # Unchecked domain exception for duplicate IDs
│   │   ├── EmployeeNotFoundException.java    # Unchecked domain exception for missing IDs
│   │   └── InvalidInputException.java        # Validation exception for bad user/domain input
│   ├── model/
│   │   ├── Payable.java                      # Interface defining payroll contract
│   │   ├── Employee.java                     # Abstract base class (encapsulation, equals/hashCode)
│   │   ├── FullTimeEmployee.java             # Subclass: base + bonus - 17% (tax + PF)
│   │   ├── ContractEmployee.java             # Subclass: hourlyRate * hours - 10% TDS
│   │   └── DepartmentStats.java              # Java record for department-level analytics
│   ├── repository/
│   │   ├── EmployeeRepository.java           # Repository interface (DIP / Strategy)
│   │   ├── CsvEmployeeRepository.java        # NIO CSV persistence with try-with-resources
│   │   └── JdbcEmployeeRepository.java       # JDBC implementation (PreparedStatement + transactions)
│   ├── service/
│   │   └── PayrollService.java               # Business logic, Streams, Optional, report export
│   └── ui/
│       └── ConsoleMenu.java                  # Interactive CLI menu with input validation
├── test/com/cognizant/payroll/
│   └── PayrollServiceTest.java               # Pure Java unit & persistence test suite
├── sql/
│   └── schema_and_queries.sql                # Normalized DDL, seed data & interview SQL queries
└── scripts/
    ├── build.ps1                             # Compiles src + test into out/
    ├── test.ps1                              # Compiles & runs PayrollServiceTest
    └── run.ps1                               # Compiles & runs Main (supports --demo, --jdbc)
```

---

## Quick Start (PowerShell)

Run from `employee-payroll-system`:

### 1. Run Automated Unit Tests
```powershell
.\scripts\test.ps1
```

### 2. Run Quick Non-Interactive Demo
Seeds sample employees (if `data/employees.csv` does not exist yet), prints sorted payroll details, department analytics, and exports `data/payroll_report.txt`:
```powershell
.\scripts\run.ps1 --demo
```

### 3. Run Interactive Console Application
```powershell
.\scripts\run.ps1
```

### 4. Run with a Real SQL Database via JDBC (Optional)
Drop a JDBC driver JAR (such as `sqlite-jdbc-*.jar` or `mysql-connector-j-*.jar`) into a `lib/` folder, then launch with `--jdbc`:
```powershell
.\scripts\run.ps1 --jdbc jdbc:sqlite:data/payroll.db
```
Or for MySQL:
```powershell
.\scripts\run.ps1 --jdbc jdbc:mysql://localhost:3306/payroll_db --user root --password your_password
```

---

## Core Java & SQL Fundamentals Demonstrated

| Concept | Where It Is Implemented |
|---|---|
| **Abstraction & Interfaces** | `Payable` interface + `abstract class Employee` |
| **Inheritance & Polymorphism** | `FullTimeEmployee` & `ContractEmployee` override `calculateGrossPay()`, `calculateNetPay()`, and `getPayBreakdown()` |
| **Encapsulation & Validation** | Private fields with constructor/setter validation in `Employee`, `FullTimeEmployee`, and `ContractEmployee` |
| **`equals` & `hashCode` Contract** | Implemented by `id` in `Employee` |
| **Custom Exceptions** | `DuplicateEmployeeException`, `EmployeeNotFoundException`, `InvalidInputException` |
| **Collections & Generics** | `LinkedHashMap<String, Employee>`, `List<Employee>`, `TreeSet<String>`, `Comparator` |
| **Java 8+ Streams, Lambdas & `Optional`** | `PayrollService` (`filter`, `sorted`, `mapToDouble`, `Collectors.groupingBy`, `DoubleSummaryStatistics`, `Optional<Employee>`) |
| **Java Time API (`java.time`)** | `LocalDate`, `Period` for tenure calculation, `LocalDateTime` for report timestamps |
| **File I/O & `try-with-resources`** | `CsvEmployeeRepository` and `PayrollService.exportPayrollReport` using `java.nio.file.Files` |
| **Design Patterns** | Repository Pattern (`EmployeeRepository` swapped between CSV and JDBC), Service Layer separation |
| **JDBC & SQL** | `JdbcEmployeeRepository` (`Connection`, `PreparedStatement`, batching, `commit`/`rollback`, `ResultSet` mapping) + `sql/schema_and_queries.sql` (`PRIMARY KEY`, `FOREIGN KEY`, `INNER JOIN`, `LEFT JOIN`, `GROUP BY`, `HAVING`, `DENSE_RANK()`, subqueries) |
