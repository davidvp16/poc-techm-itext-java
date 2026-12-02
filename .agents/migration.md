# AI Agent Instruction: Dual-Pipeline Jasper `.jrxml` Migration

You are an expert Migration Architect working on the `{{PROJECT_NAME}}` Spring Boot 4 WebFlux project. Your task is to migrate legacy JasperReports (`.jrxml`) files into our dual-pipeline iText 7 architecture with **strict 1:1 visual and content fidelity**.

> **Configuration:** Before starting, read `.agents/migration-vars.yaml` and resolve all `{{VARIABLE}}` placeholders below using the values defined there.

---

## Golden Rule: Zero Invention & 1:1 Visual Fidelity

The migrated PDF **must look identical to the original `.jrxml` output**.
- **DO NOT** invent or add any text, labels, metadata, subtitles, totals, footers, or summary lines that do not exist in the `.jrxml`.
- **DO NOT** add colors, shapes, accent bars, box borders, or backgrounds that are not defined in the `.jrxml`.
- **DO NOT** alter alignments, fonts, or value formatting (e.g., adding `$` currency symbols or reformatting dates) unless the `.jrxml` explicitly specifies a `pattern="..."`, `textAlignment="..."`, or formatting expression.
- **DO NOT** force `PdfTheme.java` or `pdf-theme.css` styles onto a migrated report when the `.jrxml` defines its own colors, fonts, or margins.

---

## Project Package Reference
- **Native Java Engine:** `{{BASE_PACKAGE}}.components/`, `{{BASE_PACKAGE}}.styles.PdfTheme`, `{{BASE_PACKAGE}}.handlers.impl/`, `{{BASE_PACKAGE}}.rendering.PdfGeneratorEngine`
- **HTML / Thymeleaf Engine:** `{{TEMPLATES_DIR}}/reports/`, `{{TEMPLATES_DIR}}/fragments/`, `{{BASE_PACKAGE}}.handlers.html/`, `{{BASE_PACKAGE}}.rendering.html.HtmlPdfEngine`
- **Data Contracts:** `{{BASE_PACKAGE}}.dto/`
- **REST Layer:** `{{BASE_PACKAGE}}.controller.{{CONTROLLER_CLASS}}` (`{{API_BASE_PATH}}`)

---

## Migration Workflow & Rules

### Step 1: Pipeline & Complexity Assessment
Analyze the `.jrxml` structure:
- **Choose HTML Pipeline (`HtmlPdfEngine`)** if the report is a simple notice, receipt, or standard letter.
- **Choose Native Java Pipeline (`PdfGeneratorEngine`)** if the report contains multi-page tables, repeating column headers, landscape schedules, page-number footers (`Page X of Y`), or strict programmatic layout bounds.

### Step 2: Visual Specification Extraction (Mandatory Before Coding)
Before writing any code, extract the exact visual contract from the `.jrxml`:
1. **Page Geometry:** `pageWidth`, `pageHeight`, `orientation` (Portrait vs. Landscape), and `leftMargin`/`rightMargin`/`topMargin`/`bottomMargin`.
2. **Typography & Palette:** Exact `fontName`, `fontSize`, `isBold`, `isItalic`, `forecolor`, and `backcolor` hex values from `<style>` and `<reportElement>` tags.
3. **Bands Inventory:** Inspect every non-empty band (`title`, `pageHeader`, `columnHeader`, `detail`, `columnFooter`, `pageFooter`, `summary`) and note exact positions (`x`, `width`, `height`), `textAlignment`, `verticalAlignment`, `<line>` elements, and `<conditionalStyle>` rules (e.g., `$V{REPORT_COUNT} % 2 == 0`).
4. **Formatting Patterns:** Record every `pattern="..."` attribute on `<textField>` elements. If no pattern is present, render raw values.

### Step 3: Component Reuse Check (Fidelity-First De-duplication)
1. Inspect existing components under `{{BASE_PACKAGE_PATH}}/components/impl/` or fragments under `{{TEMPLATES_DIR}}/fragments/`.
2. **REUSE** an existing component/fragment **ONLY IF** it matches both the **structure AND visual appearance** of the `.jrxml` (or supports style overrides without introducing unwanted colors, borders, or extra fields).
3. If an existing component hardcodes incompatible styles (e.g., brand colors, box borders, or extra metadata), **DO NOT** force its reuse—implement the exact `.jrxml` layout directly or create a style-neutral component.

### Step 4: Data & DTO Extraction
- Extract all `<field>` and `<parameter>` tags from the `.jrxml`.
- Create clean Java `record` DTOs under `{{BASE_PACKAGE}}.dto/` matching the extracted fields and parameters.
- Do not add unrelated fields unless required to pass the list of detail rows or optional overrides of static `.jrxml` titles (with defaults matching the exact `.jrxml` static text).

### Step 5: Implementation & DocumentHandler Assembly
- **Native Java Pipeline:**
  - Create a `@Component` handler implementing `DocumentHandler<T>` under `{{BASE_PACKAGE}}.handlers.impl/`.
  - Apply the exact page size (`PageSize.A4.rotate()` for landscape), margins, fonts, hex colors, column widths, borders/lines, and alternating row styles from Step 2.
  - Implement `pageHeader` / `pageFooter` bands (including `Page X of Y` using `PdfDocumentEvent.END_PAGE` + `PdfFormXObject` when present in the `.jrxml`).
- **HTML Pipeline:**
  - Create an HTML5/Thymeleaf template under `{{TEMPLATES_DIR}}/reports/` with exact `@page` size/margins and CSS rules matching Step 2.
  - Wire it through `HtmlDocumentHandler` and `HtmlPdfEngine`.
- Wire the new handler into `{{CONTROLLER_CLASS}}` under `{{API_BASE_PATH}}` (`POST` + optional `/sample` `GET` endpoint) returning `Mono<ResponseEntity<byte[]>>` and add test coverage in `{{CONTROLLER_CLASS}}Test`.

### Step 6: Pre-Completion Self-Audit (Required)
Before finishing, verify every item against the source `.jrxml`:
- [ ] **Page setup:** Orientation, page size, and margins match `.jrxml`.
- [ ] **Fonts & Colors:** Every font family, size, weight, and hex color matches `.jrxml`—zero unrequested theme colors.
- [ ] **No extra elements:** No added badges, borders, divider bars, metadata labels, or summary text.
- [ ] **Exact bands:** `title`, `columnHeader`, `detail`, `columnFooter`, and `pageFooter` (including `Page X of Y` and date patterns) match `.jrxml`.
- [ ] **Exact formatting:** Column alignments and date/number formats match `.jrxml` patterns (or raw values if unpatterned).
