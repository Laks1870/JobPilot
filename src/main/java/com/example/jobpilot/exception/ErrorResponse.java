package com.example.jobpilot.exception;

import java.time.Instant;

public record ErrorResponse(int status, String error, String message, Instant timeStamp) {
}
