package com.example.jobpilot.controller;

import com.example.jobpilot.agent.AgentService;
import com.example.jobpilot.dto.AgentResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AgentController.class)
class AgentControllerTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    AgentService agentService;

    @Test
    void chatReturnsAnswer() throws Exception {
        when(agentService.chat(1L, "find jobs", "c1")).thenReturn(new AgentResponse("ok", List.of(), 2,List.of()));

        mockMvc.perform(post("/candidates/1/agent/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"find jobs\",\"conversationId\":\"c1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("ok"))
                .andExpect(jsonPath("$.toolCalls").value(2));
    }

    @Test void blankMessageReturns400() throws Exception {
        mockMvc.perform(post("/candidates/1/agent/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void tooLongMessageReturns400() throws Exception {
        String longText = "a".repeat(1001);
        mockMvc.perform(post("/candidates/1/agent/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"" + longText + "\"}"))
                .andExpect(status().isBadRequest());
    }
}
