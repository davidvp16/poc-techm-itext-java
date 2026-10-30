package com.example.pdf.styles;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.constants.StandardFonts;

import java.io.IOException;

/**
 * Centralized theme configuration for PDF document styling.
 * Encapsulates brand colors, typography, margins, and spacing.
 */
public final class PdfTheme {

    // Brand Colors
    public static final Color COLOR_PRIMARY = new DeviceRgb(24, 76, 120);     // Deep Blue
    public static final Color COLOR_SECONDARY = new DeviceRgb(90, 105, 120);  // Slate Grey
    public static final Color COLOR_ACCENT = new DeviceRgb(0, 150, 136);      // Teal
    public static final Color COLOR_TEXT_MAIN = new DeviceRgb(33, 37, 41);    // Dark Charcoal
    public static final Color COLOR_TEXT_MUTED = new DeviceRgb(108, 117, 125);// Muted Grey
    public static final Color COLOR_ROW_ALT = new DeviceRgb(248, 249, 250);   // Very Light Grey
    public static final Color COLOR_BORDER = new DeviceRgb(222, 226, 230);    // Light Border
    public static final Color COLOR_WHITE = new DeviceRgb(255, 255, 255);

    // Margins (points: 1 inch = 72 points)
    public static final float MARGIN_TOP = 36f;
    public static final float MARGIN_BOTTOM = 36f;
    public static final float MARGIN_LEFT = 36f;
    public static final float MARGIN_RIGHT = 36f;

    // Font Sizes
    public static final float FONT_SIZE_TITLE = 20f;
    public static final float FONT_SIZE_SUBTITLE = 13f;
    public static final float FONT_SIZE_HEADER = 11f;
    public static final float FONT_SIZE_BODY = 10f;
    public static final float FONT_SIZE_SMALL = 8f;

    private PdfTheme() {
        // Utility class
    }

    public static PdfFont createRegularFont() {
        try {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load standard regular font", e);
        }
    }

    public static PdfFont createBoldFont() {
        try {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load standard bold font", e);
        }
    }

    public static PdfFont createObliqueFont() {
        try {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load standard oblique font", e);
        }
    }
}
