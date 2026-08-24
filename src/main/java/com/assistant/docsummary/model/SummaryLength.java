package com.assistant.docsummary.model;

public enum SummaryLength {
    SHORT("Short", "Concise 2-3 paragraph executive summary or quick TL;DR (approx 100-150 words).", 150),
    MEDIUM("Medium", "Balanced, structured summary covering main topics, context, and key outcomes (approx 250-400 words).", 400),
    LONG("Long", "Comprehensive, in-depth analytical summary covering detailed sections, nuances, data points, and implications (approx 600-900 words).", 900);

    private final String displayName;
    private final String description;
    private final int targetWordCount;

    SummaryLength(String displayName, String description, int targetWordCount) {
        this.displayName = displayName;
        this.description = description;
        this.targetWordCount = targetWordCount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getTargetWordCount() {
        return targetWordCount;
    }

    public static SummaryLength fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return MEDIUM;
        }
        for (SummaryLength length : values()) {
            if (length.name().equalsIgnoreCase(value.trim()) || length.displayName.equalsIgnoreCase(value.trim())) {
                return length;
            }
        }
        return MEDIUM;
    }
}
