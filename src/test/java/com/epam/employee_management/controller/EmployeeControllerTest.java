package com.epam.employee_management.controller;

import com.epam.employee_management.exception.EmployeeNotFoundException;
import com.epam.employee_management.exception.GlobalExceptionHandler;
import com.epam.employee_management.model.Employee;
import com.epam.employee_management.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for EmployeeController.
 * Validates the POST, GET, and DELETE /api/employees endpoints.
 * 
 * Includes comprehensive test coverage for SCRUM-4 search functionality:
 * - Valid employee search scenarios
 * - Edge cases (non-existent employees, invalid IDs)
 * - Error handling and exception scenarios
 * 
 * @author EPAM Development Team
 * @since 1.1.0 - Added search endpoint tests for SCRUM-4
 */
@WebMvcTest(EmployeeController.class)
@Import(GlobalExceptionHandler.class)
class EmployeeControllerTest {

    private static final String VALID_NAME = "Ajay Gupta";
    private static final String VALID_DESIGNATION = "Lead Engineer";
    private static final Long VALID_ID = 1L;
    private static final Long NONEXISTENT_ID = 99L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should create employee and return 201 with saved employee")
    void shouldReturnCreatedEmployeeWhenValidRequest() throws Exception {
        Employee inputEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);

        Employee savedEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
        savedEmployee.setId(VALID_ID);

        when(employeeService.createEmployee(any(Employee.class)))
            .thenReturn(savedEmployee);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputEmployee)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(VALID_ID))
            .andExpect(jsonPath("$.employeeName").value(VALID_NAME))
            .andExpect(jsonPath("$.employeeDesignation").value(VALID_DESIGNATION));
    }

    @Test
    @DisplayName("Should return 204 No Content when employee is deleted successfully")
    void shouldReturnNoContentWhenEmployeeDeletedSuccessfully() throws Exception {
        doNothing().when(employeeService).deleteEmployee(VALID_ID);

        mockMvc.perform(delete("/api/employees/{id}", VALID_ID))
            .andExpect(status().isNoContent());

        verify(employeeService, times(1)).deleteEmployee(VALID_ID);
    }

    @Test
    @DisplayName("Should return 404 Not Found when deleting a non-existent employee")
    void shouldReturnNotFoundWhenDeletingNonExistentEmployee() throws Exception {
        doThrow(new EmployeeNotFoundException(NONEXISTENT_ID))
            .when(employeeService).deleteEmployee(NONEXISTENT_ID);

        mockMvc.perform(delete("/api/employees/{id}", NONEXISTENT_ID))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message")
                .value("Employee with id " + NONEXISTENT_ID + " not found"));

        verify(employeeService, times(1)).deleteEmployee(NONEXISTENT_ID);
    }

    // ============================================================================
    // SEARCH EMPLOYEE BY ID TESTS - SCRUM-4 Implementation
    // ============================================================================

    @Test
    @DisplayName("Should return 200 OK with employee details when valid ID is provided")
    void shouldReturnEmployeeWhenValidIdIsProvided() throws Exception {
        Employee expectedEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
        expectedEmployee.setId(VALID_ID);

        when(employeeService.findEmployeeById(VALID_ID)).thenReturn(expectedEmployee);

        mockMvc.perform(get("/api/employees/{id}", VALID_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(VALID_ID))
            .andExpect(jsonPath("$.employeeName").value(VALID_NAME))
            .andExpect(jsonPath("$.employeeDesignation").value(VALID_DESIGNATION));

        verify(employeeService, times(1)).findEmployeeById(VALID_ID);
    }

    @Test
    @DisplayName("Should return 404 Not Found when employee does not exist")
    void shouldReturnNotFoundWhenEmployeeDoesNotExist() throws Exception {
        when(employeeService.findEmployeeById(NONEXISTENT_ID))
            .thenThrow(new EmployeeNotFoundException(NONEXISTENT_ID));

        mockMvc.perform(get("/api/employees/{id}", NONEXISTENT_ID))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message")
                .value("Employee with id " + NONEXISTENT_ID + " not found"));

        verify(employeeService, times(1)).findEmployeeById(NONEXISTENT_ID);
    }

    @Test
    @DisplayName("Should handle large valid employee ID successfully") 
    void shouldHandleLargeValidEmployeeId() throws Exception {
        Long largeId = Long.MAX_VALUE;
        Employee expectedEmployee = new Employee("Test Employee", "Manager");
        expectedEmployee.setId(largeId);

        when(employeeService.findEmployeeById(largeId)).thenReturn(expectedEmployee);

        mockMvc.perform(get("/api/employees/{id}", largeId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(largeId))
            .andExpect(jsonPath("$.employeeName").value("Test Employee")); 

        verify(employeeService, times(1)).findEmployeeById(largeId);
    }

    @Test
    @DisplayName("Should return 404 Not Found for zero ID")
    void shouldReturnNotFoundForZeroId() throws Exception {
        when(employeeService.findEmployeeById(0L))
            .thenThrow(new EmployeeNotFoundException(0L));

        mockMvc.perform(get("/api/employees/{id}", 0))
            .andExpect(status().isNotFound());

        verify(employeeService, times(1)).findEmployeeById(0L);
    }

    @Test 
    @DisplayName("Should return 404 Not Found for negative employee ID")
    void shouldReturnNotFoundForNegativeId() throws Exception {
        when(employeeService.findEmployeeById(-1L))
            .thenThrow(new EmployeeNotFoundException(-1L));

        mockMvc.perform(get("/api/employees/{id}", -1))
            .andExpect(status().isNotFound());

        verify(employeeService, times(1)).findEmployeeById(-1L);
    }

    @Test
    @DisplayName("Should return different employees for different valid IDs")
    void shouldReturnDifferentEmployeesForDifferentIds() throws Exception {
        Long id1 = 1L;
        Long id2 = 2L;
        
        Employee employee1 = new Employee("John Doe", "Developer");
        employee1.setId(id1);
        
        Employee employee2 = new Employee("Jane Smith", "Manager");
        employee2.setId(id2);

        when(employeeService.findEmployeeById(id1)).thenReturn(employee1);
        when(employeeService.findEmployeeById(id2)).thenReturn(employee2);

        // Test first employee
        mockMvc.perform(get("/api/employees/{id}", id1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeName").value("John Doe"))
            .andExpect(jsonPath("$.employeeDesignation").value("Developer"));

        // Test second employee  
        mockMvc.perform(get("/api/employees/{id}", id2))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeName").value("Jane Smith"))
            .andExpect(jsonPath("$.employeeDesignation").value("Manager"));

        verify(employeeService, times(1)).findEmployeeById(id1);
        verify(employeeService, times(1)).findEmployeeById(id2);
    }

    @Test
    @DisplayName("Should handle service runtime exception properly")
    void shouldHandleServiceRuntimeException() throws Exception {
        when(employeeService.findEmployeeById(VALID_ID))
            .thenThrow(new RuntimeException("Database connection failure"));

        org.junit.jupiter.api.Assertions.assertThrows(jakarta.servlet.ServletException.class, () ->
            mockMvc.perform(get("/api/employees/{id}", VALID_ID))
        );

        verify(employeeService, times(1)).findEmployeeById(VALID_ID);
    }
}
