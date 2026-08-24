package com.assistant.docsummary;

import com.assistant.docsummary.service.DocumentParserService;
import com.assistant.docsummary.service.MultimodalOcrService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

public class DocumentParserServiceTest {

    private DocumentParserService parserService;
    private MultimodalOcrService ocrService;

    @BeforeEach
    void setUp() {
        ocrService = new MultimodalOcrService();
        parserService = new DocumentParserService(ocrService);
    }

    @Test
    void testWordCounting() {
        assertEquals(0, DocumentParserService.countWords(null));
        assertEquals(0, DocumentParserService.countWords("   "));
        assertEquals(5, DocumentParserService.countWords("Spring AI with Google Gemini"));
    }

    @Test
    void testPdfTextParsing() throws Exception {
        // Create an in-memory PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                cs.newLineAtOffset(100, 700);
                cs.showText("Document Summary Assistant Technical Test");
                cs.endText();
            }
            document.save(baos);
        }

        byte[] pdfBytes = baos.toByteArray();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test-document.pdf",
                "application/pdf",
                pdfBytes
        );

        assertTrue(parserService.isPdf(file));
        assertFalse(parserService.isImage(file));

        DocumentParserService.ParseResult result = parserService.parseDocument(file);
        assertNotNull(result);
        assertNotNull(result.getText());
        assertTrue(result.getText().contains("Document Summary Assistant Technical Test"));
        assertEquals(1, result.getMetadata().getPageCount());
        assertTrue(result.getMetadata().getWordCount() > 0);
    }

    @Test
    void testEmptyFileThrowsException() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0]
        );
        assertThrows(IllegalArgumentException.class, () -> parserService.parseDocument(emptyFile));
    }
}
