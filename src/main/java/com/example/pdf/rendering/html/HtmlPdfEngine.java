package com.example.pdf.rendering.html;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

/**
 * HTML-to-PDF rendering engine utilizing iText 7 pdfHTML (HtmlConverter).
 * Converts rendered HTML markup into a byte array containing the generated PDF
 * document.
 */
@Component
public class HtmlPdfEngine {

    /**
     * Converts an HTML string into PDF bytes using default converter properties.
     *
     * @param html the rendered HTML content
     * @return raw PDF bytes
     */
    public byte[] convertHtmlToPdf(String html) {
        return convertHtmlToPdf(html, null);
    }

    /**
     * Converts an HTML string into PDF bytes using optional custom
     * ConverterProperties.
     *
     * @param html                the rendered HTML content
     * @param converterProperties optional converter properties (base URI, font
     *                            provider, etc.)
     * @return raw PDF bytes
     */
    public byte[] convertHtmlToPdf(String html, ConverterProperties converterProperties) {
        if (html == null || html.isBlank()) {
            throw new IllegalArgumentException("HTML content must not be null or blank");
        }

        try (var outputStream = new ByteArrayOutputStream()) {
            if (converterProperties != null) {
                HtmlConverter.convertToPdf(html, outputStream, converterProperties);
            } else {
                HtmlConverter.convertToPdf(html, outputStream);
            }
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert HTML to PDF: " + e.getMessage(), e);
        }
    }
}
