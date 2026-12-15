package com.cognizant.payroll.repository;

import com.cognizant.payroll.model.Employee;

import java.util.Collection;
import java.util.List;

/**
 * Persistence abstraction for loading and saving employee records.
 */
public interface EmployeeRepository {

    /**
     * Loads all persisted employees. Returns an empty list if storage does not exist yet.
     *
     * @return list of loaded employees
     */
    List<Employee> loadAll();

    /**
     * Saves the complete collection of employees to persistent storage.
     *
     * @param employees employees to persist
     */
    void saveAll(Collection<Employee> employees);
}
