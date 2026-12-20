package com.example.jobpilot.exception;

public class DuplicateSavedJobException extends RuntimeException {
    public DuplicateSavedJobException(Long candidateId, Long jobId) {
        super("Candidate " + candidateId + " already saved job " + jobId);
    }
}
