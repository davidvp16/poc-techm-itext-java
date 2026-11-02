package com.example.pdf.rendering;

import com.example.pdf.handlers.DocumentHandler;
import com.example.pdf.styles.PdfTheme;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

/**
 * Core engine responsible for initializing the iText PDF pipeline, setting page
 * geometry,
 * margins, default themes, and invoking the appropriate DocumentHandler.
 */
@Component
public class PdfGeneratorEngine {

    /**
     * Synchronously generates a PDF as a byte array for the provided data and
     * handler.
     *
     * @param handler DocumentHandler responsible for building the document content
     * @param data    input payload model
     * @param <T>     data type
     * @return raw PDF bytes
     */
    public <T> byte[] generate(DocumentHandler<T> handler, T data) {
        if (handler == null) {
            throw new IllegalArgumentException("DocumentHandler must not be null");
        }
        if (data == null) {
            throw new IllegalArgumentException("Data payload must not be null");
        }

        try (var byteArrayOutputStream = new ByteArrayOutputStream()) {
            var writer = new PdfWriter(byteArrayOutputStream);
            var pdfDocument = new PdfDocument(writer);

            // Standard Letter or A4 format
            pdfDocument.setDefaultPageSize(PageSize.A4);

            try (var document = new Document(pdfDocument)) {
                // Apply theme margins
                document.setMargins(
                        PdfTheme.MARGIN_TOP,
                        PdfTheme.MARGIN_RIGHT,
                        PdfTheme.MARGIN_BOTTOM,
                        PdfTheme.MARGIN_LEFT);

                // Apply default typography
                document.setFont(PdfTheme.createRegularFont());
                document.setFontSize(PdfTheme.FONT_SIZE_BODY);
                document.setFontColor(PdfTheme.COLOR_TEXT_MAIN);

                // Build specific content via the handler
                handler.buildDocument(document, data);
            }

            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF document: " + e.getMessage(), e);
        }
    }
}
