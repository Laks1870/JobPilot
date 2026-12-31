package com.example.jobpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgentRequest(@NotBlank @Size(max=1000) String message,@Size(max=64) String conversationId){}
