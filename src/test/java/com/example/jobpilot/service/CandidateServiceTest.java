package com.example.jobpilot.service;
import com.example.jobpilot.dto.CandidateRegisterRequest;
import com.example.jobpilot.dto.CandidateResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateEmailException;
import com.example.jobpilot.repository.CandidateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CandidateServiceTest {
    @Mock
    CandidateRepository candidateRepository;
    @InjectMocks
    CandidateService candidateService;

    @Test
    public void registerSavesAndReturnsResponse() {
        CandidateRegisterRequest req = new CandidateRegisterRequest();
        req.setEmail("laks@test.com");
        req.setName("Laks");

        when(candidateRepository.existsByEmail("laks@test.com")).thenReturn(false);
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> {
            Candidate c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CandidateResponse res = candidateService.register(req);

        assertEquals(1L, res.getId());
        assertEquals("Laks", res.getName());
        assertEquals("laks@test.com", res.getEmail());
    }
    @Test
    void registerRejectsDuplicateEmail() {
        CandidateRegisterRequest req = new CandidateRegisterRequest();
        req.setEmail("laks@test.com");
        req.setName("Laks");

        when(candidateRepository.existsByEmail("laks@test.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> candidateService.register(req));
        verify(candidateRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CandidateNotFoundException.class, () -> candidateService.getById(99L));
    }
}
