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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for EmployeeController.
 * Validates the POST and DELETE /api/employees endpoints.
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
}
