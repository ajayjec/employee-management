package com.epam.employee_management.service;

import com.epam.employee_management.exception.EmployeeNotFoundException;
import com.epam.employee_management.model.Employee;
import com.epam.employee_management.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeService class.
 * Tests business logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_DESIGNATION = "Software Engineer";
    private static final Long GENERATED_ID = 1L;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee inputEmployee;
    private Employee savedEmployee;

    @BeforeEach
    void setUp() {
        inputEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
        savedEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
        savedEmployee.setId(GENERATED_ID);
    }

    @Test
    @DisplayName("Should create employee successfully when valid employee provided")
    void shouldCreateEmployeeWhenValidEmployeeProvided() {
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        Employee result = employeeService.createEmployee(inputEmployee);
        assertNotNull(result);
        assertEquals(GENERATED_ID, result.getId());
        assertEquals(VALID_NAME, result.getEmployeeName());
        assertEquals(VALID_DESIGNATION, result.getEmployeeDesignation());
        verify(employeeRepository, times(1)).save(inputEmployee);
    }

    @Test
    @DisplayName("Should delegate to repository when create employee called")
    void shouldDelegateToRepositoryWhenCreateEmployeeCalled() {
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        employeeService.createEmployee(inputEmployee);
        verify(employeeRepository, times(1)).save(inputEmployee);
        verifyNoMoreInteractions(employeeRepository);
    }

    @Test
    @DisplayName("Should propagate repository exceptions")
    void shouldPropagateExceptionWhenRepositoryThrowsException() {
        RuntimeException repositoryException = new RuntimeException("Database connection failed");
        when(employeeRepository.save(any(Employee.class))).thenThrow(repositoryException);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.createEmployee(inputEmployee);
        });
        assertEquals("Database connection failed", exception.getMessage());
        verify(employeeRepository, times(1)).save(inputEmployee);
    }

    @Test
    @DisplayName("Should handle repository returning null")
    void shouldHandleNullResultWhenRepositoryReturnsNull() {
        when(employeeRepository.save(any(Employee.class))).thenReturn(null);
        Employee result = employeeService.createEmployee(inputEmployee);
        assertNull(result);
        verify(employeeRepository, times(1)).save(inputEmployee);
    }

    // -------------------------------------------------------------------------
    // deleteEmployee tests
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Should delete employee successfully when valid ID provided")
    void shouldDeleteEmployeeWhenValidIdProvided() {
        when(employeeRepository.existsById(GENERATED_ID)).thenReturn(true);
        doNothing().when(employeeRepository).deleteById(GENERATED_ID);

        employeeService.deleteEmployee(GENERATED_ID);

        verify(employeeRepository, times(1)).existsById(GENERATED_ID);
        verify(employeeRepository, times(1)).deleteById(GENERATED_ID);
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException when employee not found for delete")
    void shouldThrowExceptionWhenEmployeeNotFoundForDelete() {
        when(employeeRepository.existsById(GENERATED_ID)).thenReturn(false);

        EmployeeNotFoundException exception = assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.deleteEmployee(GENERATED_ID)
        );

        assertEquals("Employee with id " + GENERATED_ID + " not found", exception.getMessage());
        verify(employeeRepository, times(1)).existsById(GENERATED_ID);
        verify(employeeRepository, never()).deleteById(any());
    }

    // -------------------------------------------------------------------------
    // findEmployeeById tests - SCRUM-4 Implementation  
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Should return employee when valid ID provided for search")
    void shouldReturnEmployeeWhenValidIdProvidedForSearch() {
        when(employeeRepository.findById(GENERATED_ID)).thenReturn(Optional.of(savedEmployee));

        Employee result = employeeService.findEmployeeById(GENERATED_ID);

        assertNotNull(result);
        assertEquals(GENERATED_ID, result.getId());
        assertEquals(VALID_NAME, result.getEmployeeName());
        assertEquals(VALID_DESIGNATION, result.getEmployeeDesignation());
        verify(employeeRepository, times(1)).findById(GENERATED_ID);
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException when employee not found for search")
    void shouldThrowExceptionWhenEmployeeNotFoundForSearch() {
        when(employeeRepository.findById(GENERATED_ID)).thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.findEmployeeById(GENERATED_ID)
        );

        assertEquals("Employee with id " + GENERATED_ID + " not found", exception.getMessage());
        verify(employeeRepository, times(1)).findById(GENERATED_ID);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when null ID provided for search")
    void shouldThrowIllegalArgumentExceptionWhenNullIdProvidedForSearch() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> employeeService.findEmployeeById(null)
        );

        assertEquals("Employee ID cannot be null", exception.getMessage());
        verify(employeeRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should handle repository exception during search")
    void shouldPropagateRepositoryExceptionDuringSearch() {
        RuntimeException repositoryException = new RuntimeException("Database connection failed");
        when(employeeRepository.findById(GENERATED_ID)).thenThrow(repositoryException);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> employeeService.findEmployeeById(GENERATED_ID)
        );

        assertEquals("Database connection failed", exception.getMessage());
        verify(employeeRepository, times(1)).findById(GENERATED_ID);
    }

    @Test
    @DisplayName("Should handle search for zero ID correctly")
    void shouldHandleZeroIdSearch() {
        Long zeroId = 0L;
        when(employeeRepository.findById(zeroId)).thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.findEmployeeById(zeroId)
        );

        assertEquals("Employee with id " + zeroId + " not found", exception.getMessage());
        verify(employeeRepository, times(1)).findById(zeroId);
    }

    @Test
    @DisplayName("Should handle search for negative ID correctly")  
    void shouldHandleNegativeIdSearch() {
        Long negativeId = -1L;
        when(employeeRepository.findById(negativeId)).thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.findEmployeeById(negativeId)
        );

        assertEquals("Employee with id " + negativeId + " not found", exception.getMessage());
        verify(employeeRepository, times(1)).findById(negativeId);
    }

    @Test
    @DisplayName("Should handle search for large ID values")
    void shouldHandleLargeIdSearch() {
        Long largeId = Long.MAX_VALUE;
        Employee employeeWithLargeId = new Employee("Test User", "Test Role");
        employeeWithLargeId.setId(largeId);

        when(employeeRepository.findById(largeId)).thenReturn(Optional.of(employeeWithLargeId));

        Employee result = employeeService.findEmployeeById(largeId);

        assertNotNull(result);
        assertEquals(largeId, result.getId());
        verify(employeeRepository, times(1)).findById(largeId);
    }
}
