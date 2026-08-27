package com.example.employeemanagementservice.employee.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.example.employeemanagementservice.employee.dto.DepartmentSummaryDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeAggregateDTO;
import com.example.employeemanagementservice.employee.dto.EmployeePageResponseDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeRequestDTO;
import com.example.employeemanagementservice.employee.model.Employee;
import com.example.employeemanagementservice.employee.repository.EmployeeRepository;
import com.example.employeemanagementservice.exception.DuplicateEmailException;
import com.example.employeemanagementservice.exception.EmployeeNotFoundException;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void getAllEmployeesPassesSearchAndDepartmentFilters() {
        Employee employee = employee(201, "Alice", "Smith");
        PageRequest pageRequest = PageRequest.of(0, 10);
        when(employeeRepository.findByFilters("Engineering", "alice", pageRequest))
                .thenReturn(new PageImpl<>(List.of(employee), pageRequest, 1));

        EmployeePageResponseDTO response = employeeService.getAllEmployees(
                "Engineering", "alice", pageRequest);

        assertEquals(1, response.getTotalElements());
        assertEquals("Alice", response.getEmployees().get(0).getFirstName());
        verify(employeeRepository).findByFilters(
                "Engineering", "alice", pageRequest);
    }

    @Test
    void createEmployeeRejectsDuplicateEmail() {
        EmployeeRequestDTO request = request();
        when(employeeRepository.existsByEmail("alice@example.com"))
                .thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> employeeService.createEmployee(request));

        assertEquals(
                "Employee with email alice@example.com already exists",
                exception.getMessage());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeByIdRejectsMissingEmployee() {
        when(employeeRepository.findById(404))
                .thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(404));

        assertEquals("Employee not found with id: 404", exception.getMessage());
    }

    @Test
    void reportMethodsDelegateToAggregateRepositoryQueries() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        DepartmentSummaryDTO departmentSummary = new DepartmentSummaryDTO(
                "Engineering", 2, BigDecimal.valueOf(150000));
        EmployeeAggregateDTO totals = new EmployeeAggregateDTO(
                2, BigDecimal.valueOf(150000));
        when(employeeRepository.summarizeByDepartment(from, to, "all"))
                .thenReturn(List.of(departmentSummary));
        when(employeeRepository.summarizeEmployees(from, to, "all"))
                .thenReturn(totals);

        assertEquals(
                List.of(departmentSummary),
                employeeService.summarizeByDepartment(from, to, "all"));
        assertEquals(
                totals,
                employeeService.summarizeEmployees(from, to, "all"));
    }

    private Employee employee(int id, String firstName, String lastName) {
        Employee employee = new Employee();
        employee.setEmployeeId(id);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail("alice@example.com");
        employee.setDepartment("Engineering");
        employee.setJobTitle("Engineer");
        employee.setHireDate(LocalDate.of(2026, 1, 1));
        employee.setSalary(BigDecimal.valueOf(75000));
        return employee;
    }

    private EmployeeRequestDTO request() {
        EmployeeRequestDTO request = new EmployeeRequestDTO();
        request.setEmployeeId(201);
        request.setFirstName("Alice");
        request.setLastName("Smith");
        request.setEmail("alice@example.com");
        request.setPhone("5550100");
        request.setDepartment("Engineering");
        request.setJobTitle("Engineer");
        request.setSalary(BigDecimal.valueOf(75000));
        request.setHireDate(LocalDate.of(2026, 1, 1));
        return request;
    }
}
