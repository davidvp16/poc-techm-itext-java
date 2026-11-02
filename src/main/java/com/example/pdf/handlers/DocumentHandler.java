package com.example.pdf.handlers;

import com.itextpdf.layout.Document;

/**
 * Strategy interface for generating specific PDF document types from typed
 * payload models.
 *
 * @param <T> the type of data transfer object / model
 */
public interface DocumentHandler<T> {

    /**
     * Identifies the document type supported by this handler (e.g. "invoice",
     * "receipt").
     *
     * @return supported document type identifier
     */
    String getSupportedType();

    /**
     * Builds and populates the PDF Document using the provided input data model.
     *
     * @param document target iText document
     * @param data     input payload
     */
    void buildDocument(Document document, T data);
}
