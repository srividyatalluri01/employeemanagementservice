package com.example.employeemanagementservice.employee.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.employeemanagementservice.employee.dto.DepartmentSummaryDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeAggregateDTO;
import com.example.employeemanagementservice.employee.dto.EmployeePageResponseDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeRequestDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeResponseDTO;
import com.example.employeemanagementservice.employee.model.Employee;
import com.example.employeemanagementservice.employee.repository.EmployeeRepository;
import com.example.employeemanagementservice.exception.DuplicateEmailException;
import com.example.employeemanagementservice.exception.EmployeeNotFoundException;

@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {

        logger.info("Creating employee with email: {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Employee with email " + request.getEmail() + " already exists");
        }

        Employee employee = new Employee();

        employee.setEmployeeId(request.getEmployeeId());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setJobTitle(request.getJobTitle());
        employee.setSalary(request.getSalary());
        employee.setHireDate(request.getHireDate());

        Employee savedEmployee = employeeRepository.save(employee);

        logger.info("Employee created successfully with id: {}",
                savedEmployee.getEmployeeId());

        return toResponse(savedEmployee, "Employee created successfully");
    }

    public java.util.List<DepartmentSummaryDTO> summarizeByDepartment(
            java.time.LocalDate fromDate,
            java.time.LocalDate toDate,
            String department) {

        return employeeRepository.summarizeByDepartment(
                fromDate, toDate, department);
    }

    public EmployeeAggregateDTO summarizeEmployees(
            java.time.LocalDate fromDate,
            java.time.LocalDate toDate,
            String department) {

        return employeeRepository.summarizeEmployees(
                fromDate, toDate, department);
    }

    public EmployeePageResponseDTO getAllEmployees(
            String department,
            String name,
            Pageable pageable) {

        Page<Employee> employees = employeeRepository.findByFilters(
            department,
            name,
            pageable);

        List<EmployeeResponseDTO> employeeResponses = employees
            .map(employee -> toResponse(employee, null))
            .getContent();

        EmployeePageResponseDTO response = new EmployeePageResponseDTO();

        response.setEmployees(employeeResponses);
        response.setPage(employees.getNumber());
        response.setSize(employees.getSize());
        response.setTotalElements(employees.getTotalElements());
        response.setTotalPages(employees.getTotalPages());

        return response;
    }

    public EmployeeResponseDTO getEmployeeById(Integer id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

        return toResponse(employee, null);
    }

    @Transactional
    public EmployeeResponseDTO updateEmployee(Integer id, EmployeeRequestDTO request) {

        logger.info("Updating employee with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

        if (employeeRepository.existsByEmailAndEmployeeIdNot(
                request.getEmail(), id)) {

            throw new DuplicateEmailException(
                    "Employee with email " + request.getEmail()
                            + " already exists");
        }

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setJobTitle(request.getJobTitle());
        employee.setSalary(request.getSalary());
        employee.setHireDate(request.getHireDate());

        Employee updatedEmployee = employeeRepository.save(employee);

        logger.info("Employee updated successfully with id: {}", id);

        return toResponse(updatedEmployee, "Employee updated successfully");
    }

    public void deleteEmployee(Integer id) {
        logger.info("Deleting employee with id: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

        employeeRepository.delete(employee);
        logger.info("Employee deleted successfully with id: {}", id);
    }

    private EmployeeResponseDTO toResponse(
            Employee employee,
            String message) {

        EmployeeResponseDTO response = new EmployeeResponseDTO();
        response.setEmployeeId(employee.getEmployeeId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setPhone(employee.getPhone());
        response.setDepartment(employee.getDepartment());
        response.setJobTitle(employee.getJobTitle());
        response.setSalary(employee.getSalary());
        response.setHireDate(employee.getHireDate());
        response.setMessage(message);
        return response;
    }
}
