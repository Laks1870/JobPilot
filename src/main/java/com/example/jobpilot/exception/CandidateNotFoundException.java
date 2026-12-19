package com.example.jobpilot.exception;

public class CandidateNotFoundException extends RuntimeException {
  public CandidateNotFoundException(Long id) {
    super("Candidate not found: " + id);
  }
}
