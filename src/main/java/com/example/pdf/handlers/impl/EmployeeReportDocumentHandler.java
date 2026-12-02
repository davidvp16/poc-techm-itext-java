package com.example.pdf.handlers.impl;

import com.example.pdf.dto.EmployeeDto;
import com.example.pdf.dto.EmployeeReportRequestDto;
import com.example.pdf.handlers.DocumentHandler;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Concrete DocumentHandler implementation matching employee.jrxml exactly:
 * - Landscape A4 (842 x 595), 20pt margins
 * - Serif typography (Times Roman / Times Bold)
 * - Exact JRXML colors: #736343 (brown), #E6DAC3 (alt row), #F2EBDF (footer bar), #999999 (lines)
 * - Exact page footer with formatted date on the left and "Page X of Y" on the right
 */
@Component
public class EmployeeReportDocumentHandler implements DocumentHandler<EmployeeReportRequestDto> {

    // Exact colors from employee.jrxml
    private static final Color COLOR_BROWN = new DeviceRgb(115, 99, 67);       // #736343
    private static final Color COLOR_ROW_ALT = new DeviceRgb(230, 218, 195);   // #E6DAC3
    private static final Color COLOR_FOOTER_BG = new DeviceRgb(242, 235, 223); // #F2EBDF
    private static final Color COLOR_LINE = new DeviceRgb(153, 153, 153);      // #999999
    private static final Color COLOR_BLACK = new DeviceRgb(0, 0, 0);           // #000000

    private static final DateTimeFormatter FOOTER_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", Locale.US);

    @Override
    public String getSupportedType() {
        return "employee-report";
    }

    @Override
    public void buildDocument(Document document, EmployeeReportRequestDto data) {
        PdfDocument pdfDoc = document.getPdfDocument();
        pdfDoc.setDefaultPageSize(PageSize.A4.rotate());

        // Exact 20pt margins from employee.jrxml (bottom 45pt to leave room for the 24pt page footer band)
        document.setMargins(20f, 20f, 45f, 20f);

        PdfFont serifRegular = createFont(StandardFonts.TIMES_ROMAN);
        PdfFont serifBold = createFont(StandardFonts.TIMES_BOLD);

        LocalDate reportDate = data.generatedDate() != null ? data.generatedDate() : LocalDate.now();

        // Register exact page footer event handler
        PageFooterHandler footerHandler = new PageFooterHandler(pdfDoc, serifRegular, reportDate);
        pdfDoc.addEventHandler(PdfDocumentEvent.END_PAGE, footerHandler);

        // 1. Title Band (height ~88pt, centered)
        String company = (data.companyName() != null && !data.companyName().isBlank())
                ? data.companyName()
                : "XYZ Corporation";
        String subtitle = (data.reportTitle() != null && !data.reportTitle().isBlank())
                ? data.reportTitle()
                : "List of Employees";

        document.add(new Paragraph(company)
                .setFont(serifBold)
                .setFontSize(36f)
                .setFontColor(COLOR_BLACK)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(0f)
                .setMarginBottom(0f));

        document.add(new Paragraph(subtitle)
                .setFont(serifRegular)
                .setFontSize(18f)
                .setFontColor(COLOR_BROWN)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(0f)
                .setMarginBottom(20f));

        // 2. Column Header + Detail Table (exact x-column proportions: 135, 185, 160, 160, 162 = 802pt)
        float[] columnWidths = {135f, 185f, 160f, 160f, 162f};
        Table table = new Table(UnitValue.createPointArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));

        List<String> headers = List.of("ID", "BirthDate", "Designation", "Name", "Salary");
        for (String header : headers) {
            Cell headerCell = new Cell()
                    .add(new Paragraph(header)
                            .setFont(serifBold)
                            .setFontSize(12f)
                            .setFontColor(COLOR_BROWN)
                            .setMargin(0f))
                    .setBorder(Border.NO_BORDER)
                    .setBorderBottom(new SolidBorder(COLOR_LINE, 0.5f))
                    .setPaddingTop(0f)
                    .setPaddingBottom(2f)
                    .setPaddingLeft(0f)
                    .setPaddingRight(4f);
            table.addHeaderCell(headerCell);
        }

