package com.example.jobpilot.controller;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.service.ResumeIntakeService;
import com.example.jobpilot.service.ResumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.io.InputStream;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeController.class)
class ResumeControllerTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean ResumeService resumeService;
    @MockitoBean
    ResumeIntakeService resumeIntakeService;
    @Test void uploadReturns201() throws Exception {
        ResumeResponse res = new ResumeResponse();
        res.setId(5L);
        res.setFileName("cv.pdf");
        when(resumeIntakeService.uploadAndParse(eq(1L), eq("cv.pdf"), any(InputStream.class))).thenReturn(res);

        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", "bytes".getBytes());

        mockMvc.perform(multipart("/candidates/1/resume").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test void nonPdfReturns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.txt", "text/plain", "bytes".getBytes());

        mockMvc.perform(multipart("/candidates/1/resume").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test void emptyFileReturns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[0]);

        mockMvc.perform(multipart("/candidates/1/resume").file(file))
                .andExpect(status().isBadRequest());
    }
}