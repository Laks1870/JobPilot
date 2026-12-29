package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;
import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.mapper.ResumeMapper;
import com.example.jobpilot.repository.ResumeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeParsingService {
    private static final Logger log = LoggerFactory.getLogger(ResumeParsingService.class);
    private static final int MAX_ATTEMPTS = 3;
    private final ResumeRepository resumeRepository;
    private final ResumeProfileParser extractor;
    public ResumeParsingService(ResumeRepository resumeRepository, ResumeProfileParser extractor) {
        this.resumeRepository = resumeRepository;
        this.extractor=extractor;
    }
    public ResumeResponse parse(Long resumeId){
        Resume resume =  resumeRepository.findById(resumeId).orElseThrow(()-> new ResumeNotFoundException(resumeId));
        for(int attempt = 0; attempt < MAX_ATTEMPTS; attempt++){
            try{
                ResumeProfile profile = extractor.extract(resume.getRawText());
                if(isValid(profile)){
                    log.info("Resume {} parsed on attempt {}", resumeId, attempt + 1);
                    resume.setSkills(String.join(", ", profile.skills()));
                    resume.setCgpa(profile.cgpa());
                    resume.setExperienceYears(profile.experienceYears());
                    resume.setEducation(profile.education());
                    resume.setProjects(profile.projects()==null ? null: String.join(";",profile.projects()));
                    return ResumeMapper.toResponse(resumeRepository.save(resume));
                }
                log.warn("Resume {} attempt {} returned an invalid profile", resumeId, attempt + 1);
            }catch (RuntimeException e){
                log.warn("Resume {} attempt {} failed: {}", resumeId, attempt + 1, e.getMessage());
                // extractor failed (bad JSON, timeout): retry
            }
        }
        throw new ResumeParseException("Could not parse resume after "+ MAX_ATTEMPTS + " attempts");
    }
    static boolean isValid(ResumeProfile p){
        if(p==null || p.skills()==null || p.skills().isEmpty()) return false;
        if (p.cgpa() != null && (p.cgpa() < 0 || p.cgpa() > 10)) return false;
        if (p.experienceYears() != null
                && (p.experienceYears() < 0 || p.experienceYears() > 60)) return false;
        return true;
    }
}
