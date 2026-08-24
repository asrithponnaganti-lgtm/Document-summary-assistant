package com.assistant.docsummary.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ImprovementSuggestion {
    private String category; // e.g., Clarity, Structure, Tone, Completeness, Actionability
    private String title;
    private String suggestion;
    private String rationale;
    private String severity; // HIGH, MEDIUM, LOW, INFO

    public ImprovementSuggestion() {}

    public ImprovementSuggestion(String category, String title, String suggestion, String rationale, String severity) {
        this.category = category;
        this.title = title;
        this.suggestion = suggestion;
        this.rationale = rationale;
        this.severity = severity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
