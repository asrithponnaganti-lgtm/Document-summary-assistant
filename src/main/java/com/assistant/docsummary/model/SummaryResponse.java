package com.assistant.docsummary.model;

import java.util.List;

public class SummaryResponse {
    private boolean success;
    private String message;
    private String summaryMarkdown;
    private SummaryLength summaryLength;
    private String focusArea;
    private List<String> keyPoints;
    private List<ImprovementSuggestion> improvementSuggestions;
    private String extractedText;
    private DocumentMetadata metadata;

    public SummaryResponse() {}

    public static SummaryResponse error(String message) {
        SummaryResponse response = new SummaryResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSummaryMarkdown() { return summaryMarkdown; }
    public void setSummaryMarkdown(String summaryMarkdown) { this.summaryMarkdown = summaryMarkdown; }

    public SummaryLength getSummaryLength() { return summaryLength; }
    public void setSummaryLength(SummaryLength summaryLength) { this.summaryLength = summaryLength; }

    public String getFocusArea() { return focusArea; }
    public void setFocusArea(String focusArea) { this.focusArea = focusArea; }

    public List<String> getKeyPoints() { return keyPoints; }
    public void setKeyPoints(List<String> keyPoints) { this.keyPoints = keyPoints; }

    public List<ImprovementSuggestion> getImprovementSuggestions() { return improvementSuggestions; }
    public void setImprovementSuggestions(List<ImprovementSuggestion> improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; }

    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }

    public DocumentMetadata getMetadata() { return metadata; }
    public void setMetadata(DocumentMetadata metadata) { this.metadata = metadata; }
}
