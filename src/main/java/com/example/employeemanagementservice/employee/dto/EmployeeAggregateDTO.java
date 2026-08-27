package com.example.employeemanagementservice.employee.dto;

import java.math.BigDecimal;

public record EmployeeAggregateDTO(
        long employeeCount,
        BigDecimal totalPayroll) {
}
