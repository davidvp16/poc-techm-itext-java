package com.example.pdf.components.impl;

import com.example.pdf.components.PdfComponent;
import com.example.pdf.styles.PdfTheme;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

/**
 * Reusable visual building block for header banners displaying title, subtitle, and metadata.
 */
public class HeaderComponent implements PdfComponent {

    private final String title;
    private final String subtitle;
    private final String metaLabel;
    private final String metaValue;

    public HeaderComponent(String title, String subtitle, String metaLabel, String metaValue) {
        this.title = title;
        this.subtitle = subtitle;
        this.metaLabel = metaLabel;
        this.metaValue = metaValue;
    }

    @Override
    public void render(Document document) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{60f, 40f}));
        table.setWidth(UnitValue.createPercentValue(100));
        table.setMarginBottom(18f);

        var boldFont = PdfTheme.createBoldFont();
        var regularFont = PdfTheme.createRegularFont();

        // Left section: Title & Subtitle
        Cell leftCell = new Cell().setBorder(Border.NO_BORDER).setPadding(0);
        leftCell.add(new Paragraph(title)
                .setFont(boldFont)
                .setFontSize(PdfTheme.FONT_SIZE_TITLE)
                .setFontColor(PdfTheme.COLOR_PRIMARY)
                .setMarginBottom(2f));
        if (subtitle != null && !subtitle.isBlank()) {
            leftCell.add(new Paragraph(subtitle)
                    .setFont(regularFont)
                    .setFontSize(PdfTheme.FONT_SIZE_SUBTITLE)
                    .setFontColor(PdfTheme.COLOR_SECONDARY)
                    .setMarginBottom(0f));
        }

        // Right section: Metadata (e.g., Document ID, Date)
        Cell rightCell = new Cell().setBorder(Border.NO_BORDER).setPadding(0);
        if (metaLabel != null && metaValue != null) {
            rightCell.add(new Paragraph(metaLabel)
                    .setFont(boldFont)
                    .setFontSize(PdfTheme.FONT_SIZE_SMALL)
                    .setFontColor(PdfTheme.COLOR_TEXT_MUTED)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(2f));
            rightCell.add(new Paragraph(metaValue)
                    .setFont(boldFont)
                    .setFontSize(PdfTheme.FONT_SIZE_SUBTITLE)
                    .setFontColor(PdfTheme.COLOR_ACCENT)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(0f));
        }

        table.addCell(leftCell);
        table.addCell(rightCell);
        document.add(table);

        // Accent divider line
        Table divider = new Table(UnitValue.createPercentArray(new float[]{100f}));
        divider.setWidth(UnitValue.createPercentValue(100));
        divider.setMarginBottom(15f);
        Cell lineCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(PdfTheme.COLOR_ACCENT, 2f))
                .setPadding(0);
        divider.addCell(lineCell);
        document.add(divider);
    }
}
