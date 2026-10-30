package com.example.pdf.components.impl;

import com.example.pdf.components.PdfComponent;
import com.example.pdf.styles.PdfTheme;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.util.List;

/**
 * Reusable visual building block for rendering modern styled data tables.
 */
public class TableComponent implements PdfComponent {

    private final float[] columnWidths;
    private final List<String> headers;
    private final List<List<String>> rows;
    private final List<TextAlignment> alignments;

    public TableComponent(float[] columnWidths,
                          List<String> headers,
                          List<List<String>> rows,
                          List<TextAlignment> alignments) {
        this.columnWidths = columnWidths;
        this.headers = headers;
        this.rows = rows;
        this.alignments = alignments;
    }

    @Override
    public void render(Document document) {
        Table table = new Table(UnitValue.createPercentArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));
        table.setMarginTop(12f);
        table.setMarginBottom(12f);

        var boldFont = PdfTheme.createBoldFont();
        var regularFont = PdfTheme.createRegularFont();

        // Render Headers
        for (int i = 0; i < headers.size(); i++) {
            TextAlignment alignment = (alignments != null && i < alignments.size())
                    ? alignments.get(i)
                    : TextAlignment.LEFT;

            Cell headerCell = new Cell()
                    .add(new Paragraph(headers.get(i))
                            .setFont(boldFont)
                            .setFontSize(PdfTheme.FONT_SIZE_HEADER)
                            .setFontColor(PdfTheme.COLOR_WHITE)
                            .setTextAlignment(alignment))
                    .setBackgroundColor(PdfTheme.COLOR_PRIMARY)
                    .setPadding(6f)
                    .setBorder(new SolidBorder(PdfTheme.COLOR_PRIMARY, 1f));
            table.addHeaderCell(headerCell);
        }

        // Render Data Rows
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            List<String> rowData = rows.get(rowIndex);
            Color rowBg = (rowIndex % 2 == 1) ? PdfTheme.COLOR_ROW_ALT : PdfTheme.COLOR_WHITE;

            for (int colIndex = 0; colIndex < rowData.size(); colIndex++) {
                TextAlignment alignment = (alignments != null && colIndex < alignments.size())
                        ? alignments.get(colIndex)
                        : TextAlignment.LEFT;

                Cell dataCell = new Cell()
                        .add(new Paragraph(rowData.get(colIndex))
                                .setFont(regularFont)
                                .setFontSize(PdfTheme.FONT_SIZE_BODY)
                                .setFontColor(PdfTheme.COLOR_TEXT_MAIN)
                                .setTextAlignment(alignment))
                        .setBackgroundColor(rowBg)
                        .setPadding(6f)
                        .setBorder(new SolidBorder(PdfTheme.COLOR_BORDER, 0.5f));
                table.addCell(dataCell);
            }
        }

        document.add(table);
    }
}
