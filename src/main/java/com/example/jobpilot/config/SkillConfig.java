package com.example.jobpilot.config;


import com.example.jobpilot.service.SkillExtractor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Configuration
public class SkillConfig {

    @Bean
    public SkillExtractor skillExtractor() throws IOException {
        try (InputStream in = new ClassPathResource("skills.txt").getInputStream()) {
            String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return new SkillExtractor(content.lines().toList());
        }
    }
}
