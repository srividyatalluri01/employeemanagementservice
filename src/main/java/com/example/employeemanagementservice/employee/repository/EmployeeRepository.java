package com.example.employeemanagementservice.employee.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.employeemanagementservice.employee.dto.DepartmentSummaryDTO;
import com.example.employeemanagementservice.employee.dto.EmployeeAggregateDTO;
import com.example.employeemanagementservice.employee.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
  boolean existsByEmail(String email);
  boolean existsByEmailAndEmployeeIdNot(String email, Integer employeeId);
  @Query("""
      SELECT e FROM Employee e
      WHERE (:department IS NULL OR TRIM(:department) = ''
          OR LOWER(e.department) = LOWER(:department))
        AND (:name IS NULL OR TRIM(:name) = ''
          OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
          OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
          OR LOWER(e.email) LIKE LOWER(CONCAT('%', :name, '%'))
          OR LOWER(e.department) LIKE LOWER(CONCAT('%', :name, '%'))
          OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :name, '%'))
          OR LOWER(e.phone) LIKE LOWER(CONCAT('%', :name, '%')))
      """)
    Page<Employee> findByFilters(
            @Param("department") String department,
            @Param("name") String name,
            Pageable pageable);

    @Query("""
        SELECT new com.example.employeemanagementservice.employee.dto.DepartmentSummaryDTO(
            e.department, COUNT(e), COALESCE(SUM(e.salary), 0))
        FROM Employee e
        WHERE e.hireDate >= :fromDate
          AND e.hireDate <= :toDate
          AND (:department IS NULL OR :department = 'all'
               OR LOWER(e.department) = LOWER(:department))
        GROUP BY e.department
        ORDER BY e.department
        """)
    List<DepartmentSummaryDTO> summarizeByDepartment(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("department") String department);

    @Query("""
        SELECT new com.example.employeemanagementservice.employee.dto.EmployeeAggregateDTO(
            COUNT(e), COALESCE(SUM(e.salary), 0))
        FROM Employee e
        WHERE e.hireDate >= :fromDate
          AND e.hireDate <= :toDate
          AND (:department IS NULL OR :department = 'all'
               OR LOWER(e.department) = LOWER(:department))
        """)
    EmployeeAggregateDTO summarizeEmployees(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("department") String department);
}
