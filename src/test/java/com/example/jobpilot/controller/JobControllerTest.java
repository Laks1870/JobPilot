package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.service.JobService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    JobService jobService;

    @Test
    void createReturns201WithLocation() throws Exception {
        JobDetailResponse res = new JobDetailResponse();
        res.setId(1L);
        res.setTitle("Backend Engineer");
        when(jobService.create(any(JobRequest.class))).thenReturn(res);

        mockMvc.perform(post("/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Backend Engineer\",\"company\":\"Google\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/jobs/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test void blankTitleReturns400() throws Exception {
        mockMvc.perform(post("/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"company\":\"Google\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("title")));
    }

    @Test void missingJobReturns404() throws Exception {
        when(jobService.getById(99L)).thenThrow(new JobNotFoundException(99L));

        mockMvc.perform(get("/jobs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Job not found: 99"));
    }
}
