package com.example.jobpilot.dto;

import java.util.List;

public record AgentResponse(String answer, List<Long> proposedSaves, int toolCalls,List<String> toolTrace) {}
