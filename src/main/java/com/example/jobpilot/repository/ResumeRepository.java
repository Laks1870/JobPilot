package com.example.jobpilot.repository;

import com.example.jobpilot.entities.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByCandidateIdAndActiveTrue(Long candidateId);
}