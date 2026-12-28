package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateSavedJobException;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.service.SavedJobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SavedJobController.class)
class SavedJobControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean SavedJobService savedJobService;

    private JobSummaryResponse job() {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setId(7L);
        j.setTitle("Backend Engineer");
        j.setCompany("Google");
        return j;
    }

    @Test
    void saveReturns201WithJobSummary() throws Exception {
        when(savedJobService.save(1L, 7L)).thenReturn(job());

        mockMvc.perform(post("/candidates/1/saved-jobs/7"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("Backend Engineer"));
    }

    @Test
    void savingTheSameJobTwiceReturns409() throws Exception {
        when(savedJobService.save(1L, 7L)).thenThrow(new DuplicateSavedJobException(1L, 7L));

        mockMvc.perform(post("/candidates/1/saved-jobs/7"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Candidate 1 already saved job 7"));
    }

    @Test
    void savingUnknownJobReturns404() throws Exception {
        when(savedJobService.save(1L, 99L)).thenThrow(new JobNotFoundException(99L));

        mockMvc.perform(post("/candidates/1/saved-jobs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Job not found: 99"));
    }

    @Test
    void listReturnsSavedJobs() throws Exception {
        when(savedJobService.list(1L)).thenReturn(List.of(job()));

        mockMvc.perform(get("/candidates/1/saved-jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].company").value("Google"));
    }

    @Test
    void listForUnknownCandidateReturns404() throws Exception {
        when(savedJobService.list(99L)).thenThrow(new CandidateNotFoundException(99L));

        mockMvc.perform(get("/candidates/99/saved-jobs"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/candidates/1/saved-jobs/7"))
                .andExpect(status().isNoContent());

        verify(savedJobService).remove(1L, 7L);
    }

    @Test
    void deletingAJobThatIsNotSavedReturns404() throws Exception {
        // remove() returns void, so the stubbing starts with doThrow instead of when(...)
        doThrow(new JobNotFoundException(7L)).when(savedJobService).remove(1L, 7L);

        mockMvc.perform(delete("/candidates/1/saved-jobs/7"))
                .andExpect(status().isNotFound());
    }
}
