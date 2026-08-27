package com.example.employeemanagementservice.employee.dto;

import java.math.BigDecimal;

public record DepartmentSummaryDTO(
        String department,
        long employeeCount,
        BigDecimal totalPayroll) {
}
