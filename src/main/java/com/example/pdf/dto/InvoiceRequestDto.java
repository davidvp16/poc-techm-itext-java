package com.example.pdf.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object representing an Invoice document request.
 */
public record InvoiceRequestDto(
        String invoiceNumber,
        LocalDate issueDate,
        LocalDate dueDate,
        String customerName,
        String customerEmail,
        String companyName,
        String companyAddress,
        List<InvoiceItemDto> items,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal totalAmount,
        String notes
) {
}
