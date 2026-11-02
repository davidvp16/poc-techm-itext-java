package com.example.pdf.handlers.impl;

import com.example.pdf.components.impl.HeaderComponent;
import com.example.pdf.components.impl.TableComponent;
import com.example.pdf.dto.InvoiceItemDto;
import com.example.pdf.dto.InvoiceRequestDto;
import com.example.pdf.handlers.DocumentHandler;
import com.example.pdf.styles.PdfTheme;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Concrete DocumentHandler implementation for creating styled invoices.
 */
@Component
public class InvoiceDocumentHandler implements DocumentHandler<InvoiceRequestDto> {

        private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.US);

        @Override
        public String getSupportedType() {
                return "invoice";
        }

        @Override
        public void buildDocument(Document document, InvoiceRequestDto data) {
                var boldFont = PdfTheme.createBoldFont();
                var regularFont = PdfTheme.createRegularFont();
                var italicFont = PdfTheme.createObliqueFont();

                // 1. Header Component
                String company = (data.companyName() != null && !data.companyName().isBlank())
                                ? data.companyName()
                                : "Acme Corporation";
                new HeaderComponent(
                                company,
                                "Commercial Invoice",
                                "INVOICE #",
                                data.invoiceNumber() != null ? data.invoiceNumber() : "INV-0001").render(document);

                // 2. Billing & Meta Information Two-Column Grid
                Table infoGrid = new Table(UnitValue.createPercentArray(new float[] { 50f, 50f }));
                infoGrid.setWidth(UnitValue.createPercentValue(100));
                infoGrid.setMarginBottom(16f);

                // Left: Bill To
                Cell billToCell = new Cell().setBorder(Border.NO_BORDER).setPadding(0);
                billToCell.add(new Paragraph("BILLED TO:")
                                .setFont(boldFont)
                                .setFontSize(PdfTheme.FONT_SIZE_SMALL)
                                .setFontColor(PdfTheme.COLOR_TEXT_MUTED)
                                .setMarginBottom(3f));
                billToCell.add(new Paragraph(data.customerName() != null ? data.customerName() : "Valued Customer")
                                .setFont(boldFont)
                                .setFontSize(PdfTheme.FONT_SIZE_BODY)
                                .setFontColor(PdfTheme.COLOR_TEXT_MAIN)
                                .setMarginBottom(1f));
                if (data.customerEmail() != null && !data.customerEmail().isBlank()) {
                        billToCell.add(new Paragraph(data.customerEmail())
                                        .setFont(regularFont)
                                        .setFontSize(PdfTheme.FONT_SIZE_BODY)
                                        .setFontColor(PdfTheme.COLOR_TEXT_MUTED)
                                        .setMarginBottom(0f));
                }

                // Right: Invoice Metadata (Issue / Due Date)
                Cell datesCell = new Cell().setBorder(Border.NO_BORDER).setPadding(0);
                String issueStr = data.issueDate() != null ? data.issueDate().format(DATE_FORMATTER) : "N/A";
                String dueStr = data.dueDate() != null ? data.dueDate().format(DATE_FORMATTER) : "Upon Receipt";

                Paragraph datesPara = new Paragraph()
                                .setTextAlignment(TextAlignment.RIGHT)
                                .add(new Paragraph("Issue Date: ").setFont(boldFont)
                                                .setFontSize(PdfTheme.FONT_SIZE_BODY)
                                                .setFontColor(PdfTheme.COLOR_TEXT_MAIN))
                                .add(new Paragraph(issueStr + "\n").setFont(regularFont)
                                                .setFontSize(PdfTheme.FONT_SIZE_BODY)
                                                .setFontColor(PdfTheme.COLOR_TEXT_MUTED))
                                .add(new Paragraph("Due Date: ").setFont(boldFont).setFontSize(PdfTheme.FONT_SIZE_BODY)
                                                .setFontColor(PdfTheme.COLOR_TEXT_MAIN))
                                .add(new Paragraph(dueStr).setFont(regularFont).setFontSize(PdfTheme.FONT_SIZE_BODY)
                                                .setFontColor(PdfTheme.COLOR_TEXT_MUTED));
                datesCell.add(datesPara);

                infoGrid.addCell(billToCell);
                infoGrid.addCell(datesCell);
                document.add(infoGrid);

                // 3. Itemized Products/Services Table
                float[] columnWidths = new float[] { 50f, 15f, 15f, 20f };
                List<String> headers = List.of("Description", "Qty", "Unit Price", "Total");
                List<List<String>> rows = new ArrayList<>();

                if (data.items() != null) {
                        for (InvoiceItemDto item : data.items()) {
                                rows.add(List.of(
                                                item.description() != null ? item.description() : "",
                                                String.valueOf(item.quantity()),
                                                formatCurrency(item.unitPrice()),
                                                formatCurrency(item.total())));
                        }
                }

                List<TextAlignment> alignments = List.of(
                                TextAlignment.LEFT,
                                TextAlignment.CENTER,
                                TextAlignment.RIGHT,
                                TextAlignment.RIGHT);

                new TableComponent(columnWidths, headers, rows, alignments).render(document);

                // 4. Totals Summary Table
                Table totalsTable = new Table(UnitValue.createPercentArray(new float[] { 65f, 35f }));
                totalsTable.setWidth(UnitValue.createPercentValue(100));
                totalsTable.setMarginTop(8f);
                totalsTable.setMarginBottom(20f);

                // Blank left spacer
                totalsTable.addCell(new Cell().setBorder(Border.NO_BORDER));

                // Right box with subtotal, tax, grand total
                Table summaryBox = new Table(UnitValue.createPercentArray(new float[] { 50f, 50f }));
                summaryBox.setWidth(UnitValue.createPercentValue(100));

                addSummaryRow(summaryBox, "Subtotal:", formatCurrency(data.subtotal()), false, boldFont, regularFont);
                if (data.tax() != null) {
                        addSummaryRow(summaryBox, "Tax:", formatCurrency(data.tax()), false, boldFont, regularFont);
                }
                addSummaryRow(summaryBox, "Total Amount:", formatCurrency(data.totalAmount()), true, boldFont,
                                boldFont);

                totalsTable.addCell(new Cell().setBorder(Border.NO_BORDER).setPadding(0).add(summaryBox));
                document.add(totalsTable);

                // 5. Notes & Footer
                if (data.notes() != null && !data.notes().isBlank()) {
                        Table notesBox = new Table(UnitValue.createPercentArray(new float[] { 100f }));
                        notesBox.setWidth(UnitValue.createPercentValue(100));
                        Cell noteCell = new Cell()
                                        .setBackgroundColor(PdfTheme.COLOR_ROW_ALT)
                                        .setBorder(new SolidBorder(PdfTheme.COLOR_BORDER, 0.5f))
                                        .setPadding(8f)
                                        .add(new Paragraph("Notes & Instructions:")
                                                        .setFont(boldFont)
                                                        .setFontSize(PdfTheme.FONT_SIZE_SMALL)
                                                        .setFontColor(PdfTheme.COLOR_PRIMARY)
                                                        .setMarginBottom(2f))
                                        .add(new Paragraph(data.notes())
                                                        .setFont(italicFont)
                                                        .setFontSize(PdfTheme.FONT_SIZE_SMALL)
                                                        .setFontColor(PdfTheme.COLOR_TEXT_MUTED));
                        notesBox.addCell(noteCell);
                        document.add(notesBox);
                }
        }

        private void addSummaryRow(Table table, String label, String value, boolean isTotal,
                        com.itextpdf.kernel.font.PdfFont labelFont,
                        com.itextpdf.kernel.font.PdfFont valueFont) {
                Cell labelCell = new Cell().setBorder(Border.NO_BORDER).setPadding(3f);
                labelCell.add(new Paragraph(label)
                                .setFont(labelFont)
                                .setFontSize(isTotal ? PdfTheme.FONT_SIZE_SUBTITLE : PdfTheme.FONT_SIZE_BODY)
                                .setFontColor(isTotal ? PdfTheme.COLOR_PRIMARY : PdfTheme.COLOR_TEXT_MAIN)
                                .setTextAlignment(TextAlignment.LEFT));

                Cell valueCell = new Cell().setBorder(Border.NO_BORDER).setPadding(3f);
                valueCell.add(new Paragraph(value)
                                .setFont(valueFont)
                                .setFontSize(isTotal ? PdfTheme.FONT_SIZE_SUBTITLE : PdfTheme.FONT_SIZE_BODY)
                                .setFontColor(isTotal ? PdfTheme.COLOR_PRIMARY : PdfTheme.COLOR_TEXT_MAIN)
                                .setTextAlignment(TextAlignment.RIGHT));

                if (isTotal) {
                        labelCell.setBorderTop(new SolidBorder(PdfTheme.COLOR_PRIMARY, 1f));
                        valueCell.setBorderTop(new SolidBorder(PdfTheme.COLOR_PRIMARY, 1f));
                }

                table.addCell(labelCell);
                table.addCell(valueCell);
        }

        private String formatCurrency(BigDecimal amount) {
                if (amount == null) {
                        return CURRENCY_FORMAT.format(0.00);
                }
                return CURRENCY_FORMAT.format(amount);
        }
}
