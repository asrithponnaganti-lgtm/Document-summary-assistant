# Document Summary Assistant

A document processing web application built with Spring Boot 3, Spring AI, and the Google Gemini API (gemini-2.5-flash). It accepts PDF documents and scanned images, extracts text using Apache PDFBox and Multimodal OCR, generates customizable summaries (Short, Medium, Long), extracts key takeaways, and provides actionable suggestions to improve document quality.

---

## Technical Approach (Deliverable 3 - 200 Words Max)

I designed the Document Summary Assistant around a two-stage pipeline: extraction and contextual analysis. 

When a user submits a document, the backend identifies the format and selects the parsing path. Standard digital PDFs are processed using Apache PDFBox with position-aware text extraction (`sortByPosition = true`) to preserve reading order, headings, and column layout. If a PDF contains minimal text or the input is an image (PNG, JPG, WEBP), the system routes the file to Google Gemini's multimodal vision endpoint to perform optical character recognition (OCR), handling handwritten notes and scanned layouts.

Once text is normalized, the Spring AI service sends the content to Gemini along with user preferences (summary length: Short, Medium, or Long; and focus style: Executive, Technical, or Action-Oriented). The prompt enforces structured JSON output containing the formatted summary, bulleted key points, and categorized improvement suggestions (Clarity, Structure, Tone, Completeness) with severity tags and rationales.

The web interface is built with responsive HTML and Tailwind CSS, featuring drag-and-drop file upload, real-time stage tracking, tabbed inspection views, and Markdown/JSON export options. Centralized error handling and unit tests ensure stability across edge cases.

---

## Key Features

1. **Document Upload and File Support**
   - Supports digital PDF documents and common image formats (PNG, JPG, JPEG, WEBP, BMP, TIFF).
   - Drag-and-drop interface with live preview, file validation, and file removal.
   - Built-in sample documents (Technical Specification, Executive Memo, Scanned Document) for quick verification.

2. **Text Extraction and OCR Pipeline**
   - **PDF Parsing:** Apache PDFBox with position sorting to maintain document hierarchy.
   - **Multimodal OCR:** Gemini Multimodal Vision API to extract text from images and scanned documents.
   - Automatic fallback detection for scanned PDFs with low text density.

3. **Configurable Summaries**
   - **Short:** Concise overview (approx. 150 words) focused on core outcomes.
   - **Medium:** Balanced structure (approx. 350 words) covering context, findings, and conclusions.
   - **Long:** Detailed breakdown (approx. 800 words) with in-depth analysis and nuances.
   - **Focus Styles:** General Overview, Executive Summary, Technical Analysis, and Action Items.
   - Optional custom instructions field for specific user prompts.

4. **Key Points and Insights**
   - Extracts vital facts, numerical metrics, dates, and decisions into concise bullet points.

5. **Document Improvement Suggestions**
   - Analyzes content structure and highlights constructive suggestions grouped by category (Clarity, Structure, Tone, Actionability) with severity tags (High, Medium, Low) and explanatory rationales.

6. **User Interface and Experience**
   - Clean, responsive dashboard designed for desktop and mobile viewports.
   - Step-by-step progress tracking (Upload -> Text Extraction/OCR -> Gemini Analysis -> Complete).
   - Tabbed view: Summary, Key Points, Improvement Suggestions, and Raw Extracted Text.
   - Export tools: Copy to clipboard, Download as Markdown (.md), Download as JSON (.json), and Print layout.
   - In-browser session history drawer to revisit recent documents.

7. **Production and Deployment Setup**
   - Multi-stage Dockerfile and docker-compose.yml configuration.
   - Platform-as-a-Service support (Procfile and system.properties) for Render, Railway, or Heroku.
   - Health check endpoint at `/api/documents/health`.

---

## System Architecture

```
[ Web Browser ]
      |  (Multipart Form: PDF or Image)
      v
[ DocumentApiController / WebController ]
      |
      v
[ DocumentParserService ]
   |-- Digital PDF -------> [ Apache PDFBox (Sort By Position) ] ---+
   +-- Scanned / Image ---> [ Gemini Multimodal Vision OCR ] -------+
                                                                    |
                                                                    v
                                                          [ Normalized Text ]
                                                                    |
                                                                    v
                                                          [ GeminiAiService ]
                                                                    |
                                                          (Gemini 2.5 Flash API)
                                                                    |
                                                                    v
                                                       [ Structured JSON Output ]
                                                                    |
                                               +--------------------+--------------------+
                                               v                    v                    v
                                        [ Summary View ]    [ Key Highlights ]    [ Suggestions ]
```

