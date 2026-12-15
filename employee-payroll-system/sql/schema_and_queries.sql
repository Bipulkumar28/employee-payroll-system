-- ============================================================================
-- Employee & Payroll Management System - Relational Schema & Interview Queries
-- Compatible with SQLite 3 and easily adaptable to MySQL / PostgreSQL.
-- ============================================================================

PRAGMA foreign_keys = ON;

-- 1. Normalized Departments Table
CREATE TABLE IF NOT EXISTS departments (
    dept_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    dept_name VARCHAR(100) NOT NULL UNIQUE,
    location  VARCHAR(100) NOT NULL DEFAULT 'Bengaluru'
);

-- 2. Employees Table (matches Employee / FullTimeEmployee / ContractEmployee)
CREATE TABLE IF NOT EXISTS employees (
    id               VARCHAR(20) PRIMARY KEY,
    employee_type    VARCHAR(20) NOT NULL CHECK (employee_type IN ('FULL_TIME', 'CONTRACT')),
    name             VARCHAR(120) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    department       VARCHAR(100) NOT NULL,
    dept_id          INTEGER,
    join_date        DATE NOT NULL,
    primary_amount   DECIMAL(12, 2) NOT NULL CHECK (primary_amount >= 0),
    secondary_amount DECIMAL(12, 2) NOT NULL CHECK (secondary_amount >= 0),
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

-- 3. Monthly Payroll Audit History Table
CREATE TABLE IF NOT EXISTS payroll_runs (
    run_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id  VARCHAR(20) NOT NULL,
    pay_month    CHAR(7) NOT NULL, -- Format: YYYY-MM
    gross_pay    DECIMAL(12, 2) NOT NULL,
    net_pay      DECIMAL(12, 2) NOT NULL,
    processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

-- ============================================================================
-- Sample Seed Data
-- ============================================================================
INSERT OR IGNORE INTO departments (dept_name, location) VALUES
    ('Engineering', 'Bengaluru'),
    ('QA',          'Chennai'),
    ('CloudOps',    'Hyderabad'),
    ('HR',          'Pune');

INSERT OR IGNORE INTO employees
    (id, employee_type, name, email, department, dept_id, join_date, primary_amount, secondary_amount)
VALUES
    ('EMP101', 'FULL_TIME', 'Aarav Sharma', 'aarav.sharma@cognizant.com', 'Engineering', 1, '2022-06-15', 6500.00, 750.00),
    ('EMP102', 'FULL_TIME', 'Priya Nair',   'priya.nair@cognizant.com',   'Engineering', 1, '2021-03-10', 7800.00, 1100.00),
    ('EMP103', 'CONTRACT',  'Rohan Verma',  'rohan.verma@cognizant.com',  'QA',          2, '2024-01-08',   42.00,  160.00),
    ('EMP104', 'FULL_TIME', 'Sneha Iyer',   'sneha.iyer@cognizant.com',   'CloudOps',    3, '2023-09-01', 6000.00,  500.00),
    ('EMP105', 'CONTRACT',  'Vikram Patel', 'vikram.patel@cognizant.com', 'QA',          2, '2024-05-20',   38.50,  145.00);

INSERT INTO payroll_runs (employee_id, pay_month, gross_pay, net_pay) VALUES
    ('EMP101', '2026-11', 7250.00, 6017.50),
    ('EMP102', '2026-11', 8900.00, 7387.00),
    ('EMP103', '2026-11', 6720.00, 6048.00),
    ('EMP104', '2026-11', 6500.00, 5395.00),
    ('EMP105', '2026-11', 5582.50, 5024.25);

-- ============================================================================
-- Interview-Focused SQL Queries
-- ============================================================================

-- Q1: INNER JOIN employees with departments & computed gross/net pay
SELECT
    e.id,
    e.name,
    e.employee_type,
    d.dept_name,
    d.location,
    CASE
        WHEN e.employee_type = 'FULL_TIME' THEN ROUND((e.primary_amount + e.secondary_amount) * 0.83, 2)
        ELSE ROUND((e.primary_amount * e.secondary_amount) * 0.90, 2)
    END AS computed_net_pay
FROM employees e
INNER JOIN departments d ON e.dept_id = d.dept_id
ORDER BY computed_net_pay DESC;

-- Q2: LEFT JOIN to find departments with zero employees (classic interview query!)
SELECT d.dept_name, d.location, COUNT(e.id) AS headcount
FROM departments d
LEFT JOIN employees e ON d.dept_id = e.dept_id
GROUP BY d.dept_id, d.dept_name, d.location
HAVING COUNT(e.id) = 0;

-- Q3: Department-wise headcount and total net payroll using GROUP BY + HAVING
SELECT
    e.department,
    COUNT(*) AS headcount,
    ROUND(SUM(
        CASE
            WHEN e.employee_type = 'FULL_TIME' THEN (e.primary_amount + e.secondary_amount) * 0.83
            ELSE (e.primary_amount * e.secondary_amount) * 0.90
        END
    ), 2) AS total_net_payroll
FROM employees e
GROUP BY e.department
HAVING COUNT(*) >= 1
ORDER BY total_net_payroll DESC;

-- Q4: Find the 2nd highest net-paid employee using a Window Function (DENSE_RANK)
WITH ranked_payroll AS (
    SELECT
        id,
        name,
        department,
        ROUND(
            CASE
                WHEN employee_type = 'FULL_TIME' THEN (primary_amount + secondary_amount) * 0.83
                ELSE (primary_amount * secondary_amount) * 0.90
            END, 2
        ) AS net_pay,
        DENSE_RANK() OVER (
            ORDER BY
                CASE
                    WHEN employee_type = 'FULL_TIME' THEN (primary_amount + secondary_amount) * 0.83
                    ELSE (primary_amount * secondary_amount) * 0.90
                END DESC
        ) AS pay_rank
    FROM employees
)
SELECT id, name, department, net_pay
FROM ranked_payroll
WHERE pay_rank = 2;

-- Q5: Employees earning above the company average net pay (Subquery)
SELECT
    p.employee_id,
    e.name,
    e.department,
    p.net_pay
FROM payroll_runs p
INNER JOIN employees e ON p.employee_id = e.id
WHERE p.pay_month = '2026-11'
  AND p.net_pay > (
      SELECT AVG(net_pay)
      FROM payroll_runs
      WHERE pay_month = '2026-11'
  )
ORDER BY p.net_pay DESC;
