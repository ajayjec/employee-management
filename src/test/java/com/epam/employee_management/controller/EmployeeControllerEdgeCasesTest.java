package com.epam.employee_management.controller;

import com.epam.employee_management.model.Employee;
import com.epam.employee_management.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerEdgeCasesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createEmployee_whenServiceThrows_shouldPropagateException() throws Exception {
        Employee input = new Employee("Test User", "Tester");

        when(employeeService.createEmployee(any(Employee.class)))
            .thenThrow(new RuntimeException("database unavailable"));

        org.junit.jupiter.api.Assertions.assertThrows(jakarta.servlet.ServletException.class, () ->
            mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
        );
    }

    @Test
    void createEmployee_withMalformedJson_shouldReturnBadRequest() throws Exception {
        String malformed = "{\"employeeName\": \"Bad JSON\"";

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformed))
            .andExpect(status().isBadRequest());
    }
}
