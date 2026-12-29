package com.example.jobpilot.controller;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.service.ResumeIntakeService;
import com.example.jobpilot.service.ResumeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/candidates/{candidateId}/resume")
public class ResumeController {
    private final ResumeService resumeService;
    private final ResumeIntakeService resumeIntakeService;
    public ResumeController(ResumeService resumeService, ResumeIntakeService resumeIntakeService) {
        this.resumeService = resumeService;
        this.resumeIntakeService = resumeIntakeService;
    }
    @PostMapping
    public ResponseEntity<ResumeResponse> upload(@PathVariable Long candidateId, @RequestParam("file") MultipartFile file){
        if(file.isEmpty()){
            throw new IllegalArgumentException("Upload file is empty");
        }
        String name=file.getOriginalFilename();
        if(name==null || !name.toLowerCase().endsWith(".pdf")){
            throw new IllegalArgumentException("Only pdf files are supported");
        }
        try(InputStream in=file.getInputStream()){
            ResumeResponse saved=resumeIntakeService.uploadAndParse(candidateId,name,in);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IOException e){
            throw new ResumeParseException("Could not read the uploaded file",e);
        }
    }
    @GetMapping
    public ResumeResponse getLatest(@PathVariable Long candidateId){
        return resumeService.getLatest(candidateId);
    }
}
