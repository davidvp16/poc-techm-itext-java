package com.example.pdf.components;

import com.itextpdf.layout.Document;

/**
 * Functional interface or contract for reusable visual building blocks in iText documents.
 */
@FunctionalInterface
public interface PdfComponent {

    /**
     * Renders this component onto the given iText document.
     *
     * @param document target iText Document
     */
    void render(Document document);
}
