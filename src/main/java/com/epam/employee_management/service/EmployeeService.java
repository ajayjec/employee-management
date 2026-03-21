package com.epam.employee_management.service;

import com.epam.employee_management.exception.EmployeeNotFoundException;
import com.epam.employee_management.model.Employee;
import com.epam.employee_management.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

/**
 * Service layer for managing Employee operations.
 * Encapsulates business logic for employee creation.
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    /**
     * Constructor injection for EmployeeRepository.
     *
     * @param employeeRepository the employee repository
     */
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Creates and stores a new employee record in the database.
     *
     * @param employee the employee details to persist
     * @return the saved employee with generated ID
     */
    public Employee createEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * Deletes an employee record by its unique ID.
     * Throws {@link EmployeeNotFoundException} if the employee does not exist.
     *
     * @param id the unique identifier of the employee to delete
     * @throws EmployeeNotFoundException when no employee is found for the given ID
     */
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }
}
