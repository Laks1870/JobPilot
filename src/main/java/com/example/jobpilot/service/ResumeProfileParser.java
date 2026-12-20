package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;

public interface ResumeProfileParser {
    ResumeProfile extract(String rawText);
}
