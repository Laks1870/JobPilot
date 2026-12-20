package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;
import org.springframework.stereotype.Component;

@Component
class StubResumeProfileExtractor implements ResumeProfileParser {
    @Override
    public ResumeProfile extract(String rawText) {
        throw new UnsupportedOperationException("LLM extractor not wired yet");
    }
}