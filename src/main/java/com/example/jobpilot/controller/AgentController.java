package com.example.jobpilot.controller;

import com.example.jobpilot.agent.AgentService;
import com.example.jobpilot.dto.AgentRequest;
import com.example.jobpilot.dto.AgentResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidates/{candidateId}/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    public AgentResponse chat(@PathVariable Long candidateId, @Valid @RequestBody AgentRequest request) {
        return agentService.chat(candidateId, request.message(), request.conversationId());
    }
}
