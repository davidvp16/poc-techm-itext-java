package com.example.pdf.controller;

import com.example.pdf.dto.InvoiceItemDto;
import com.example.pdf.dto.InvoiceRequestDto;
import com.example.pdf.handlers.html.HtmlDocumentHandler;
import com.example.pdf.handlers.impl.EmployeeReportDocumentHandler;
import com.example.pdf.handlers.impl.InvoiceDocumentHandler;
import com.example.pdf.rendering.PdfGeneratorEngine;
import com.example.pdf.rendering.html.HtmlPdfEngine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@WebFluxTest(controllers = PdfController.class)
@Import({
        PdfGeneratorEngine.class,
        InvoiceDocumentHandler.class,
        EmployeeReportDocumentHandler.class,
        HtmlPdfEngine.class,
        HtmlDocumentHandler.class,
        SpringTemplateEngine.class
})
class PdfControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldGenerateSampleInvoicePdfSuccessfully() {
        webTestClient.get()
                .uri("/api/pdf/sample-invoice")
                .accept(MediaType.APPLICATION_PDF)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_PDF)
                .expectHeader().valueMatches("Content-Disposition", "inline; filename=\"invoice-.*\\.pdf\"")
                .expectBody(byte[].class)
                .value(bytes -> {
                    assertThat(bytes).isNotEmpty();
                    // PDF magic number header check: %PDF-
                    assertThat(new String(bytes, 0, 5)).isEqualTo("%PDF-");
                });
    }

    @Test
    void shouldGenerateHtmlInvoicePdfSuccessfully() {
        var request = new InvoiceRequestDto(
                "INV-2026-HTML-1",
                LocalDate.of(2026, 10, 30),
                LocalDate.of(2026, 11, 30),
                "Customer Test Corp",
                "billing@testcorp.com",
                "Vendor Tech Corp",
                "500 Enterprise Blvd",
                List.of(
                        new InvoiceItemDto("Consulting Services", 10, new BigDecimal("150.00"),
                                new BigDecimal("1500.00"))),
                new BigDecimal("1500.00"),
                new BigDecimal("120.00"),
                new BigDecimal("1620.00"),
                "Payment terms: Net 30");

        webTestClient.post()
                .uri("/api/pdf/html/invoice")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .accept(MediaType.APPLICATION_PDF)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_PDF)
                .expectHeader().valueMatches("Content-Disposition", "inline; filename=\"html-invoice-.*\\.pdf\"")
                .expectBody(byte[].class)
                .value(bytes -> {
                    assertThat(bytes).isNotEmpty();
                    assertThat(new String(bytes, 0, 5)).isEqualTo("%PDF-");
                });
    }

    @Test
    void shouldGenerateSampleEmployeeReportPdfSuccessfully() {
        webTestClient.get()
                .uri("/api/pdf/employees/sample")
                .accept(MediaType.APPLICATION_PDF)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_PDF)
                .expectHeader().valueMatches("Content-Disposition", "inline; filename=\"employee-report\\.pdf\"")
                .expectBody(byte[].class)
                .value(bytes -> {
                    assertThat(bytes).isNotEmpty();
                    assertThat(new String(bytes, 0, 5)).isEqualTo("%PDF-");
                });
    }
}
