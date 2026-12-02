package com.example.pdf.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object representing an Employee List report request migrated from employee.jrxml.
 */
public record EmployeeReportRequestDto(
        String companyName,
        String reportTitle,
        LocalDate generatedDate,
        List<EmployeeDto> employees
) {
}
