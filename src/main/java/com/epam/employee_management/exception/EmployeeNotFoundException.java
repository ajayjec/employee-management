package com.epam.employee_management.exception;

/**
 * Exception thrown when an employee record is not found in the system.
 */
public class EmployeeNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs an EmployeeNotFoundException with a detail message.
     *
     * @param id the ID of the employee that was not found
     */
    public EmployeeNotFoundException(Long id) {
        super("Employee with id " + id + " not found");
    }
}
