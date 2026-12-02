# Agent Workspace Index: poc-techm-itext-java

## Project Overview
Modular Java 25 & Spring Boot 4 WebFlux Proof of Concept (PoC) for individual iText 7 PDF generation supporting two cleanly separated architectural pipelines:
1. **Native Java Programmatic Layout Engine:** Low-level, high-throughput document composition via iText 7 Core primitives and composable UI components.
2. **HTML-to-PDF Template Engine:** High-fidelity declarative HTML & CSS templating via Spring Boot Thymeleaf and iText 7 `pdfHTML`.

- **Language / Runtime:** Java 25 (OpenJDK toolchain)
- **Framework:** Spring Boot 4 (`4.0.0-M1`) with Spring WebFlux & Thymeleaf Starter
- **PDF Engines:** iText 7 Core (`8.0.5`) & iText 7 pdfHTML (`5.0.5`)
- **Build Tool:** Gradle (Groovy DSL)

---

## Architecture & Package Structure

```text
src/main/
├── java/com/example/pdf/
│   ├── PdfApplication.java                 # Spring Boot Main Entry Point
│   │
│   ├── styles/                             # Native PDF styling definitions
│   │   └── PdfTheme.java                   # Palette, margins, typography, standard font factories
│   │
│   ├── components/                         # Native composable layout building blocks
│   │   ├── PdfComponent.java               # Functional component interface
│   │   └── impl/
│   │       ├── HeaderComponent.java        # Title, metadata, dates, and accent divider
│   │       └── TableComponent.java         # Data table with header styles, zebra rows, alignments
│   │
│   ├── handlers/                           # Document handling layer
│   │   ├── DocumentHandler.java            # Generic strategy interface for native PDF handlers
│   │   ├── impl/
│   │   │   └── InvoiceDocumentHandler.java # Native layout handler implementation
│   │   └── html/
│   │       └── HtmlDocumentHandler.java    # Thymeleaf template renderer with DTO & CSS injection
│   │
│   ├── rendering/                          # Core PDF generation engines
│   │   ├── PdfGeneratorEngine.java         # Native iText 7 Core engine (Document/PdfWriter -> byte[])
│   │   └── html/
│   │       └── HtmlPdfEngine.java          # iText 7 pdfHTML engine (HtmlConverter -> byte[])
│   │
│   ├── dto/                                # Data Transfer Objects
│   │   ├── InvoiceRequestDto.java          # Customer, company, dates, totals, notes DTO
│   │   └── InvoiceItemDto.java             # Individual invoice line item record
│   │
│   └── controller/
│       └── PdfController.java              # Reactive WebFlux REST controller (Mono<ResponseEntity<byte[]>>)
│
└── resources/
    ├── application.properties              # Spring configuration
    └── templates/                          # Declarative HTML-to-PDF templates
        ├── styles/
        │   └── pdf-theme.css               # Print & PDF CSS stylesheet (@page A4, tables, typography)
        ├── fragments/
        │   └── header.html                 # Reusable Thymeleaf header fragment
        └── reports/
            └── invoice-report.html         # Full sample HTML invoice template
```

---

## Pipeline Comparison & Architectural Separation

| Aspect | Native Java Layout Engine | HTML-to-PDF Template Engine |
|---|---|---|
| **Primary Use Case** | Highly dynamic, algorithmic, or high-throughput rendering | Declarative, designer-friendly, rapid styling & responsive layouts |
| **Engine Component** | `rendering.PdfGeneratorEngine` | `rendering.html.HtmlPdfEngine` |
| **Handler Layer** | `handlers.DocumentHandler<T>` / `handlers.impl.*` | `handlers.html.HtmlDocumentHandler` |
| **Styling Location** | `styles.PdfTheme.java` (DeviceRgb, UnitValue, PdfFont) | `resources/templates/styles/pdf-theme.css` (@page, CSS3) |
| **Composition Unit** | `components.PdfComponent` (`HeaderComponent`, `TableComponent`) | Thymeleaf Fragments (`fragments/header.html`, `th:replace`) |
| **iText Module** | `com.itextpdf:itext7-core` (`kernel`, `layout`) | `com.itextpdf:html2pdf` (`HtmlConverter`) |

---

## API Endpoints

| Method | Endpoint | Pipeline | Description | Consumes | Produces |
|---|---|---|---|---|---|
| `POST` | `/api/pdf/invoice` | Native Java Layout | Generates an invoice PDF from JSON payload | `application/json` | `application/pdf` |
| `GET` | `/api/pdf/sample-invoice` | Native Java Layout | Generates a sample invoice PDF with mock data | N/A | `application/pdf` |
| `POST` | `/api/pdf/html` | HTML / Thymeleaf | Generates an invoice PDF via Thymeleaf & pdfHTML | `application/json` | `application/pdf` |
| `GET` | `/api/pdf/html/sample` | HTML / Thymeleaf | Generates a sample HTML-rendered invoice PDF | N/A | `application/pdf` |

---

## Key Design Patterns & Guidelines

1. **Separation of Concerns:**
   - Native layout logic is partitioned under `handlers.impl` and `rendering.PdfGeneratorEngine`.
   - HTML-to-PDF logic is isolated under `handlers.html.HtmlDocumentHandler` and `rendering.html.HtmlPdfEngine`.
   - Neither engine leaks details into the other, allowing independent maintenance and evolution.
2. **CSS Inlining for pdfHTML:**
   - `HtmlDocumentHandler` automatically reads `templates/styles/pdf-theme.css` from the classpath and injects it into `${cssContent}`.
   - Templates bind this inside `<style th:text="${cssContent}"></style>` within `<head>`, preventing raw CSS text from leaking into the PDF body.
3. **Thread-Safety & Stream Lifecycle:**
   - Native: `PdfDocument`, `Document`, and `ByteArrayOutputStream` instances are instantiated per request and closed via try-with-resources.
   - HTML: `HtmlConverter.convertToPdf(...)` streams directly into an isolated `ByteArrayOutputStream` per request.
4. **Reactive Non-Blocking Integration:**
   - Both engines execute synchronously and are wrapped in `Mono.fromCallable(...)` inside `PdfController`, ready for dispatching to dedicated schedulers (e.g. `Schedulers.boundedElastic()`) if offloading is required under heavy load.
