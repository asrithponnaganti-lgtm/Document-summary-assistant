package com.assistant.docsummary.service;

import com.assistant.docsummary.model.DocumentMetadata;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class DocumentParserService {

    private static final Logger log = LoggerFactory.getLogger(DocumentParserService.class);

    private static final Set<String> SUPPORTED_PDF_TYPES = new HashSet<>(Arrays.asList(
            "application/pdf"
    ));

    private static final Set<String> SUPPORTED_IMAGE_TYPES = new HashSet<>(Arrays.asList(
            "image/png", "image/jpeg", "image/jpg", "image/webp", "image/bmp", "image/tiff"
    ));

    private final MultimodalOcrService ocrService;

    public DocumentParserService(MultimodalOcrService ocrService) {
        this.ocrService = ocrService;
    }

    public static class ParseResult {
        private final String text;
        private final DocumentMetadata metadata;

        public ParseResult(String text, DocumentMetadata metadata) {
            this.text = text;
            this.metadata = metadata;
        }

        public String getText() { return text; }
        public DocumentMetadata getMetadata() { return metadata; }
    }

    public boolean isPdf(MultipartFile file) {
        String contentType = file.getContentType();
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        return (contentType != null && SUPPORTED_PDF_TYPES.contains(contentType.toLowerCase()))
                || name.endsWith(".pdf");
    }

    public boolean isImage(MultipartFile file) {
        String contentType = file.getContentType();
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        return (contentType != null && SUPPORTED_IMAGE_TYPES.contains(contentType.toLowerCase()))
                || name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")
                || name.endsWith(".webp") || name.endsWith(".bmp") || name.endsWith(".tiff");
    }

    public ParseResult parseDocument(MultipartFile file) throws IOException {
        long startTime = System.currentTimeMillis();
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "uploaded-document";
        long size = file.getSize();

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }

        if (isPdf(file)) {
            return parsePdf(file, originalFilename, size, startTime);
        } else if (isImage(file)) {
            return parseImageWithOcr(file, originalFilename, size, startTime);
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + file.getContentType() + ". Supported formats: PDF, PNG, JPG, JPEG, WEBP, BMP.");
        }
    }

    private ParseResult parsePdf(MultipartFile file, String filename, long size, long startTime) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

            int pageCount = document.getNumberOfPages();
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true); // Maintain visual text layout and columns
            stripper.setLineSeparator("\n");
            
            String extractedText = stripper.getText(document);
            if (extractedText != null) {
                extractedText = extractedText.trim();
            } else {
                extractedText = "";
            }

            int wordCount = countWords(extractedText);
            int charCount = extractedText.length();

            // If PDF has very few characters relative to page count (e.g. scanned PDF), trigger Gemini OCR
            boolean isScannedPdf = (wordCount < 15 * pageCount && pageCount > 0);
            boolean ocrApplied = false;
            String extractionMethod = "PDFBox Text Extraction";

            if (isScannedPdf) {
                log.info("PDF appears to be scanned or image-based ({} words in {} pages). Invoking Multimodal OCR...", wordCount, pageCount);
                try {
                    String ocrText = ocrService.extractTextFromPdfBytes(file.getBytes(), file.getContentType());
                    if (ocrText != null && ocrText.trim().length() > extractedText.length()) {
                        extractedText = ocrText.trim();
                        wordCount = countWords(extractedText);
                        charCount = extractedText.length();
                        ocrApplied = true;
                        extractionMethod = "PDFBox + Gemini Multimodal OCR Fallback";
                    }
                } catch (Exception e) {
                    log.warn("OCR fallback for scanned PDF failed, proceeding with extracted text: {}", e.getMessage());
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            DocumentMetadata metadata = new DocumentMetadata(
                    filename, size, "application/pdf", pageCount, wordCount, charCount, duration, ocrApplied, extractionMethod
            );

            return new ParseResult(extractedText, metadata);
        }
    }

    private ParseResult parseImageWithOcr(MultipartFile file, String filename, long size, long startTime) throws IOException {
        log.info("Processing image file using OCR: {}", filename);
        byte[] imageBytes = file.getBytes();
        String contentType = file.getContentType() != null ? file.getContentType() : "image/jpeg";

        String extractedText = ocrService.extractTextFromImageBytes(imageBytes, contentType, filename);
        int wordCount = countWords(extractedText);
        int charCount = extractedText.length();
        long duration = System.currentTimeMillis() - startTime;

        DocumentMetadata metadata = new DocumentMetadata(
                filename, size, contentType, 1, wordCount, charCount, duration, true, "Gemini Multimodal OCR"
        );

        return new ParseResult(extractedText, metadata);
    }

    public static int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }
}
