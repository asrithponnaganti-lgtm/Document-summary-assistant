package com.assistant.docsummary.controller;

import com.assistant.docsummary.model.DocumentMetadata;
import com.assistant.docsummary.model.SummaryLength;
import com.assistant.docsummary.model.SummaryResponse;
import com.assistant.docsummary.service.DocumentParserService;
import com.assistant.docsummary.service.ExportService;
import com.assistant.docsummary.service.GeminiAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentApiController {

    private static final Logger log = LoggerFactory.getLogger(DocumentApiController.class);

    private final DocumentParserService parserService;
    private final GeminiAiService geminiAiService;
    private final ExportService exportService;

    @Value("${spring.ai.google.genai.chat.options.model:${app.gemini.model:gemini-2.5-flash}}")
    private String modelName;

    @Value("${spring.ai.google.genai.api-key:${app.gemini.api-key:}}")
    private String apiKey;

    public DocumentApiController(DocumentParserService parserService, GeminiAiService geminiAiService, ExportService exportService) {
        this.parserService = parserService;
        this.geminiAiService = geminiAiService;
        this.exportService = exportService;
    }

    @PostMapping(value = "/summarize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SummaryResponse> summarizeDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "length", defaultValue = "MEDIUM") String lengthStr,
            @RequestParam(value = "focus", defaultValue = "General Overview") String focusArea,
            @RequestParam(value = "customInstructions", required = false) String customInstructions
    ) throws IOException {
        log.info("Received request to summarize document: {} (size: {} bytes, length: {}, focus: {})",
                file.getOriginalFilename(), file.getSize(), lengthStr, focusArea);

        SummaryLength length = SummaryLength.fromString(lengthStr);
        DocumentParserService.ParseResult parseResult = parserService.parseDocument(file);

        SummaryResponse response = geminiAiService.generateSummaryAndAnalysis(
                parseResult.getText(),
                length,
                focusArea,
                customInstructions,
                parseResult.getMetadata()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/extract-text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentParserService.ParseResult> extractTextOnly(@RequestParam("file") MultipartFile file) throws IOException {
        log.info("Extracting text only from document: {}", file.getOriginalFilename());
        DocumentParserService.ParseResult result = parserService.parseDocument(file);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealthStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "Document Summary Assistant");
        status.put("engine", "Spring AI + Google Gemini");
        status.put("model", modelName);
        status.put("apiKeyConfigured", (apiKey != null && !apiKey.trim().isEmpty()));
        status.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(status);
    }

    @PostMapping("/export/markdown")
    public ResponseEntity<ByteArrayResource> exportMarkdown(@RequestBody SummaryResponse summaryResponse) {
        String markdown = exportService.exportAsMarkdown(summaryResponse);
        byte[] data = markdown.getBytes(StandardCharsets.UTF_8);
        ByteArrayResource resource = new ByteArrayResource(data);

        String filename = "summary-report-" + System.currentTimeMillis() + ".md";
        if (summaryResponse.getMetadata() != null && summaryResponse.getMetadata().getFileName() != null) {
            String base = summaryResponse.getMetadata().getFileName().replaceAll("[^a-zA-Z0-9.-]", "_");
            filename = "summary-" + base + ".md";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.TEXT_MARKDOWN)
                .contentLength(data.length)
                .body(resource);
    }

    @PostMapping("/export/json")
    public ResponseEntity<ByteArrayResource> exportJson(@RequestBody SummaryResponse summaryResponse) {
        String json = exportService.exportAsJson(summaryResponse);
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteArrayResource resource = new ByteArrayResource(data);

        String filename = "summary-analysis-" + System.currentTimeMillis() + ".json";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_JSON)
                .contentLength(data.length)
                .body(resource);
    }
}
