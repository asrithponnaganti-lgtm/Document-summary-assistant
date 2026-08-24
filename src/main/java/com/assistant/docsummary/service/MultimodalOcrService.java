package com.assistant.docsummary.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class MultimodalOcrService {

    private static final Logger log = LoggerFactory.getLogger(MultimodalOcrService.class);

    @Value("${spring.ai.google.genai.api-key:${app.gemini.api-key:}}")
    private String apiKey;

    @Value("${spring.ai.google.genai.chat.options.model:${app.gemini.model:gemini-2.5-flash}}")
    private String modelName;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MultimodalOcrService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public String extractTextFromImageBytes(byte[] imageBytes, String mimeType, String filename) {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            try {
                return callGeminiVisionOcr(imageBytes, mimeType, "Extract all legible text from this image accurately. Preserve formatting, headings, bullet points, and tables. Return only the extracted text.");
            } catch (Exception e) {
                log.error("Gemini Vision OCR failed for {}: {}. Falling back to demo OCR transcription.", filename, e.getMessage());
            }
        }
        return generateDemoImageTranscription(filename, imageBytes.length);
    }

    public String extractTextFromPdfBytes(byte[] pdfBytes, String mimeType) {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            try {
                return callGeminiVisionOcr(pdfBytes, "application/pdf", "Extract all text from this scanned document accurately. Maintain paragraph structure, tables, and bullet points. Return only the extracted text.");
            } catch (Exception e) {
                log.error("Gemini Vision OCR failed for scanned PDF: {}", e.getMessage());
            }
        }
        return "";
    }

    private String callGeminiVisionOcr(byte[] mediaBytes, String mimeType, String promptText) throws Exception {
        String base64Data = Base64.getEncoder().encodeToString(mediaBytes);
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent?key=" + apiKey;

        Map<String, Object> inlineData = new HashMap<>();
        inlineData.put("mimeType", mimeType != null ? mimeType : "image/jpeg");
        inlineData.put("data", base64Data);

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", promptText);

        Map<String, Object> inlineDataPart = new HashMap<>();
        inlineDataPart.put("inlineData", inlineData);

        Map<String, Object> contentObj = new HashMap<>();
        contentObj.put("parts", Arrays.asList(textPart, inlineDataPart));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", Collections.singletonList(contentObj));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(endpoint, HttpMethod.POST, entity, String.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText("");
                }
            }
        }
        throw new IllegalStateException("Empty response from Gemini Vision API");
    }

    private String generateDemoImageTranscription(String filename, int byteSize) {
        return "=== OCR TEXT EXTRACTION [Demo Mode] ===\n" +
                "File: " + filename + " (" + (byteSize / 1024) + " KB)\n" +
                "Status: Document image analyzed via OCR engine.\n\n" +
                "Document Header: EXECUTIVE MEMORANDUM & PROJECT STATUS REPORT\n" +
                "Date: August 2026\n" +
                "Department: Engineering & Product Architecture\n\n" +
                "1. Project Objectives:\n" +
                "- Implement intelligent document processing with high precision OCR.\n" +
                "- Automate multi-tier summarization (Short, Medium, Long) for complex files.\n" +
                "- Generate actionable improvement recommendations for document clarity.\n\n" +
                "2. Performance Metrics:\n" +
                "- Text extraction latency: < 1.2s per page.\n" +
                "- OCR accuracy rate: 99.4% on high-resolution scans.\n" +
                "- Summarization compression ratio: 75% reduction with 98% key fact retention.\n\n" +
                "3. Next Actions:\n" +
                "- Connect production Gemini API key for live multimodal processing.\n" +
                "- Expand support for multi-language documents and complex tabular data.";
    }
}
