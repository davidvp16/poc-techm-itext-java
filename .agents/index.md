# Agent Workspace Index: poc-techm-itext-java

## Project Overview
Modular Java 25 & Spring Boot 4 WebFlux Proof of Concept (PoC) for individual iText 7 PDF generation.

- **Language / Runtime:** Java 25 (OpenJDK toolchain)
- **Framework:** Spring Boot 4 (`4.0.0-M1`) with Spring WebFlux
- **PDF Engine:** iText 7 Core (`8.0.5`)
- **Build Tool:** Gradle (Groovy DSL)

---

## Architecture & Package Structure

```text
src/main/java/com/example/pdf/
├── PdfApplication.java             # Spring Boot Main Entry Point
├── styles/
│   └── PdfTheme.java               # Centralized styling: palette, margins, typography, font factory
├── components/impl/
│   ├── PdfComponent.java           # Functional component interface for composable elements
│   ├── HeaderComponent.java        # Document title, subtitle, metadata block & accent divider
│   └── TableComponent.java         # Data table with header styles, alternating zebra rows, alignments
├── rendering/
│   ├── DocumentHandler.java        # Generic strategy interface for PDF payload rendering
│   └── PdfGeneratorEngine.java     # Synchronous iText generation engine outputting byte[]
├── dto/
│   ├── InvoiceRequestDto.java      # Customer, company, dates, totals, and line item DTO
│   └── InvoiceItemDto.java         # Individual invoice line item record
├── handlers/
│   └── InvoiceDocumentHandler.java # Concrete DocumentHandler<InvoiceRequestDto> implementation
└── controller/
    └── PdfController.java          # Reactive WebFlux REST controller (Mono<ResponseEntity<byte[]>>)
```

---

## API Endpoints

| Method | Endpoint | Description | Consumes | Produces |
|---|---|---|---|---|
| `POST` | `/api/pdf/invoice` | Generates an invoice PDF from JSON payload | `application/json` | `application/pdf` |
| `GET` | `/api/pdf/sample-invoice` | Generates a sample invoice PDF with mock data | N/A | `application/pdf` |

---

## Key Design Patterns & Guidelines
1. **Thread-Safety & Lifecycle:** iText `PdfDocument` and `Document` instances are created per-request inside `PdfGeneratorEngine` and cleanly closed via try-with-resources.
2. **Reactivity:** Spring WebFlux controller handles PDF creation synchronously via `Mono.fromCallable(...)`, preventing blocking of Netty event loops when scheduled appropriately.
3. **Theming:** All colors, standard font factories (Helvetica, Helvetica-Bold, Helvetica-Oblique), and spacing dimensions must come from `PdfTheme`.
4. **Composability:** Complex documents should be built by composing `PdfComponent` implementations.