---

## Local Setup Instructions

### Prerequisites
- Java 17, 21, or 25 (JDK)
- Maven 3.8+ (or use the standalone Maven in tools)
- Google Gemini API Key (available from Google AI Studio)

### 1. Configure Environment
Set your API key as an environment variable:
```bash
export GEMINI_API_KEY="your_api_key_here"
```
*(If no API key is provided, the application operates in demo mode, returning structured mock data so UI and parsing workflows can be tested offline).*

### 2. Build and Run
```bash
mvn clean spring-boot:run
```

Access the application in your browser:
```
http://localhost:8080
```

---

## Docker Deployment

### Run with Docker Compose
```bash
export GEMINI_API_KEY="your_api_key_here"
docker-compose up --build
```
The application will be accessible at `http://localhost:8080`.

### Standalone Docker Container
```bash
docker build -t document-summary-assistant .
docker run -p 8080:8080 -e GEMINI_API_KEY="your_api_key_here" document-summary-assistant
```

---

## Cloud Deployment (Render, Railway, Heroku)

1. Push this repository to GitHub.
2. In Render or Railway:
   - Create a new Web Service connected to your repository.
   - Select the Java or Docker runtime.
   - Add the environment variable: `GEMINI_API_KEY`.
   - Set the build command: `mvn clean package -DskipTests`
   - Set the start command: `java -jar target/document-summary-assistant-1.0.0.jar`

---

## REST API Reference

### 1. Summarize Document
- **Endpoint:** `POST /api/documents/summarize`
- **Content-Type:** `multipart/form-data`
- **Parameters:**
  - `file` (required): File to upload (PDF, PNG, JPG, JPEG, WEBP)
  - `length` (optional): `SHORT` | `MEDIUM` | `LONG` (default: `MEDIUM`)
  - `focus` (optional): `General Overview` | `Executive Summary` | `Technical Analysis` | `Action Items & Decisions`
  - `customInstructions` (optional): Free-form prompt guidance

**Example cURL Request:**
```bash
curl -X POST http://localhost:8080/api/documents/summarize \
  -F "file=@sample_document.pdf" \
  -F "length=SHORT" \
  -F "focus=Executive Summary"
```

**Example JSON Response:**
```json
{
  "success": true,
  "message": "Document summarized and analyzed successfully.",
  "summaryMarkdown": "### Executive Summary\n\n...",
  "summaryLength": "SHORT",
  "focusArea": "Executive Summary",
  "keyPoints": [
    "Target throughput is specified at 50,000 requests per second.",
    "OCR response latency averaged 1.2 seconds across test benchmarks."
  ],
  "improvementSuggestions": [
    {
      "category": "Structure",
      "title": "Add Executive Summary Block",
      "suggestion": "Include a brief summary block at the beginning of the document.",
      "rationale": "Improves clarity for non-technical stakeholders.",
      "severity": "MEDIUM"
    }
  ],
  "extractedText": "...",
  "metadata": {
    "fileName": "sample_document.pdf",
    "fileSizeBytes": 524288,
    "fileType": "application/pdf",
    "pageCount": 3,
    "wordCount": 890,
    "characterCount": 5800,
    "processingTimeMs": 950,
    "ocrApplied": false,
    "extractionMethod": "PDFBox Text Extraction"
  }
}
```

### 2. Extract Text Only
- **Endpoint:** `POST /api/documents/extract-text`
- **Content-Type:** `multipart/form-data`
- **Parameters:** `file` (required)

### 3. Health Check
- **Endpoint:** `GET /api/documents/health`
- Returns application status, active AI model, and API key configuration flag.

---

## Testing

Run the automated test suite using Maven:
```bash
mvn test
```

Test coverage includes:
- PDF layout extraction and word count calculations in `DocumentParserServiceTest`.
- MVC controller routing and health status responses in `DocumentApiControllerTest`.
- File validation, empty document rejection, and error response formatting.
