package com.example.pdf.controller;

import com.example.pdf.dto.EmployeeDto;
import com.example.pdf.dto.EmployeeReportRequestDto;
import com.example.pdf.dto.InvoiceItemDto;
import com.example.pdf.dto.InvoiceRequestDto;
import com.example.pdf.handlers.html.HtmlDocumentHandler;
import com.example.pdf.handlers.impl.EmployeeReportDocumentHandler;
import com.example.pdf.handlers.impl.InvoiceDocumentHandler;
import com.example.pdf.rendering.PdfGeneratorEngine;
import com.example.pdf.rendering.html.HtmlPdfEngine;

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
 * wrapped reactively as Mono<ResponseEntity<byte[]>> with appropriate
 * application/pdf headers.
 */
@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final PdfGeneratorEngine pdfGeneratorEngine;
    private final InvoiceDocumentHandler invoiceDocumentHandler;
    private final EmployeeReportDocumentHandler employeeReportDocumentHandler;
    private final HtmlPdfEngine htmlPdfEngine;
    private final HtmlDocumentHandler htmlDocumentHandler;

    public PdfController(PdfGeneratorEngine pdfGeneratorEngine,
            InvoiceDocumentHandler invoiceDocumentHandler,
            EmployeeReportDocumentHandler employeeReportDocumentHandler,
            HtmlPdfEngine htmlPdfEngine,
            HtmlDocumentHandler htmlDocumentHandler) {
        this.pdfGeneratorEngine = pdfGeneratorEngine;
        this.invoiceDocumentHandler = invoiceDocumentHandler;
        this.employeeReportDocumentHandler = employeeReportDocumentHandler;
        this.htmlPdfEngine = htmlPdfEngine;
        this.htmlDocumentHandler = htmlDocumentHandler;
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
            String filename = "invoice-" + (request.invoiceNumber() != null ? request.invoiceNumber() : "document")
                    + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(pdfBytes);
        });
    }

    /**
     * POST endpoint to generate a PDF using the HTML-to-PDF rendering pipeline
     * (Thymeleaf + iText pdfHTML).
     *
     * @param request JSON representation of InvoiceRequestDto
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @PostMapping(value = "/html/invoice", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> generateHtmlPdf(@RequestBody InvoiceRequestDto request) {
        return Mono.fromCallable(() -> {
            String renderedHtml = htmlDocumentHandler.render("reports/invoice-report", request);
            byte[] pdfBytes = htmlPdfEngine.convertHtmlToPdf(renderedHtml);
            String filename = "html-invoice-" + (request.invoiceNumber() != null ? request.invoiceNumber() : "document")
                    + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(pdfBytes);
        });
    }

    /**
     * Convenience GET endpoint demonstrating HTML-to-PDF generation with sample
     * mock data.
     *
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @GetMapping(value = "/html/sample", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> getSampleHtmlPdf() {
        return generateHtmlPdf(createSampleInvoiceRequest());
    }

    /**
     * Convenience GET endpoint demonstrating generation with sample mock data.
     *
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @GetMapping(value = "/sample-invoice", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> getSampleInvoicePdf() {
        return generateInvoicePdf(createSampleInvoiceRequest());
    }

    /**
     * POST endpoint to generate an Employee List PDF (migrated from employee.jrxml)
     * using the native Java layout engine.
     *
     * @param request JSON representation of EmployeeReportRequestDto
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @PostMapping(value = "/employees", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> generateEmployeeReportPdf(@RequestBody EmployeeReportRequestDto request) {
        return Mono.fromCallable(() -> {
            byte[] pdfBytes = pdfGeneratorEngine.generate(employeeReportDocumentHandler, request);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"employee-report.pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(pdfBytes);
        });
    }

    /**
     * Convenience GET endpoint demonstrating Employee List PDF generation with sample mock data.
     *
     * @return Mono of ResponseEntity containing PDF bytes
     */
    @GetMapping(value = "/employees/sample", produces = MediaType.APPLICATION_PDF_VALUE)
    public Mono<ResponseEntity<byte[]>> getSampleEmployeeReportPdf() {
        var sampleRequest = new EmployeeReportRequestDto(
                "XYZ Corporation",
                "List of Employees",
                LocalDate.now(),
                List.of(
                        new EmployeeDto(1001, LocalDate.of(1988, 4, 15), "Principal Architect", "Alice Johnson", new BigDecimal("145000.00")),
                        new EmployeeDto(1002, LocalDate.of(1992, 8, 22), "Senior Java Engineer", "Carlos Mendez", new BigDecimal("122500.00")),
                        new EmployeeDto(1003, LocalDate.of(1995, 11, 3), "DevOps Specialist", "Priya Nair", new BigDecimal("115000.00")),
                        new EmployeeDto(1004, LocalDate.of(1985, 1, 29), "Engineering Manager", "David Kim", new BigDecimal("158000.00"))
                )
        );
        return generateEmployeeReportPdf(sampleRequest);
    }

    private InvoiceRequestDto createSampleInvoiceRequest() {
        return new InvoiceRequestDto(
                "INV-2026-9042",
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                "TechM Global Solutions",
                "finance@techm.example.com",
                "Cloud Solutions Inc.",
                "100 Innovation Way, Suite 400, New York, NY",
                List.of(
                        new InvoiceItemDto("Enterprise Cloud Architecture Consulting", 40, new BigDecimal("175.00"),
                                new BigDecimal("7000.00")),
                        new InvoiceItemDto("High-Throughput Reactive PDF Engine PoC", 1, new BigDecimal("3500.00"),
                                new BigDecimal("3500.00")),
                        new InvoiceItemDto("DevOps & Kubernetes Pipeline Optimization", 16, new BigDecimal("150.00"),
                                new BigDecimal("2400.00"))),
                new BigDecimal("12900.00"),
                new BigDecimal("1032.00"),
                new BigDecimal("13932.00"),
                "Payment is due within 30 days of invoice date. Thank you for partnering with us!");
    }
}
