package com.assistant.docsummary.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @Value("${spring.ai.google.genai.chat.options.model:${app.gemini.model:gemini-2.5-flash}}")
    private String modelName;

    @Value("${spring.ai.google.genai.api-key:${app.gemini.api-key:}}")
    private String apiKey;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("modelName", modelName);
        model.addAttribute("isApiKeyConfigured", (apiKey != null && !apiKey.trim().isEmpty()));
        return "index";
    }
}
