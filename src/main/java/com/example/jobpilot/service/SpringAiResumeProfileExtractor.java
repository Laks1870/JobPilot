package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;



@Component
public  class SpringAiResumeProfileExtractor implements ResumeProfileParser{
    private static final String SYSTEM_PROMPT = """
            You extract structured data from a resume.
            Use only information that appears in the resume.
            Use null for any field that is missing. Do not guess.
            cgpa is on a 10-point scale. experienceYears is a whole number.
            """;
    private static final int MAX_CHARS = 6000;

    private final ChatClient chatClient;
    public SpringAiResumeProfileExtractor(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
    }
    @Override
    public ResumeProfile extract(String rawText){
        String text =rawText.length() > MAX_CHARS ? rawText.substring(0,MAX_CHARS) : rawText;
           return chatClient.prompt()
                .user(text)
                .call()
                .entity(ResumeProfile.class);
    }
}
