package com.example.jobpilot.controller;

import com.example.jobpilot.dto.CandidateRegisterRequest;
import com.example.jobpilot.dto.CandidateResponse;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateEmailException;
import com.example.jobpilot.service.CandidateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean CandidateService candidateService;

    private static final String VALID_BODY = "{\"name\":\"Laks\",\"email\":\"laks@test.com\"}";

    private CandidateResponse response() {
        CandidateResponse res = new CandidateResponse();
        res.setId(1L);
        res.setName("Laks");
        res.setEmail("laks@test.com");
        return res;
    }

    @Test
    void registerReturns201WithLocation() throws Exception {
        when(candidateService.register(any(CandidateRegisterRequest.class))).thenReturn(response());

        mockMvc.perform(post("/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/candidates/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("laks@test.com"));
    }

    @Test
    void registerWithInvalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laks\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("email")));

        verifyNoInteractions(candidateService);     // validation failed before the service was called
    }

    @Test
    void registerWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"laks@test.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    void registerDuplicateEmailReturns409() throws Exception {
        when(candidateService.register(any(CandidateRegisterRequest.class)))
                .thenThrow(new DuplicateEmailException("laks@test.com"));

        mockMvc.perform(post("/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already registered: laks@test.com"));
    }

    @Test
    void getReturnsCandidate() throws Exception {
        when(candidateService.getById(1L)).thenReturn(response());

        mockMvc.perform(get("/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laks"));
    }

    @Test
    void getMissingCandidateReturns404() throws Exception {
        when(candidateService.getById(99L)).thenThrow(new CandidateNotFoundException(99L));

        mockMvc.perform(get("/candidates/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Candidate not found: 99"));
    }
}