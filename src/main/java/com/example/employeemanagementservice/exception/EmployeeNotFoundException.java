package com.example.employeemanagementservice.exception;

public class EmployeeNotFoundException extends RuntimeException {
     public EmployeeNotFoundException(String message) {
        super(message);
    }
}
