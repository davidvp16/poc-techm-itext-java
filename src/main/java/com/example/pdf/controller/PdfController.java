package com.example.pdf.controller;

import com.example.pdf.dto.InvoiceItemDto;
import com.example.pdf.dto.InvoiceRequestDto;
import com.example.pdf.handlers.InvoiceDocumentHandler;
import com.example.pdf.rendering.PdfGeneratorEngine;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Lightweight Spring WebFlux REST controller for PDF generation.
 * Generates the iText PDF synchronously and returns the PDF byte stream
 * wrapped reactively as Mono<ResponseEntity<byte[]>> with appropriate application/pdf headers.
 */
@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final PdfGeneratorEngine pdfGeneratorEngine;
    private final InvoiceDocumentHandler invoiceDocumentHandler;

    public PdfController(PdfGeneratorEngine pdfGeneratorEngine,
                         InvoiceDocumentHandler invoiceDocumentHandler) {
        this.pdfGeneratorEngine = pdfGeneratorEngine;
        this.invoiceDocumentHandler = invoiceDocumentHandler;
    }

    /**
     * POST endpoint to generate an invoice PDF from an incoming JSON payload.
     *
     * @param request JSON representation of InvoiceRequestDto
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @PostMapping(value = "/invoice", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> generateInvoicePdf(@RequestBody InvoiceRequestDto request) {
        return Mono.fromCallable(() -> {
            byte[] pdfBytes = pdfGeneratorEngine.generate(invoiceDocumentHandler, request);
            String filename = "invoice-" + (request.invoiceNumber() != null ? request.invoiceNumber() : "document") + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(pdfBytes);
        });
    }

    /**
     * Convenience GET endpoint demonstrating generation with sample mock data.
     *
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @GetMapping(value = "/sample-invoice", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> getSampleInvoicePdf() {
        var sampleRequest = new InvoiceRequestDto(
                "INV-2026-9042",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                "TechM Global Solutions",
                "finance@techm.example.com",
                "Cloud Solutions Inc.",
                "100 Innovation Way, Suite 400, New York, NY",
                List.of(
                        new InvoiceItemDto("Enterprise Cloud Architecture Consulting", 40, new BigDecimal("175.00"), new BigDecimal("7000.00")),
                        new InvoiceItemDto("High-Throughput Reactive PDF Engine PoC", 1, new BigDecimal("3500.00"), new BigDecimal("3500.00")),
                        new InvoiceItemDto("DevOps & Kubernetes Pipeline Optimization", 16, new BigDecimal("150.00"), new BigDecimal("2400.00"))
                ),
                new BigDecimal("12900.00"),
                new BigDecimal("1032.00"),
                new BigDecimal("13932.00"),
                "Payment is due within 30 days of invoice date. Thank you for partnering with us!"
        );

        return generateInvoicePdf(sampleRequest);
    }
}
