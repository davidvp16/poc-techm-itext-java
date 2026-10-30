package com.example.pdf.dto;

import java.math.BigDecimal;

/**
 * Line item in an invoice.
 */
public record InvoiceItemDto(
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal total
) {
    public InvoiceItemDto {
        if (total == null && unitPrice != null) {
            total = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
