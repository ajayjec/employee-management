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
     * Finds and retrieves an employee record by its unique ID.
     * Performs a database lookup to fetch the employee details.
     * 
     * This method supports the core search functionality required by HR users
     * and managers to quickly locate and view employee information.
     *
     * @param id the unique identifier of the employee to search for
     * @return the employee record if found
     * @throws EmployeeNotFoundException when no employee is found for the given ID
     * @throws IllegalArgumentException when the provided ID is null
     * 
     * @since 1.1.0
     * @author EPAM Development Team
     */
    public Employee findEmployeeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        
        return employeeRepository.findById(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));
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
