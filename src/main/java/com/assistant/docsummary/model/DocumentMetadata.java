package com.assistant.docsummary.model;

public class DocumentMetadata {
    private String fileName;
    private long fileSizeBytes;
    private String fileType;
    private int pageCount;
    private int wordCount;
    private int characterCount;
    private long processingTimeMs;
    private boolean ocrApplied;
    private String extractionMethod;

    public DocumentMetadata() {}

    public DocumentMetadata(String fileName, long fileSizeBytes, String fileType, int pageCount, int wordCount, int characterCount, long processingTimeMs, boolean ocrApplied, String extractionMethod) {
        this.fileName = fileName;
        this.fileSizeBytes = fileSizeBytes;
        this.fileType = fileType;
        this.pageCount = pageCount;
        this.wordCount = wordCount;
        this.characterCount = characterCount;
        this.processingTimeMs = processingTimeMs;
        this.ocrApplied = ocrApplied;
        this.extractionMethod = extractionMethod;
    }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }

    public int getWordCount() { return wordCount; }
    public void setWordCount(int wordCount) { this.wordCount = wordCount; }

    public int getCharacterCount() { return characterCount; }
    public void setCharacterCount(int characterCount) { this.characterCount = characterCount; }

    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; }

    public boolean isOcrApplied() { return ocrApplied; }
    public void setOcrApplied(boolean ocrApplied) { this.ocrApplied = ocrApplied; }

    public String getExtractionMethod() { return extractionMethod; }
    public void setExtractionMethod(String extractionMethod) { this.extractionMethod = extractionMethod; }
}
