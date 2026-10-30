package com.example.pdf.controller;

import com.example.pdf.handlers.InvoiceDocumentHandler;
import com.example.pdf.rendering.PdfGeneratorEngine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@WebFluxTest(controllers = PdfController.class)
@Import({PdfGeneratorEngine.class, InvoiceDocumentHandler.class})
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
}
