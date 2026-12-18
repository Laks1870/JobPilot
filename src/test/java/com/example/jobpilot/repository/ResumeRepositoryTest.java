package com.example.jobpilot.repository;

import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.entities.Resume;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ResumeRepositoryTest {
    @Autowired
    ResumeRepository resumeRepository;
    @Autowired
CandidateRepository candidateRepository;

@Test
public void savesResumeLinkedToCandidate(){
    Candidate candidate = new Candidate();
    candidate.setEmail("xlakshayx.army@gmail.com");
    candidate.setName("Lakshya Pratap Singh");
    candidateRepository.save(candidate);

    Resume resume = new Resume();
    resume.setCandidate(candidate);
    resume.setCgpa(8.5);
    resume.setSkills("Java, Spring Boot, SQL");
    resumeRepository.save(resume);

    Resume found =resumeRepository.findById(resume.getId()).orElseThrow();

    assertNotNull(found.getId());
    assertEquals("Java, Spring Boot, SQL",found.getSkills());
    assertEquals(candidate.getId(), found.getCandidate().getId());
}
}
