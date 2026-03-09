package com.epam.employee_management.controller;

import com.epam.employee_management.model.Employee;
import com.epam.employee_management.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for Employee operations.
 * Provides endpoint to create and store employee details.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Constructor injection for EmployeeService.
     *
     * @param employeeService the employee service
     */
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Creates a new employee record.
     *
     * POST /api/employees
     *
     * @param employee the employee details from request body
     * @return the created employee with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<Employee> createEmployee(
            @RequestBody Employee employee) {
        Employee savedEmployee = employeeService.createEmployee(employee);
        return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
    }

    /**
     * Searches and retrieves an employee record by their unique identifier.
     * 
     * This endpoint enables HR users and managers to quickly locate and view 
     * detailed employee information using the employee ID. The operation supports
     * the core search functionality required for employee management operations.
     * 
     * <h3>Usage:</h3>
     * <pre>
     * GET /api/employees/{id}
     * where {id} is the unique employee identifier (positive integer)
     * </pre>
     * 
     * <h3>Business Logic:</h3>
     * <ul>
     *   <li>Validates the provided employee ID for proper format and range</li>
     *   <li>Performs database lookup to retrieve employee details</li>
     *   <li>Returns complete employee information if found</li>
     *   <li>Handles edge cases like non-existent or invalid IDs gracefully</li>
     * </ul>
     * 
     * <h3>Error Handling:</h3>
     * <ul>
     *   <li>Returns 404 Not Found if employee doesn't exist</li>
     *   <li>Returns 400 Bad Request for invalid ID format</li>
     *   <li>Returns 500 Internal Server Error for unexpected failures</li>
     * </ul>
     *
     * @param id the unique identifier of the employee to search for.
     *           Must be a positive integer greater than 0.
     * @return ResponseEntity containing the found employee with HTTP 200 status,
     *         or appropriate error response with corresponding HTTP status
     * @throws com.epam.employee_management.exception.EmployeeNotFoundException 
     *         when no employee exists with the given ID (handled by GlobalExceptionHandler)
     * 
     * @see Employee the employee entity returned in response
     * @see com.epam.employee_management.service.EmployeeService#findEmployeeById(Long)
     * @see com.epam.employee_management.exception.GlobalExceptionHandler
     * 
     * @since 1.1.0
     * @author EPAM Development Team - SCRUM-4 Implementation
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> searchEmployeeById(@PathVariable Long id) {
        Employee foundEmployee = employeeService.findEmployeeById(id);
        return ResponseEntity.ok(foundEmployee);
    }

    /**
     * Deletes an employee record by ID.
     *
     * DELETE /api/employees/{id}
     *
     * @param id the unique identifier of the employee to delete
     * @return HTTP 204 No Content on success, or 404 if employee not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
