package com.example.jobpilot.dto;

import java.util.List;

public record ResumeProfile(
        String name,
        List<String> skills,
        Double cgpa,
        Integer experienceYears,
        String education,
        List<String> projects) {

}
