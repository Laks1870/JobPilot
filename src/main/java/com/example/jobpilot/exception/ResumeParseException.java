package com.example.jobpilot.exception;

public class ResumeParseException extends RuntimeException {
  public ResumeParseException(String message, Throwable cause) { super(message, cause); }
  public ResumeParseException(String message) { super(message); }
}
