package com.example.jobpilot.exception;

public class ResumeNotFoundException extends RuntimeException {
  public ResumeNotFoundException(Long candidateId) {
    super("No active resume for candidate: " + candidateId);
  }
}