        // Detail rows with conditionalStyle: $V{REPORT_COUNT} % 2 == 0 -> #E6DAC3
        if (data.employees() != null) {
            for (int i = 0; i < data.employees().size(); i++) {
                EmployeeDto emp = data.employees().get(i);
                int reportCount = i + 1;
                boolean isEvenRow = (reportCount % 2 == 0);

                List<String> values = List.of(
                        emp.id() != null ? String.valueOf(emp.id()) : "",
                        emp.birthDate() != null ? emp.birthDate().toString() : "",
                        emp.designation() != null ? emp.designation() : "",
                        emp.name() != null ? emp.name() : "",
                        emp.salary() != null ? emp.salary().toPlainString() : ""
                );

                for (String value : values) {
                    Cell cell = new Cell()
                            .add(new Paragraph(value)
                                    .setFont(serifRegular)
                                    .setFontSize(12f)
                                    .setFontColor(COLOR_BLACK)
                                    .setMargin(0f))
                            .setBorder(Border.NO_BORDER)
                            .setPaddingTop(1f)
                            .setPaddingBottom(1f)
                            .setPaddingLeft(0f)
                            .setPaddingRight(4f);
                    if (isEvenRow) {
                        cell.setBackgroundColor(COLOR_ROW_ALT);
                    }
                    table.addCell(cell);
                }
            }
        }

        // 3. Column Footer thin line (#999999, 0.5pt)
        Cell footerLineCell = new Cell(1, 5)
                .setBorder(Border.NO_BORDER)
                .setBorderTop(new SolidBorder(COLOR_LINE, 0.5f))
                .setPadding(0f)
                .setHeight(4f);
        table.addFooterCell(footerLineCell);

        document.add(table);

        // Fill in total page count for "Page X of Y"
        footerHandler.writeTotalPages(pdfDoc);
    }

    private PdfFont createFont(String fontName) {
        try {
            return PdfFontFactory.createFont(fontName);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load standard font: " + fontName, e);
        }
    }

    /**
     * Renders the exact JRXML pageFooter band:
     * Full-width #F2EBDF bar with formatted date on the left and "Page X of Y" on the right.
     */
    private static class PageFooterHandler implements IEventHandler {

        private final PdfFormXObject totalPagesPlaceholder;
        private final PdfFont font;
        private final String formattedDate;

        PageFooterHandler(PdfDocument pdfDoc, PdfFont font, LocalDate reportDate) {
            this.totalPagesPlaceholder = new PdfFormXObject(new Rectangle(0, 0, 30, 14));
            this.font = font;
            this.formattedDate = reportDate.format(FOOTER_DATE_FORMATTER);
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

            // Full-width #F2EBDF background bar
            pdfCanvas.saveState()
                    .setFillColor(COLOR_FOOTER_BG)
                    .rectangle(0, barY, pageSize.getWidth(), barHeight)
                    .fill()
                    .restoreState();

            // Left: formatted date (x=22, y=barY, height=barHeight)
            try (Canvas leftCanvas = new Canvas(pdfCanvas, new Rectangle(22f, barY, 250f, barHeight))) {
                leftCanvas.add(new Paragraph(formattedDate)
                        .setFont(font)
                        .setFontSize(10f)
                        .setFontColor(COLOR_BROWN)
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
                        .setFontColor(COLOR_BROWN)
                        .setTextAlignment(TextAlignment.RIGHT)
                        .setMargin(0f)
                        .setPaddingTop(5f));
            }

            // Place the total-pages XObject right after "Page X of"
            pdfCanvas.addXObjectAt(totalPagesPlaceholder, totalPlaceholderX, barY + 5f);
        }

        void writeTotalPages(PdfDocument pdfDoc) {
            try (Canvas canvas = new Canvas(totalPagesPlaceholder, pdfDoc)) {
                canvas.add(new Paragraph(" " + pdfDoc.getNumberOfPages())
                        .setFont(font)
                        .setFontSize(10f)
                        .setFontColor(COLOR_BROWN)
                        .setVerticalAlignment(VerticalAlignment.MIDDLE)
                        .setMargin(0f));
            }
        }
    }
}
