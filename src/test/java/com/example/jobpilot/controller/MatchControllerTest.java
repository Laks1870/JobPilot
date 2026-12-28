package com.example.jobpilot.controller;

import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchController.class)
class MatchControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean MatchService matchService;

    @Test
    void returnsScoreAndSkills() throws Exception {
        MatchResponse res = new MatchResponse();
        res.setJobId(7L);
        res.setScore(50);
        res.setMatchedSkills(List.of("java"));
        res.setMissingSkills(List.of("kafka"));
        when(matchService.match(1L, 7L)).thenReturn(res);

        mockMvc.perform(get("/candidates/1/match/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value(7))
                .andExpect(jsonPath("$.score").value(50))
                .andExpect(jsonPath("$.matchedSkills[0]").value("java"))
                .andExpect(jsonPath("$.missingSkills[0]").value("kafka"));
    }

    @Test
    void unknownJobReturns404() throws Exception {
        when(matchService.match(1L, 99L)).thenThrow(new JobNotFoundException(99L));

        mockMvc.perform(get("/candidates/1/match/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Job not found: 99"));
    }

    @Test
    void candidateWithoutResumeReturns404() throws Exception {
        when(matchService.match(1L, 7L)).thenThrow(new ResumeNotFoundException(1L));

        mockMvc.perform(get("/candidates/1/match/7"))
                .andExpect(status().isNotFound());
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mockMvc.perform(get("/candidates/abc/match/7"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(matchService);
    }
}
