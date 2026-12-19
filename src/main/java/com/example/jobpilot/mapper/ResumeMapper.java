package com.example.jobpilot.mapper;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Resume;

public class ResumeMapper {
    private ResumeMapper() {}

    public static ResumeResponse toResponse(Resume resume) {
        ResumeResponse res = new ResumeResponse();
        res.setId(resume.getId());
        res.setSkills(resume.getSkills());
        res.setCgpa(resume.getCgpa());
        res.setProjects(resume.getProjects());
        res.setEducation(resume.getEducation());
        res.setExperienceYears(resume.getExperienceYears());
        res.setFileName(resume.getFileName());
        res.setUploadedAt(resume.getUploadedAt());
        // rawText is deliberately not copied: it is large and private
        return res;
    }
}
