package com.example.jobpilot.service;

import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.repository.JobRepository;
import com.example.jobpilot.repository.ResumeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MatchServiceTest {

    @Mock
    ResumeRepository resumeRepository;
    @Mock
    JobRepository jobRepository;
    @InjectMocks
    MatchService matchService;
    @Spy
    SkillExtractor skillExtractor = new SkillExtractor(List.of("Java", "SQL", "Kafka", "Spring Boot|springboot"));
    @Test
    void fullMatchScores100() {
        assertEquals(100, MatchService.compare("Java, Spring", "java,spring").getScore());
    }
    @Test void partialMatchScores50() {
        MatchResponse r = MatchService.compare("Java, SQL", "Java, SQL, Kafka, Redis");
        assertEquals(50, r.getScore());
        assertEquals(List.of("kafka", "redis"), r.getMissingSkills());
    }
    @Test void nullJobSkillsScoresZero() {
        assertEquals(0, MatchService.compare("Java", null).getScore());
    }

    @Test
    void matchThrowsWhenNoActiveResume() {
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of());

        assertThrows(ResumeNotFoundException.class, () -> matchService.match(1L, 7L));
    }

    @Test
    void matchThrowsWhenJobMissing() {
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of(new Resume()));
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> matchService.match(1L, 99L));
    }

    @Test
    void matchReturnsScoreAndJobId() {
        Resume resume = new Resume();
        resume.setSkills("Java, SQL");
        Job job = new Job();
        job.setId(7L);
        job.setSkills("Java, Kafka");

        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of(resume));
        when(jobRepository.findById(7L)).thenReturn(Optional.of(job));

        MatchResponse res = matchService.match(1L, 7L);

        assertEquals(7L, (long) res.getJobId());
        assertEquals(50, res.getScore());
        assertEquals(List.of("java"), res.getMatchedSkills());
    }
    @Test void resumeAliasMatchesCanonicalJobSkill() {
        Resume resume = new Resume();
        resume.setSkills("springboot, Java");
        Job job = new Job();
        job.setId(7L);
        job.setSkills("Spring Boot, Kafka");
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of(resume));
        when(jobRepository.findById(7L)).thenReturn(Optional.of(job));

        MatchResponse res = matchService.match(1L, 7L);

        assertEquals(List.of("spring boot"), res.getMatchedSkills());
        assertEquals(50, res.getScore());
    }
}

