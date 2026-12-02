package com.example.pdf.components.impl;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;

/**
 * Reusable per-request page footer event handler that renders a full-width footer bar
 * with left-aligned text (e.g., report date) and right-aligned "Page X of Y" numbering.
 *
 * <p>Instantiate once per PDF generation request, register on {@link PdfDocumentEvent#END_PAGE},
 * and invoke {@link #writeTotalPages(PdfDocument)} after adding all document content.</p>
 */
public class PageFooterHandler implements IEventHandler {

    private final PdfFormXObject totalPagesPlaceholder;
    private final PdfFont font;
    private final String leftText;
    private final Color backgroundColor;
    private final Color textColor;

    public PageFooterHandler(PdfFont font,
                             String leftText,
                             Color backgroundColor,
                             Color textColor) {
        this.totalPagesPlaceholder = new PdfFormXObject(new Rectangle(0, 0, 30, 14));
        this.font = font;
        this.leftText = leftText != null ? leftText : "";
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
    }

    @Override
    public void handleEvent(Event event) {
        PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
        PdfDocument pdfDoc = docEvent.getDocument();
        PdfPage page = docEvent.getPage();
        int pageNumber = pdfDoc.getPageNumber(page);
        Rectangle pageSize = page.getPageSize();

        float barY = 20f;
        float barHeight = 24f;

        PdfCanvas pdfCanvas = new PdfCanvas(page.newContentStreamBefore(), page.getResources(), pdfDoc);

        // Full-width background bar (optional if backgroundColor is null)
        if (backgroundColor != null) {
            pdfCanvas.saveState()
                    .setFillColor(backgroundColor)
                    .rectangle(0, barY, pageSize.getWidth(), barHeight)
                    .fill()
                    .restoreState();
        }

        // Left: label / formatted date
        try (Canvas leftCanvas = new Canvas(pdfCanvas, new Rectangle(22f, barY, 250f, barHeight))) {
            leftCanvas.add(new Paragraph(leftText)
                    .setFont(font)
                    .setFontSize(10f)
                    .setFontColor(textColor)
                    .setMargin(0f)
                    .setPaddingTop(5f));
        }

        // Right: "Page X of " + placeholder for total pages
        float rightTextWidth = 80f;
        float totalPlaceholderX = pageSize.getWidth() - 55f;
        try (Canvas rightCanvas = new Canvas(pdfCanvas,
                new Rectangle(totalPlaceholderX - rightTextWidth - 3f, barY, rightTextWidth, barHeight))) {
            rightCanvas.add(new Paragraph("Page " + pageNumber + " of")
                    .setFont(font)
                    .setFontSize(10f)
                    .setFontColor(textColor)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMargin(0f)
                    .setPaddingTop(5f));
        }

        // Place the total-pages XObject right after "Page X of"
        pdfCanvas.addXObjectAt(totalPagesPlaceholder, totalPlaceholderX, barY + 5f);
    }

    /**
     * Populates the total page count ("Y" in "Page X of Y") across all pages.
     * Must be called after all content has been added to the document.
     */
    public void writeTotalPages(PdfDocument pdfDoc) {
        try (Canvas canvas = new Canvas(totalPagesPlaceholder, pdfDoc)) {
            canvas.add(new Paragraph(" " + pdfDoc.getNumberOfPages())
                    .setFont(font)
                    .setFontSize(10f)
                    .setFontColor(textColor)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE)
                    .setMargin(0f));
        }
    }
}
