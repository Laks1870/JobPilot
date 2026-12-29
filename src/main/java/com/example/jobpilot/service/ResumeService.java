package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.mapper.ResumeMapper;
import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.repository.ResumeRepository;
import com.example.jobpilot.util.TextExtractor;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final CandidateRepository candidateRepository;
    private final TextExtractor textExtractor;

    public ResumeService(ResumeRepository resumeRepository,
                         CandidateRepository candidateRepository,
                         TextExtractor textExtractor) {
        this.resumeRepository = resumeRepository;
        this.candidateRepository = candidateRepository;
        this.textExtractor = textExtractor;
    }

    @Transactional
    public ResumeResponse upload(Long candidateId, String fileName, InputStream content) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new CandidateNotFoundException(candidateId));

        String text;
        try {
            text = textExtractor.extract(content);
        } catch (IOException | TikaException | SAXException e) {
            throw new ResumeParseException("Could not read resume", e);
        }
        if (text == null || text.isBlank()) {
            throw new ResumeParseException("Resume has no readable text");
        }

        for (Resume old : resumeRepository.findByCandidateIdAndActiveTrue(candidateId)) {
            old.setActive(false);
        }

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setFileName(fileName);
        resume.setRawText(text);
        resume.setActive(true);

        return ResumeMapper.toResponse(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public ResumeResponse getLatest(Long candidateId) {
        return resumeRepository.findByCandidateIdAndActiveTrue(candidateId).stream()
                .findFirst()
                .map(ResumeMapper::toResponse)
                .orElseThrow(() -> new ResumeNotFoundException(candidateId));
    }
}