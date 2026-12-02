package com.example.pdf.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object representing a single employee record migrated from employee.jrxml.
 * Maps JRXML fields: EMPLOYEE_ID, EMPLOYEE_BDATE, EMPLOYEE_DESIGNATION, EMPLOYEE_EMPNAME, EMPLOYEE_SALARY.
 */
public record EmployeeDto(
        Integer id,
        LocalDate birthDate,
        String designation,
        String name,
        BigDecimal salary
) {
}
