package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.exception.ResumeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class ResumeIntakeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeIntakeService.class);

    private final ResumeService resumeService;
    private final ResumeParsingService parsingService;

    public ResumeIntakeService(ResumeService resumeService, ResumeParsingService parsingService) {
        this.resumeService = resumeService;
        this.parsingService = parsingService;
    }

    // Deliberately NOT @Transactional: upload() commits before the slow model call starts.
    public ResumeResponse uploadAndParse(Long candidateId, String fileName, InputStream content) {
        ResumeResponse uploaded = resumeService.upload(candidateId, fileName, content);
        try {
            return parsingService.parse(uploaded.getId());
        } catch (ResumeParseException e) {
            log.warn("Resume {} saved but not parsed: {}", uploaded.getId(), e.getMessage());
            return uploaded;        // skills stay empty; the client can retry parsing later
        }
    }
}