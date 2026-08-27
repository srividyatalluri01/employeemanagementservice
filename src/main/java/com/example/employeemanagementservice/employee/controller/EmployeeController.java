package com.example.employeemanagementservice.employee.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.employeemanagementservice.employee.dto.DepartmentSummaryDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeAggregateDTO;
import com.example.employeemanagementservice.employee.dto.EmployeePageResponseDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeRequestDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeResponseDTO;
import com.example.employeemanagementservice.employee.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public EmployeePageResponseDTO getAllEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String name,
            Pageable pageable) {

        return employeeService.getAllEmployees(
                department, name, pageable);
    }

    @GetMapping("/report/summary")
    public Map<String, Object> getReportSummary(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam(required = false, defaultValue = "all") String department) {

        List<DepartmentSummaryDTO> byDepartment =
                employeeService.summarizeByDepartment(from, to, department);
        EmployeeAggregateDTO totals =
                employeeService.summarizeEmployees(from, to, department);

        return Map.of(
                "employeeCount", totals.employeeCount(),
                "totalPayroll", totals.totalPayroll(),
                "byDepartment", byDepartment);
    }

    @GetMapping("/{id}")
    public EmployeeResponseDTO getEmployeeById(@PathVariable Integer id) {
        return employeeService.getEmployeeById(id);
    }

    @PostMapping
    public EmployeeResponseDTO createEmployee(
            @Valid @RequestBody EmployeeRequestDTO request) {

        return employeeService.createEmployee(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponseDTO updateEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody EmployeeRequestDTO request) {

        return employeeService.updateEmployee(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Integer id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok("Employee deleted successfully");
    }
}
