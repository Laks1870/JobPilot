package com.example.jobpilot.service;

import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.repository.JobRepository;
import com.example.jobpilot.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class MatchService {
    private ResumeRepository resumeRepository;
    private JobRepository jobRepository;
    private final SkillExtractor skillExtractor;
    public MatchService(ResumeRepository resumeRepository, JobRepository jobRepository, SkillExtractor skillExtractor) {
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
        this.skillExtractor = skillExtractor;
    }
    @Transactional(readOnly = true)
    public MatchResponse match(Long candidateId, Long jobId) {
        Resume resume = resumeRepository.findByCandidateIdAndActiveTrue(candidateId)
                .stream().findFirst()
                .orElseThrow(() -> new ResumeNotFoundException(candidateId));
        Job job=jobRepository.findById(jobId).orElseThrow(()-> new JobNotFoundException(jobId));
        String resumeSkills = String.join(", ", skillExtractor.extract(resume.getSkills()));
        MatchResponse res = compare(resumeSkills, job.getSkills());
        res.setJobId(jobId);
        return res;
    }
    static MatchResponse compare(String resumeSkills, String jobSkills) {
        HashSet<String> have =parse(resumeSkills);
        HashSet<String>need=parse(jobSkills);

        List<String>matched=new ArrayList<>();
        List<String>missing=new ArrayList<>();
        for(String skill:need) {
            if (have.contains(skill)) {
                matched.add(skill);
            }else{
                missing.add(skill);
            }
        }
        int score=need.isEmpty() ? 0:Math.round(100f * matched.size()/need.size());
        MatchResponse matchResponse=new MatchResponse();
        matchResponse.setScore(score);
        matchResponse.setMatchedSkills(matched);
        matchResponse.setMissingSkills(missing);
        return matchResponse;
    }
    private static HashSet<String> parse(String skills) {
        HashSet<String> set=new LinkedHashSet<>();
        if(skills==null){
            return set;
        }
        for(String s:skills.split(",")){
            String t=s.trim().toLowerCase();
            if(!t.isEmpty()){
                set.add(t);
            }
        }
        return set;
    }
}
