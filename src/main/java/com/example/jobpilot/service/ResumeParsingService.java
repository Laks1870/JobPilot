package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;
import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.mapper.ResumeMapper;
import com.example.jobpilot.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeParsingService {
    private static final int MAX_ATTEMPTS = 3;
    private final ResumeRepository resumeRepository;
    private final ResumeProfileParser extractor;
    public ResumeParsingService(ResumeRepository resumeRepository, ResumeProfileParser extractor) {
        this.resumeRepository = resumeRepository;
        this.extractor=extractor;
    }
    @Transactional
    public ResumeResponse parse(Long resumeId){
        Resume resume =  resumeRepository.findById(resumeId).orElseThrow(()-> new ResumeNotFoundException(resumeId));
        for(int attempts = 0; attempts < MAX_ATTEMPTS; attempts++){
            try{
                ResumeProfile profile = extractor.extract(resume.getRawText());
                if(isValid(profile)){
                    resume.setSkills(String.join(", ", profile.skills()));
                    resume.setCgpa(profile.cgpa());
                    resume.setExperienceYears(profile.experienceYears());
                    resume.setEducation(profile.education());
                    resume.setProjects(profile.projects()==null ? null: String.join(";",profile.projects()));
                    return ResumeMapper.toResponse(resumeRepository.save(resume));
                }
            }catch (RuntimeException e){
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
